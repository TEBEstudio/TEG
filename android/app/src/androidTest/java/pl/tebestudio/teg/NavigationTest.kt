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
        if (viewIdResourceName == label || text?.toString()?.trim() == label || hintText?.toString() == label) return this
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
                if (match != null) return match
                // A card can shrink after approval and move the target above the viewport.
                if (direction != null) {
                    if (root.scroll(direction)) {
                        instrumentation.uiAutomation.waitForIdle(300, 3000)
                    } else {
                        direction = if (direction == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                    }
                }
            }
            SystemClock.sleep(100)
        } while (SystemClock.elapsedRealtime() < deadline)
        error("Missing control: $label")
    }

    private fun click(label: String, scroll: Int? = null) {
        val deadline = SystemClock.elapsedRealtime() + 10000
        do {
            var node: AccessibilityNodeInfo? = find(label, scroll)
            while (node != null && !node.isClickable) node = node.parent
            if (node != null && node.isEnabled && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                instrumentation.waitForIdleSync()
                instrumentation.uiAutomation.waitForIdle(250, 4000)
                return
            }
            SystemClock.sleep(100)
        } while (SystemClock.elapsedRealtime() < deadline)
        error("Disabled or stale control: $label")
    }

    @Test fun loanFromLimitToRepayment() {
        val name = "local-family.db"
        val owner = DemoProfile.PARENT
        val title = "LoanTest"
        DemoStore(context, name, demo = false).use { db ->
            assertTrue(db.createFamily(owner, FamilySettings("Test", "Owner", "PLN", "Europe/Warsaw")))
            assertTrue(db.saveChild(owner, emptyList(), Child(0, title, null, null, true)))
        }
        val forward = AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        val backward = AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        fun tap(id: Int) = click(context.getString(id), forward)
        fun fill(tag: String, text: String) {
            val field = find(tag, forward)
            assertTrue(field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
            }))
            instrumentation.waitForIdleSync()
            instrumentation.uiAutomation.waitForIdle(150, 4000)
        }
        fun enter(asParent: Boolean) {
            if (asParent) {
                click(context.getString(R.string.parent))
                find(context.getString(R.string.manage_children))
            }
            click(context.getString(R.string.child_name, "", title, 1L).trim(), forward)
            tap(R.string.finance)
            tap(R.string.loans)
        }
        fun leave(asParent: Boolean) {
            click(context.getString(R.string.switch_profile), backward)
            if (asParent) {
                find(context.getString(R.string.manage_children))
                click(context.getString(R.string.switch_profile), backward)
            }
            find(context.getString(R.string.parent))
        }
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            enter(true)
            tap(R.string.limit_title)
            fill("loan_limit", "600")
            tap(R.string.save)
            leave(true)
            enter(false)
            fill("loan_amount", "600")
            fill("loan_purpose", "Test")
            tap(R.string.loan_apply)
            find(context.getString(R.string.no_terms), forward)
            leave(false)
            enter(true)
            tap(R.string.set_terms)
            fill("loan_months", "6")
            fill("loan_rate", "10")
            tap(R.string.send_terms)
            leave(true)
            enter(false)
            tap(R.string.accept_terms)
            leave(false)
            enter(true)
            tap(R.string.launch_loan)
            tap(R.string.schedule)
            val first = DemoStore(context, name, demo = false).use { db ->
                val s = db.read()
                s.debt(s.loans.single().id)!!.rows.first()
            }
            val amount = java.text.NumberFormat.getCurrencyInstance().apply {
                currency = java.util.Currency.getInstance("PLN")
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }.format(java.math.BigDecimal.valueOf(first.principal + first.interest, 2))
            find(context.getString(R.string.month_item, first.date.displayDate(), amount), forward)
            leave(true)
            enter(false)
            fill("loan_repay", "100")
            tap(R.string.payoff)
            leave(false)
            enter(true)
            tap(R.string.approve_payment)
            find(context.getString(R.string.payment_history), forward)
            DemoStore(context, name, demo = false).use { db ->
                val s = db.read()
                assertTrue(s.outstanding == 50000L && s.minor == 50000L)
                assertTrue(s.history.map { it.minor } == listOf(60000L, -10000L))
            }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }

    @Test fun childCanReachGoalAndBankForms() {
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(intent)
        try {
            click(context.getString(R.string.open_demo))
            find(context.getString(R.string.demo_family))
            click(context.getString(R.string.confirm_zone))
            val child = context.getString(R.string.child_name, "", context.getString(R.string.child), 1L).trim()
            click(child)
            click(context.getString(R.string.goals))
            click(context.getString(R.string.add_goal))
            find(context.getString(R.string.set_aside))
            click(context.getString(R.string.finance))
            click(context.getString(R.string.interest_details))
            find(context.getString(R.string.rate_history), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            val root = instrumentation.uiAutomation.rootInActiveWindow
            assertTrue(root.match("savings_rate") == null)
            click(context.getString(R.string.close), AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
            find(context.getString(R.string.deposit), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            click(context.getString(R.string.withdrawal), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            find(context.getString(R.string.request_withdrawal), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            click(context.getString(R.string.switch_profile), AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
            click(context.getString(R.string.parent))
            find(context.getString(R.string.manage_children))
            click(child)
            click(context.getString(R.string.finance))
            click(context.getString(R.string.interest_details))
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
