package pl.tebestudio.teg

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun AccessibilityNodeInfo.match(label: String): AccessibilityNodeInfo? {
        if (viewIdResourceName == label || contentDescription?.toString() == label ||
            text?.toString()?.lineSequence()?.any { it.trim() == label } == true || hintText?.toString() == label) return this
        for (index in 0 until childCount) {
            getChild(index)?.match(label)?.let { return it }
        }
        return null
    }

    private fun AccessibilityNodeInfo.scroll(action: Int): Boolean {
        if (isScrollable && actionList.any { it.id == action } && performAction(action)) return true
        for (index in 0 until childCount) if (getChild(index)?.scroll(action) == true) return true
        return false
    }

    private fun find(label: String, scroll: Int? = null): AccessibilityNodeInfo {
        val deadline = SystemClock.elapsedRealtime() + 10000
        var direction = scroll
        do {
            if (Build.VERSION.SDK_INT >= 34) instrumentation.uiAutomation.clearCache()
            val root = instrumentation.uiAutomation.rootInActiveWindow
            if (root?.packageName == context.packageName) {
                val match = root.match(label)
                if (match != null && match.isVisibleToUser) return match
                // A card can shrink after approval and move the target above the viewport.
                if (direction != null) {
                    if (root.scroll(direction)) {
                        instrumentation.waitForIdleSync()
                        instrumentation.uiAutomation.waitForIdle(400, 3000)
                    } else {
                        direction = if (direction == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                    }
                }
            }
            SystemClock.sleep(100)
        } while (SystemClock.elapsedRealtime() < deadline)
        // Instrumentation runs on a dedicated emulator with synthetic profiles.
        fun visible(node: AccessibilityNodeInfo): List<String> = buildList {
            if (node.isVisibleToUser) node.text?.let { add(it.toString().take(50)) }
            for (i in 0 until node.childCount) node.getChild(i)?.let { addAll(visible(it)) }
        }
        val screen = instrumentation.uiAutomation.rootInActiveWindow?.takeIf { it.packageName == context.packageName }
        error("Missing control: $label, screen: ${screen?.let(::visible)}")
    }

    // A quiet accessibility event stream can precede the next Compose layout.
    private fun awaitLayout() {
        val frame = java.util.concurrent.CountDownLatch(1)
        instrumentation.runOnMainSync {
            val clock = android.view.Choreographer.getInstance()
            clock.postFrameCallback { clock.postFrameCallback { frame.countDown() } }
        }
        assertTrue("No UI frame", frame.await(5, java.util.concurrent.TimeUnit.SECONDS))
        instrumentation.waitForIdleSync()
    }

    private fun click(label: String, scroll: Int? = null) {
        val deadline = SystemClock.elapsedRealtime() + 10000
        do {
            var node: AccessibilityNodeInfo? = find(label, scroll)
            while (node != null && !node.isClickable) node = node.parent
            if (node != null && node.isEnabled && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                awaitLayout()
                instrumentation.uiAutomation.waitForIdle(250, 4000)
                return
            }
            SystemClock.sleep(100)
        } while (SystemClock.elapsedRealtime() < deadline)
        error("Disabled or stale control: $label")
    }

    private val name = "local-family.db"
    private val forward = AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
    private val backward = AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
    private val titles = listOf("LoanTest", "Sender", "Receiver", "CorrectionTest", "WorkTest", "GrowthTest", "PhotoTest", "ExchangeTest", "GoalTest")

    private fun prepareFamily() {
        val owner = DemoProfile.PARENT
        val settings = FamilySettings("Test", "Owner", "PLN", "Europe/Warsaw")
        DemoStore(context, name).use { db ->
            if (db.family() == null) {
                assertTrue(db.createFamily(owner, settings))
                for (title in titles) assertTrue(db.saveChild(owner, db.children(), Child(0, title, null, null, true)))
            }
            assertTrue(db.family() == settings && db.children().map { it.name } == titles)
        }
    }

    private fun tap(id: Int) = click(context.getString(id), forward)
    private fun approve(action: Int, receipt: Int? = null) {
        tap(action)
        find(context.getString(R.string.b_check))
        if (receipt != null) {
            var button = find(context.getString(R.string.b_apply))
            while (!button.isClickable && button.parent != null) button = button.parent
            assertTrue(!button.isEnabled)
            tap(receipt)
        }
        tap(R.string.b_apply)
    }

    private fun fill(tag: String, text: String) {
        val field = find(tag, forward)
        assertTrue(field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }))
        awaitLayout()
        instrumentation.uiAutomation.waitForIdle(150, 4000)
    }

    private fun profile(id: Int) = context.getString(R.string.child_name, "", titles[id - 1], id.toLong()).trim()

    private fun openProfile(asParent: Boolean, id: Int) {
        if (asParent) {
            click(context.getString(R.string.parent))
            tap(R.string.nav_family)
            find(context.getString(R.string.manage_children))
        }
        click(profile(id), forward)
        if (asParent) find(context.getString(R.string.work_catalog), forward)
    }

    private fun finance(asParent: Boolean, id: Int) {
        openProfile(asParent, id)
        tap(R.string.nav_bank)
        if (asParent) {
            find(context.getString(R.string.b_account), forward)
            find(profile(id), backward)
        }
    }

    private fun leave() {
        tap(R.string.switch_profile)
        find(context.getString(R.string.parent))
    }

    @Test fun invalidYearAndDismissedDeactivationDoNotChangeProfiles() {
        prepareFamily()
        val activity = instrumentation.startActivitySync(Intent(context,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            tap(R.string.parent)
            tap(R.string.nav_family)
            tap(R.string.add_child)
            fill("child_name_field","Sample")
            fill("child_year_field","9999")
            find(context.getString(R.string.b_year_error,java.time.Year.now().value),forward)
            tap(R.string.cancel)
            tap(R.string.deactivate)
            find(context.getString(R.string.b_disable_info),forward)
            tap(R.string.cancel)
            DemoStore(context,name).use { db ->
                assertTrue(db.children().map { it.name } == titles && db.children().all { it.active })
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun directDepositCanBeDismissedAndNeedsReceipt() {
        prepareFamily()
        fun snapshot() = DemoStore(context,name).use { it.read(7) }
        val before = snapshot()
        val activity = instrumentation.startActivitySync(Intent(context,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            finance(true,7)
            fill("cash_input","4,35")
            fill("cash_note","DirectA")
            tap(R.string.direct_deposit)
            tap(R.string.b_back)
            assertTrue(snapshot().minor == before.minor && snapshot().history == before.history)
            approve(R.string.direct_deposit,R.string.b_ack_in)
            val result = snapshot()
            assertTrue(result.minor == before.minor + 435 && result.history.size == before.history.size + 1)
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun childGoalPurchaseReservesUntilParentHandsOverCash() {
        prepareFamily()
        fun snapshot() = DemoStore(context,name).use { it.read(9) }
        val activity = instrumentation.startActivitySync(Intent(context,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            finance(false,9)
            fill("cash_input","30")
            fill("cash_note","Test")
            tap(R.string.request_deposit)
            val submitted = snapshot()
            assertTrue("Expected one pending deposit", submitted.minor == 0L &&
                submitted.pending.singleOrNull()?.let { it.kind == Kind.DEPOSIT && it.amount == 3000L } == true)
            leave()
            finance(true,9)
            find(context.getString(R.string.submitted),forward)
            approve(R.string.confirm_deposit,R.string.b_ack_in)
            assertTrue("Deposit not posted",snapshot().minor == 3000L)
            leave()
            openProfile(false,9)
            tap(R.string.goals)
            tap(R.string.add_goal)
            fill("goal_title","ExampleA")
            fill("goal_target","20")
            tap(R.string.set_aside)
            tap(R.string.save)
            fill("goal_input","10")
            tap(R.string.allocate)
            val allocated = snapshot()
            assertTrue("Allocation not posted",allocated.allocated == 1000L && allocated.available == 2000L)
            find(context.getString(R.string.b_goal,50),backward)
            fill("goal_input","6")
            tap(R.string.buy)
            val reserved = snapshot()
            assertTrue(reserved.available == 2000L && reserved.goals.single().free(reserved) == 400L)
            leave()
            finance(true,9)
            approve(R.string.approve_withdrawal)
            val approved = snapshot()
            assertTrue(approved.minor == 3000L && approved.pending.single().stage == Stage.AWAITING_HANDOVER)
            tap(R.string.confirm_handover)
            tap(R.string.b_back)
            assertTrue(snapshot().minor == 3000L && snapshot().pending.single().stage == Stage.AWAITING_HANDOVER)
            approve(R.string.confirm_handover,R.string.b_ack_out)
            val result = snapshot()
            assertTrue(result.minor == 2400L && result.allocated == 400L && result.available == 2000L)
            assertTrue(result.pending.isEmpty() && result.history.map { it.minor } == listOf(3000L,-600L))
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun twoPackagesKeepSubmittedRateAndCancellationReleasesPoints() {
        prepareFamily()
        val child = DemoProfile.child(8)
        val parent = DemoProfile.PARENT
        DemoStore(context,name).use { db ->
            val task = DemoTask.PLANTS
            val rule = db.defineTask(parent,db.read(8),task,WorkRule("ExchangeA",10))
            val started = db.act(child,task,rule)
            assertTrue(db.act(parent,task,db.act(child,task,started)).points == 10L)
        }
        fun setRate(label: Int, points: String, money: String, expected: Rate) {
            tap(label)
            fill("rate_points",points)
            fill("rate_value",money)
            tap(R.string.save)
            DemoStore(context,name).use { db ->
                val policies = db.read(8).policies
                val saved = if (label == R.string.family_rate) policies.family else policies.individual
                org.junit.Assert.assertEquals("Saved rate", expected, saved)
            }
        }
        fun submitTwo(totalPoints: Long, totalMinor: Long) {
            val formatted = java.text.NumberFormat.getCurrencyInstance().apply {
                currency = java.util.Currency.getInstance("PLN")
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }.format(java.math.BigDecimal.valueOf(totalMinor, 2))
            fill("rate_packages","2")
            find(context.getString(R.string.exchange_total,totalPoints,formatted),forward)
            tap(R.string.exchange_submit)
            find(context.getString(R.string.submitted),forward)
            DemoStore(context,name).use { db ->
                val quote = db.read(8).pending.single().quote
                org.junit.Assert.assertEquals("Reserved points", totalPoints, quote?.points)
                org.junit.Assert.assertEquals("Submitted amount", totalMinor, quote?.minor)
            }
        }
        val activity = instrumentation.startActivitySync(Intent(context,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            finance(true,8)
            setRate(R.string.family_rate,"1","0.50",Rate(1,50))
            setRate(R.string.child_rate,"3","5,00",Rate(3,500))
            leave()
            finance(false,8)
            submitTwo(6L,1000L)
            DemoStore(context,name).use { db ->
                assertTrue(db.read(8).availablePoints == 4L && db.read(7).policies.effective == Rate(1,50))
            }
            leave()
            finance(true,8)
            setRate(R.string.child_rate,"2","1.25",Rate(2,125))
            approve(R.string.accept_exchange)
            leave()
            finance(false,8)
            submitTwo(4L,250L)
            DemoStore(context,name).use { db ->
                val state = db.read(8)
                assertTrue(state.minor == 1000L && state.points == 4L && state.availablePoints == 0L)
                assertTrue(state.pending.single().quote?.minor == 250L)
            }
            tap(R.string.cancel_request)
            DemoStore(context,name).use { db ->
                val state = db.read(8)
                assertTrue(state.availablePoints == 4L && state.minor == 1000L && state.pending.isEmpty())
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun tabsHaveTouchTargetsAndAppearanceSurvivesReopening() {
        prepareFamily()
        fun launch() = instrumentation.startActivitySync(Intent(context,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val minimum = 48 * context.resources.displayMetrics.density
        fun checkTabs(fourth: Int) {
            for (id in listOf(R.string.nav_home,R.string.tasks,R.string.nav_bank,fourth,R.string.nav_more)) {
                var node = find(context.getString(id))
                while (!node.isClickable && !node.isSelected && node.parent != null) node = node.parent
                val bounds = android.graphics.Rect()
                node.getBoundsInScreen(bounds)
                assertTrue(context.getString(id),bounds.width() >= minimum && bounds.height() >= minimum)
                if (id == R.string.nav_home) assertTrue(node.isSelected)
            }
        }
        var activity = launch()
        fun checkBars(light: Boolean) = instrumentation.runOnMainSync {
            val window = activity.window
            val bars = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
            assertTrue("Status bar contrast", bars.isAppearanceLightStatusBars == light)
            assertTrue("Navigation bar contrast", bars.isAppearanceLightNavigationBars == light)
        }
        try {
            tap(R.string.parent)
            checkTabs(R.string.nav_family)
            tap(R.string.nav_more)
            tap(R.string.nav_light)
            checkBars(true)
            tap(R.string.nav_dark)
            checkBars(false)
            tap(R.string.nav_contrast)
            instrumentation.runOnMainSync { activity.finish() }
            activity = launch()
            val options = Appearance(context)
            assertTrue(options.contrast && options.theme == 2)
            openProfile(false,1)
            checkTabs(R.string.growth)
            checkBars(false)
            tap(R.string.nav_more)
            tap(R.string.nav_onboarding)
            tap(R.string.nav_skip)
            tap(R.string.nav_contrast)
            tap(R.string.nav_system)
            assertTrue(!Appearance(context).contrast && Appearance(context).theme == 0)
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun queueOpensOnlySelectedDepositAndReturnsToUpdatedList() {
        prepareFamily()
        val other = DemoProfile.child(2)
        val otherId = DemoStore(context,name).use { db ->
            db.cash(other,db.read(2),Kind.DEPOSIT,456,"QueueOther").pending.single { it.note == "QueueOther" }.id
        }
        val before = DemoStore(context,name).use { db ->
            val start = db.read(7)
            db.cash(DemoProfile.child(7),start,Kind.DEPOSIT,123,"QueueOnly")
            start.minor
        }
        val activity = instrumentation.startActivitySync(Intent(context,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            tap(R.string.parent)
            tap(R.string.nav_queue)
            tap(R.string.finance)
            click(profile(7),forward)
            tap(R.string.nav_go)
            approve(R.string.confirm_deposit,R.string.b_ack_in)
            find(context.getString(R.string.nav_item_done),forward)
            tap(R.string.nav_back)
            find(context.getString(R.string.nav_filter),forward)
            find(context.getString(R.string.nav_queue_empty),forward)
            tap(R.string.nav_back)
            tap(R.string.nav_report)
            find(context.getString(R.string.rep_scope),forward)
            tap(R.string.nav_bank)
            find(context.getString(R.string.nav_pick),forward)
            DemoStore(context,name).use { db ->
                val state = db.read(7)
                assertTrue(state.minor == before + 123 && state.history.count { it.minor == 123L } == 1)
                val untouched = db.read(2)
                assertTrue(untouched.pending.any { it.id == otherId })
                assertTrue(db.decide(other,untouched,otherId,Decision.CANCEL).pending.none { it.id == otherId })
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun childReadsOwnNotificationAndOpensPreferences() {
        prepareFamily()
        DemoStore(context,name).use { db ->
            db.cash(DemoProfile.PARENT,db.read(7),Kind.DEPOSIT,100,"Test")
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            openProfile(false,7)
            tap(R.string.inbox)
            tap(R.string.notice_all)
            tap(R.string.notice_settings)
            find(context.getString(R.string.notice_hint),forward)
            DemoStore(context,name).use { db ->
                assertTrue(db.inbox(DemoProfile.child(7)).items.all { it.read })
                assertTrue(db.inbox(DemoProfile.PARENT).items.any { !it.read })
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun parentCanPreviewFamilyReportAndExportOptions() {
        prepareFamily()
        DemoStore(context,name).use { db ->
            db.cash(DemoProfile.PARENT,db.read(7),Kind.DEPOSIT,325,"Chart")
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            openProfile(true, 1)
            tap(R.string.reports)
            tap(R.string.rep_family)
            tap(R.string.rep_refresh)
            find(context.getString(R.string.rep_scope),forward)
            tap(R.string.b_chart_details)
            find(context.getString(R.string.b_table_note),forward)
            tap(R.string.b_less)
            find(context.getString(R.string.rep_save,"CSV"),forward)
            find(context.getString(R.string.rep_save,"PDF"),forward)
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun parentCreatesAndRestoresEncryptedCopyWithoutReplacingAccounts() {
        prepareFamily()
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            tap(R.string.parent)
            tap(R.string.nav_more)
            tap(R.string.backup_panel)
            tap(R.string.backup_manual)
            find(context.getString(R.string.backup_verified), forward)
            tap(R.string.backup_try)
            find(context.getString(R.string.backup_ok), backward)
            DemoStore(context, name).use { db ->
                assertTrue(db.children().map { it.name } == titles)
                assertTrue(LocalBackups(context, db).list(DemoProfile.PARENT).size >= 2)
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun parentOpensSubmittedPhotoAndChangesRetention() {
        prepareFamily()
        val actor = DemoProfile.child(7)
        val task = DemoTask.TABLE
        DemoStore(context, name).use { db ->
            val rule = WorkRule("PhotoTestA", 9, photos = PhotoMode.REQUIRED)
            val active = db.act(actor, task, db.defineTask(DemoProfile.PARENT, db.read(7), task, rule))
            val data = java.io.ByteArrayOutputStream()
            val bitmap = android.graphics.Bitmap.createBitmap(24,24,android.graphics.Bitmap.Config.ARGB_8888)
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, data)
            bitmap.recycle()
            val draft = db.attachPhoto(actor, active, task, data.toByteArray().inputStream())
            assertTrue(db.act(actor, task, draft).family.state(task) == TaskState.SUBMITTED)
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            openProfile(true, 7)
            click(context.getString(R.string.work_queue, 1), forward)
            click(context.getString(R.string.photo_view, 1), forward)
            tap(R.string.close)
            tap(R.string.work_catalog)
            tap(R.string.photo_retention)
            fill("photo_days", "30")
            tap(R.string.save)
            DemoStore(context, name).use { assertTrue(it.read(7).work.retentionDays == 30) }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun manualBadgeRequiresIndependentPointDecision() {
        prepareFamily()
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            openProfile(true, 6)
            tap(R.string.growth)
            tap(R.string.enable_xp)
            find(context.getString(R.string.configure_levels), forward)
            tap(R.string.enable_badges)
            DemoStore(context, name).use {
                val state = it.read(6)
                assertTrue("Growth and badges must be enabled", state.growth.enabled && state.badges.enabled)
            }
            tap(R.string.badge_create)
            fill("badge_name", "BadgeA")
            fill("badge_amount", "8")
            tap(R.string.save)
            tap(R.string.badge_award)
            find(context.getString(R.string.badge_pending, 8L), forward)
            DemoStore(context, name).use { assertTrue(it.read(6).points == 0L) }
            tap(R.string.badge_approve)
            leave()
            openProfile(false, 6)
            tap(R.string.growth)
            find(context.getString(R.string.badge_paid_reward, 8L), forward)
            DemoStore(context, name).use { db ->
                val s = db.read(6)
                assertTrue(s.points == 8L && s.growth.enabled && s.growth.xp == 0)
                assertTrue(s.history.single().reason == "BadgeA")
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun familyTaskFromCatalogToReviewAndHistory() {
        prepareFamily()
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            openProfile(true, 5)
            tap(R.string.new_task)
            fill("work_title", "WorkA")
            fill("work_points", "15")
            fill("work_count", "1")
            tap(R.string.photo_optional)
            tap(R.string.save_task)
            leave()
            openProfile(false, 5)
            tap(R.string.tasks)
            find("WorkA", forward)
            tap(R.string.start_task)
            fill("work_comment", "CommentA")
            tap(R.string.submit_task)
            leave()
            openProfile(true, 5)
            click(context.getString(R.string.work_queue, 1), forward)
            find("CommentA", forward)
            fill("work_award", "17")
            tap(R.string.approve)
            click(context.getString(R.string.work_history), backward)
            find("WorkA", forward)
            fill("work_search","MissingA")
            find(context.getString(R.string.nav_unavailable),forward)
            fill("work_search","commenta")
            find(context.getString(R.string.child_comment,"CommentA"), forward)
            DemoStore(context, name).use { db ->
                val s = db.read(5)
                assertTrue(s.points == 17L && s.work.runs.single().title == "WorkA")
                assertTrue(s.history.single().runId == s.work.runs.single().id)
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun correctionFromHistoryRequiresSeparateReview() {
        prepareFamily()
        val source = DemoStore(context, name).use { db ->
            db.cash(DemoProfile.PARENT, db.read(4), Kind.DEPOSIT, 6000, "Test").requests.single().id
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            finance(true, 4)
            click(context.getString(R.string.make_correction, source), forward)
            fill("correct_amount", "20")
            fill("correct_reason", "Test")
            tap(R.string.submit_correction)
            approve(R.string.approve_correction)
            find(context.getString(R.string.correction_ref, source), forward)
            DemoStore(context, name).use { db ->
                val s = db.read(4)
                assertTrue(s.minor == 4000L && s.history.last().original == source)
                assertTrue(s.history.map { it.minor } == listOf(6000L, -2000L))
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun transferFromParentPermissionToReceiverHistory() {
        prepareFamily()
        DemoStore(context, name).use { db ->
            db.cash(DemoProfile.PARENT, db.read(2), Kind.DEPOSIT, 6000, "Test")
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            finance(true, 2)
            tap(R.string.allow_transfers)
            leave()
            finance(false, 2)
            tap(R.string.transfer)
            click(profile(3), forward)
            fill("transfer_amount", "50")
            tap(R.string.request_transfer)
            leave()
            finance(true, 2)
            approve(R.string.approve_transfer)
            leave()
            val id = DemoStore(context, name).use { db ->
                assertTrue(db.read(2).minor == 1000L && db.read(3).minor == 5000L)
                requireNotNull(db.read(3).history.single().requestId)
            }
            finance(false, 3)
            find(context.getString(R.string.transfer_received, id, profile(2)), forward)
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun loanFromLimitToRepayment() {
        prepareFamily()
        fun enter(asParent: Boolean) {
            finance(asParent, 1)
            tap(R.string.loans)
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            enter(true)
            tap(R.string.limit_title)
            fill("loan_limit", "600")
            tap(R.string.save)
            leave()
            enter(false)
            fill("loan_amount", "600")
            fill("loan_purpose", "Test")
            tap(R.string.loan_apply)
            find(context.getString(R.string.no_terms), forward)
            leave()
            enter(true)
            tap(R.string.set_terms)
            fill("loan_months", "6")
            fill("loan_rate", "10")
            tap(R.string.send_terms)
            leave()
            enter(false)
            tap(R.string.accept_terms)
            leave()
            enter(true)
            approve(R.string.launch_loan)
            tap(R.string.schedule)
            val first = DemoStore(context, name).use { db ->
                val s = db.read()
                s.debt(s.loans.single().id)!!.rows.first()
            }
            val amount = java.text.NumberFormat.getCurrencyInstance().apply {
                currency = java.util.Currency.getInstance("PLN")
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }.format(java.math.BigDecimal.valueOf(first.principal + first.interest, 2))
            find(context.getString(R.string.month_item, first.date.displayDate(), amount), forward)
            leave()
            enter(false)
            fill("loan_repay", "100")
            tap(R.string.payoff)
            leave()
            enter(true)
            approve(R.string.approve_payment)
            find(context.getString(R.string.payment_history), forward)
            DemoStore(context, name).use { db ->
                val s = db.read()
                assertTrue(s.outstanding == 50000L && s.minor == 50000L)
                assertTrue(s.history.map { it.minor } == listOf(60000L, -10000L))
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun cancelledRemovalPreservesProfile() {
        prepareFamily()
        fun setActive(active: Boolean) = DemoStore(context,name).use { db ->
            val rows = db.children()
            assertTrue(db.saveChild(DemoProfile.PARENT,rows,rows.first().copy(active=active)))
        }
        setActive(false)
        try {
            val activity = instrumentation.startActivitySync(Intent(context,MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            try {
                tap(R.string.parent)
                tap(R.string.nav_family)
                val label = context.getString(R.string.remove_action,profile(1))
                click(label,forward)
                find(context.getString(R.string.remove_title,profile(1)))
                tap(R.string.cancel)
                find(label,forward)
                DemoStore(context,name).use { db ->
                    assertTrue(db.children().map { it.name } == titles && !db.children().first().active)
                }
            } finally { instrumentation.runOnMainSync { activity.finish() } }
        } finally { setActive(true) }
    }

    @Test fun childCanReachGoalAndBankForms() {
        prepareFamily()
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(intent)
        try {
            val child = profile(1)
            click(child,forward)
            tap(R.string.goals)
            tap(R.string.add_goal)
            find(context.getString(R.string.set_aside),forward)
            click(context.getString(R.string.nav_bank))
            tap(R.string.interest_details)
            find(context.getString(R.string.rate_history), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            val root = instrumentation.uiAutomation.rootInActiveWindow
            assertTrue(root.match("savings_rate") == null)
            click(context.getString(R.string.close), AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
            find(context.getString(R.string.deposit), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            click(context.getString(R.string.withdrawal), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            find(context.getString(R.string.request_withdrawal), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            click(context.getString(R.string.switch_profile), AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
            click(context.getString(R.string.parent))
            tap(R.string.nav_family)
            find(context.getString(R.string.manage_children))
            click(child,forward)
            find(context.getString(R.string.work_catalog), forward)
            click(context.getString(R.string.nav_bank))
            find(context.getString(R.string.b_account), forward)
            find(child, backward)
            tap(R.string.interest_details)
            find(context.getString(R.string.family_help), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            val field = find("savings_rate", AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            val edit = if (field.isEditable) field else requireNotNull(field.parent)
            assertTrue(edit.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "5,25")
            }))
            val tomorrow = DemoStore(context).use { it.read().savings!!.today.plusDays(1) }
            click(context.getString(R.string.save_from, tomorrow.displayDate()), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            instrumentation.waitForIdleSync()
            DemoStore(context).use { assertTrue(it.read().savings!!.rate(tomorrow, false) == 525) }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }
}
