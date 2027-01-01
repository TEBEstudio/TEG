package pl.tebestudio.teg

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.Instant
import java.time.LocalDate

class DemoStore(
    context: Context,
    database: String? = "local-family.db",
    internal val clock: java.time.Clock = java.time.Clock.systemUTC()
) : SQLiteOpenHelper(context, database, null, 24), FamilyRepository {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY, source TEXT UNIQUE NOT NULL, points INTEGER NOT NULL, minor INTEGER NOT NULL)")
        extendSchema(db)
        addProfiles(db)
        db.addFinance()
        db.addGoals()
        db.addApprovals()
        db.addFamily()
        db.addSavings()
        db.addZoneSchedule()
        db.addLoans()
        db.addAutoPolicy()
        db.addTransfers()
        db.addCorrections()
        db.addLoanCorrections()
        db.addDailyLimits()
        db.addWork()
        db.addGrowth()
        db.addBadges()
        db.addProposals()
        db.addPhotos()
        db.addArchivePolicy()
        db.addInbox()
        db.addRemovals()
    }

    private fun extendSchema(db: SQLiteDatabase) {
        db.execSQL("ALTER TABLE events ADD COLUMN note TEXT NOT NULL DEFAULT ''")
        db.execSQL("CREATE TABLE catalog (task TEXT PRIMARY KEY, title TEXT NOT NULL, reward INTEGER NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) extendSchema(db)
        if (oldVersion < 3) addProfiles(db)
        if (oldVersion < 4) db.addFinance()
        if (oldVersion < 5) db.addGoals()
        if (oldVersion < 6) db.addApprovals()
        if (oldVersion < 7) db.addFamily()
        if (oldVersion < 8) db.addSavings()
        if (oldVersion < 9) db.addZoneSchedule()
        if (oldVersion < 10) db.addLoans()
        if (oldVersion < 11) db.addAutoPolicy()
        if (oldVersion < 12) db.addTransfers()
        if (oldVersion < 13) db.addCorrections()
        if (oldVersion < 14) db.addLoanCorrections()
        if (oldVersion < 15) db.addDailyLimits()
        if (oldVersion < 16) db.addWork()
        if (oldVersion < 17) db.addGrowth()
        if (oldVersion < 18) db.addBadges()
        if (oldVersion < 20) db.addProposals()
        if (oldVersion < 21) db.addPhotos()
        if (oldVersion < 22) db.addArchivePolicy()
        if (oldVersion < 23) db.addInbox()
        if (oldVersion < 24) db.addRemovals()
        if (oldVersion < 19) {
            val maximum = MAX_WORK_MINUTES * 60000L
            db.execSQL("""UPDATE work_runs SET maxMillis=? WHERE state IN ('ACTIVE','SUBMITTED','RETURNED')
                AND (maxMillis IS NULL OR maxMillis>?)""", arrayOf(maximum, maximum))
            db.execSQL("UPDATE task_rules SET minutes=? WHERE minutes>?", arrayOf(MAX_WORK_MINUTES,MAX_WORK_MINUTES))
        }
    }

    private fun addProfiles(db: SQLiteDatabase) {
        db.execSQL("ALTER TABLE events ADD COLUMN child INTEGER NOT NULL DEFAULT 1")
        db.execSQL("CREATE INDEX child_events ON events(child,id)")
        db.execSQL("CREATE TABLE children(id INTEGER PRIMARY KEY, name TEXT NOT NULL, year INTEGER, avatar TEXT, active INTEGER NOT NULL, version INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("ALTER TABLE catalog RENAME TO old_catalog")
        db.execSQL("CREATE TABLE catalog(child INTEGER NOT NULL, task TEXT NOT NULL, title TEXT NOT NULL, reward INTEGER NOT NULL, PRIMARY KEY(child,task))")
        db.execSQL("INSERT INTO catalog SELECT 1,task,title,reward FROM old_catalog")
        db.execSQL("DROP TABLE old_catalog")
    }

    private fun children(db: SQLiteDatabase) = buildList {
        db.rawQuery("SELECT id,name,year,avatar,active FROM children ORDER BY id", null).use { rows ->
            while (rows.moveToNext()) add(Child(rows.getLong(0), rows.getString(1),
                if (rows.isNull(2)) null else rows.getInt(2), rows.getString(3), rows.getInt(4) == 1))
        }
    }

    override fun calendar() = readableDatabase.calendar(clock.instant())

    override fun family(): FamilySettings? {
        val settings = readableDatabase.settings() ?: return null
        return settings.copy(zone = requireNotNull(calendar()).zone)
    }

    override fun scheduleZone(actor: DemoProfile, expected: FamilyCalendar, zone: String): Boolean = transaction { db ->
        if (actor != DemoProfile.PARENT || zone !in java.time.ZoneId.getAvailableZoneIds()) return@transaction false
        val current = db.calendar(clock.instant()) ?: return@transaction false
        if (current != expected || zone == (current.pending?.zone ?: current.zone)) return@transaction false
        val latest = db.rawQuery("SELECT latestDay FROM family", null).use { it.moveToFirst(); it.getString(0) }
        if (latest != null && LocalDate.parse(latest) > current.day) return@transaction false
        val first = current.nextMonth
        val at = first.atStartOfDay(java.time.ZoneId.of(current.zone)).toInstant()
        if (zone == current.zone) db.delete("zone_schedule", "fromDay=?", arrayOf(first.toString()))
        else db.execSQL("INSERT OR REPLACE INTO zone_schedule VALUES(?,?,?)",
            arrayOf(first.toString(), zone, at.toEpochMilli()))
        db.execSQL("UPDATE family SET latestDay=?", arrayOf(current.day.toString()))
        true
    }

    override fun createFamily(actor: DemoProfile, settings: FamilySettings): Boolean = transaction { db ->
        if (actor != DemoProfile.PARENT || db.settings() != null || !settings.valid) return@transaction false
        db.execSQL("INSERT INTO family(id,name,owner,currency,zone,created) VALUES(1,?,?,?,?,?)", arrayOf(
            normalized(settings.name), normalized(settings.owner), settings.currency, settings.zone, clock.millis()))
        val opened = requireNotNull(db.businessDay(clock.instant())).toString()
        db.execSQL("UPDATE family SET latestDay=?", arrayOf(opened))
        db.execSQL("UPDATE children SET opened=? WHERE opened IS NULL", arrayOf(opened))
        true
    }

    fun reviewerEnabled() = readableDatabase.approvalPolicy().secondEnabled

    fun children() = children(readableDatabase)


    internal inline fun <T> transaction(block: (SQLiteDatabase) -> T): T {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val result = block(db)
            db.setTransactionSuccessful()
            return result
        } finally { db.endTransaction() }
    }

    fun saveChild(actor: DemoProfile, expected: List<Child>, child: Child): Boolean = transaction { db ->
        val current = children(db)
        if (current.isEmpty() && db.settings() == null) return@transaction false
        if (actor != DemoProfile.PARENT || expected != current) return@transaction false
        val old = current.find { it.id == child.id }
        if (old == null && (child.id != 0L || current.size >= 10)) return@transaction false
        if (!validText(child.name, 100) && !(old?.name == "" && child.name == "")) return@transaction false
        if (child.year != null && child.year !in 1000..java.time.Year.now().value) return@transaction false
        if (child.avatar != null && child.avatar !in avatars) return@transaction false
        val values = ContentValues().apply {
            if (old == null) {
                val last = db.rawQuery("SELECT max(child) FROM removed_profiles", null).use {
                    it.moveToFirst()
                    it.getLong(0)
                }
                put("id", Math.addExact(maxOf(last, current.maxOfOrNull { it.id } ?: 0L), 1L))
                put("opened", db.businessDay(clock.instant())?.toString())
            }
            put("name", normalized(child.name))
            put("year", child.year)
            put("avatar", child.avatar)
            put("active", child.active)
        }
        if (old == null) db.insertOrThrow("children", null, values)
        else {
            db.update("children", values, "id=?", arrayOf(child.id.toString()))
            db.execSQL("UPDATE children SET version=version+1 WHERE id=?", arrayOf(child.id))
            if (old.active && !child.active) db.cancelIncoming(child.id)
        }
        true
    }

    fun read(childId: Long = 1): DemoAccounts = transaction { db ->
        require(children(db).any { it.id == childId })
        val now = clock.instant()
        db.expireWork(now)
        db.purgeClosedPhotos(now)
        val before = if (db.badges(childId).enabled) read(db, childId, now) else null
        val block = db.closeMonths(childId, now)
        finish(db, before, read(db, childId, now, block), now)
    }

    internal fun inspectRestored(childId: Long) = read(readableDatabase, childId)

    private fun read(db: SQLiteDatabase, childId: Long, now: Instant = clock.instant(),
                     blocked: InterestBlock? = null): DemoAccounts {
        val savings = db.businessDay(now)?.let { day ->
            val plan = db.savings(childId, day)
            if (blocked == null) plan else plan.copy(blocked = blocked)
        }
        val args = arrayOf(childId.toString())
        val child = children(db).single { it.id == childId }
        val (version, limit, canSend) = db.rawQuery("SELECT version,loanLimit,canSend FROM children WHERE id=?", args).use {
            it.moveToFirst()
            Triple(it.getLong(0), it.getLong(1), it.getInt(2) == 1)
        }
        val catalog = mutableMapOf<DemoTask, CatalogItem>()
        db.rawQuery("SELECT task,title,reward FROM catalog WHERE child=?", args).use { rows ->
            while (rows.moveToNext()) catalog[DemoTask.valueOf(rows.getString(0))] = CatalogItem(rows.getString(1), rows.getLong(2))
        }
        val notes = mutableMapOf<DemoTask, String>()
        var revision = 0L
        val states = mutableMapOf<DemoTask, TaskState>()
        val starts = mutableMapOf<DemoTask, Long>()
        val steps = mutableMapOf<Long, MutableList<WorkStep>>()
        val awards = mutableMapOf<DemoTask, Long>()
        val history = mutableListOf<DemoEvent>()
        var balance = 0L
        var money = 0L
        db.rawQuery("""SELECT e.source,e.points,e.minor,e.note,e.id,e.request,e.goal,e.effective,e.recorded,
            CASE WHEN r.recipient IS NULL THEN NULL WHEN r.child=e.child THEN r.recipient ELSE r.child END,r.original,e.reviewer
            FROM events e LEFT JOIN requests r ON r.id=e.request
            WHERE e.child=? ORDER BY e.id""", args).use { rows ->
            while (rows.moveToNext()) {
                revision = rows.getLong(4)
                val source = rows.getString(0).substringBefore("#")
                val points = rows.getLong(1)
                if (points != 0L || rows.getLong(2) != 0L) {
                    history += DemoEvent(source, points, rows.getLong(2), if (rows.isNull(5)) null else rows.getLong(5),
                        effective = rows.getString(7)?.let(LocalDate::parse),
                        recorded = if (rows.isNull(8)) null else rows.getLong(8),
                        peer = if (rows.isNull(9)) null else rows.getLong(9),
                        original = if (rows.isNull(10)) null else rows.getLong(10),
                        reason = if (source.startsWith("growth/")) rows.getString(3) else "",
                        runId = if (source.endsWith("/APPROVED"))
                            starts[DemoTask.valueOf(source.substringBefore('/'))] ?: revision else null)
                }
                balance = Math.addExact(balance, points)
                money = Math.addExact(money, rows.getLong(2))
                if (rows.isNull(5) && rows.isNull(6) && source != "interest/post" && !source.startsWith("growth/")) {
                    val (key, step) = source.split("/")
                    val task = DemoTask.valueOf(key)
                    val state = TaskState.valueOf(step)
                    if (states[task]?.open != true) {
                        starts[task] = revision
                        notes.remove(task)
                    }
                    steps.getOrPut(starts.getValue(task)) { mutableListOf() } += WorkStep(state,
                        if (rows.isNull(8)) null else rows.getLong(8), rows.getString(3),
                        state in listOf(TaskState.APPROVED,TaskState.REJECTED,TaskState.RETURNED) ||
                            rows.getInt(11) == OWNER, revision)
                    states[task] = state
                    if (rows.getString(3).isNotBlank()) notes[task] = rows.getString(3)
                    if (state == TaskState.APPROVED) awards[task] = (awards[task] ?: 0L) + points
                }
            }
        }
        val requests = db.requests(childId)
        return DemoAccounts(FamilySnapshot(states, awards), balance, money, history, catalog, notes,
            revision, child, version, Policies(db.rate(0), db.rate(childId)), requests, db.goals(childId),
            db.approvalPolicy(childId), savings, limit, db.loans(requests), canSend,
            if (canSend && child.active) db.recipients(childId) else emptyList(),
            db.workBoard(childId, savings?.today, steps), db.growth(childId), db.badges(childId))
    }

    fun edit(profile: DemoProfile, task: DemoTask, item: CatalogItem, expected: DemoAccounts = read()): DemoAccounts = transaction { db ->
        val current = read(db, expected.child.id)
        if (profile != DemoProfile.PARENT || current != expected || !current.child.active ||
            current.family.state(task) != TaskState.AVAILABLE || item.reward !in 0L..1_000_000L ||
            !validText(item.title, 100)) return@transaction current
        db.replaceOrThrow("catalog", null, ContentValues().apply {
            put("child", current.child.id)
            put("task", task.name)
            put("title", normalized(item.title))
            put("reward", item.reward)
        })
        read(db, current.child.id)
    }

    internal fun change(actor: DemoProfile, expected: DemoAccounts, write: (SQLiteDatabase, DemoAccounts) -> Unit): DemoAccounts =
        changeAt(actor, expected) { db, state, _ -> write(db, state) }

    private fun changeAt(actor: DemoProfile, expected: DemoAccounts,
                         write: (SQLiteDatabase, DemoAccounts, Instant) -> Unit): DemoAccounts =
        transaction { db ->
            val now = clock.instant()
            val id = expected.child.id
            db.expireWork(now)
            val before = read(db, id, now)
            // A calendar rollover alone does not invalidate a command. All amounts and
            // approvals are rechecked against the settled snapshot below.
            val sameDayView = expected.savings?.let { prior ->
                before.savings?.copy(today = prior.today)
            }
            if (!before.accepts(actor) || before.copy(savings = sameDayView) != expected) return@transaction before
            val block = db.closeMonths(id, now)
            val settled = finish(db, before, read(db, id, now, block), now)
            if (block != null) return@transaction settled
            write(db, settled, now)
            finish(db, settled, read(db, id, now), now)
        }

    private fun finish(db: SQLiteDatabase, before: DemoAccounts?, current: DemoAccounts, now: Instant): DemoAccounts {
        val after = collectOverdue(db, current, now)
        return if (before != null && db.evaluateBadges(before, after, now)) read(db, after.child.id, now) else after
    }

    // Only the signed arrears policy authorizes deductions. Use the family's day
    // after savings closure; never debit ordinary holds or goal allocations.
    private fun collectOverdue(db: SQLiteDatabase, initial: DemoAccounts, now: Instant): DemoAccounts {
        val today = initial.savings?.today ?: return initial
        if (!initial.child.active || initial.savings.blocked != null) return initial
        var state = initial
        val candidates = initial.loans.filter { it.terms.arrears == ArrearsPolicy.AUTO }
            .map { it to it.debt(today) }.filter { it.second.overdue }
            .sortedBy { it.second.rows.first().date }
        for ((loan, debt) in candidates) {
            if (state.available == 0L) break
            val signed = state.requests.single { it.id == loan.id }
            val due = debt.rows.filter { it.date < today }.sumOf { it.principal } + debt.interest
            val required = signed.needsBoth || state.needsBoth(Kind.REPAYMENT, due)
            if (!signed.accepted || signed.autoSuspended || signed.approvals == 0 ||
                (required && signed.approvals != BOTH) ||
                ((signed.approvals and REVIEWER) != 0 && !state.policy.secondEnabled)) continue
            val collectible = (due - state.pendingPayments(loan.id)).coerceAtLeast(0)
            val amount = minOf(state.available, collectible)
            val paid = debt.split(amount, automatic = true) ?: continue
            val request = Request(0, Kind.REPAYMENT, amount, stage = Stage.POSTED, loanId = loan.id,
                approvals = signed.approvals, automatic = true)
            val paymentId = db.submit(state, request)
            db.recordPayment(paymentId, loan.id, paid)
            state = read(db, initial.child.id, now)
        }
        return if (db.latchDailyLimit(state)) read(db, state.child.id, now) else state
    }

    fun dailyLimit(actor: DemoProfile, expected: DemoAccounts, limit: DailyLimit?) =
        change(actor, expected) { db, state ->
            if (actor != DemoProfile.PARENT || state.savings == null) return@change
            if (limit == null) db.delete("daily_limits", "child=?", arrayOf(state.child.id.toString()))
            else if (limit.minor in 0..MAX_BALANCE && limit.kinds.isNotEmpty()) {
                db.execSQL("INSERT OR REPLACE INTO daily_limits VALUES(?,?,?)",
                    arrayOf(state.child.id, limit.minor, limit.kinds.joinToString(",") { it.name }))
            }
        }

    fun setInterest(actor: DemoProfile, expected: DemoAccounts, individual: Boolean, bps: Int?) =
        change(actor, expected) { db, state ->
            val plan = state.savings ?: return@change
            if (actor != DemoProfile.PARENT || (!individual && bps == null) ||
                (bps != null && bps !in 0..10_000)) return@change
            val from = plan.today.plusDays(1)
            if (plan.rate(from, individual) == bps) return@change
            db.execSQL("INSERT INTO savings_rates(owner,effective,bps,recorded) VALUES(?,?,?,?)",
                arrayOf(if (individual) state.child.id else 0L, from.toString(), bps, clock.millis()))
        }

    private fun SQLiteDatabase.append(current: DemoAccounts, event: DemoEvent, note: String = "",
                                      recorded: Long = clock.millis()): Long {
        return insertOrThrow("events", null, ContentValues().apply {
            put("child", current.child.id)
            put("recorded", recorded)
            put("effective", current.savings?.today?.toString())
            put("source", event.source + "#" + current.child.id + ":" + current.revision)
            put("note", normalized(note))
            put("points", event.points)
            put("minor", event.minor)
            put("request", event.requestId)
            put("goal", event.goalId)
            put("allocation", event.allocation)
            put("reviewer", event.reviewer)
        })
    }

    fun propose(actor: DemoProfile, expected: DemoAccounts, title: String, description: String, points: Long) =
        changeAt(actor, expected) { db, s, now ->
            if (actor.childId != s.child.id || !WorkRule(title, points, description).valid) return@changeAt
            val id = db.insertOrThrow("proposals", null, ContentValues().apply {
                put("child", s.child.id)
                put("title", normalized(title))
                put("description", normalized(description))
                put("requested", points)
            })
            db.proposalStep(id, ProposalState.SUBMITTED, points, false, now.toEpochMilli())
        }

    fun reviewProposal(actor: DemoProfile, expected: DemoAccounts, id: Long, points: Long?, reason: String = "") =
        changeAt(actor, expected) { db, s, now ->
            if (actor != DemoProfile.PARENT) return@changeAt
            val p = s.work.proposals.find { it.id == id && it.pending } ?: return@changeAt
            val next = when {
                points == null && validText(reason, 1000) -> ProposalState.REJECTED
                points == null || points !in 0..1_000_000 -> return@changeAt
                points == p.requested -> ProposalState.AGREED
                else -> ProposalState.COUNTER
            }
            if (next != p.state || points != p.offered)
                db.proposalStep(id, next, points ?: p.offered, true, now.toEpochMilli(),
                    if (points == null) reason else "")
        }

    fun answerProposal(actor: DemoProfile, expected: DemoAccounts, id: Long, accept: Boolean) =
        changeAt(actor, expected) { db, s, now ->
            if (actor.childId != s.child.id) return@changeAt
            val p = s.work.proposals.find { it.id == id && it.pending } ?: return@changeAt
            if (accept && p.state != ProposalState.COUNTER) return@changeAt
            db.proposalStep(id, if (accept) ProposalState.AGREED else ProposalState.WITHDRAWN,
                p.offered, false, now.toEpochMilli())
        }

    fun defineTask(actor: DemoProfile, expected: DemoAccounts, task: DemoTask?, rule: WorkRule) =
        change(actor, expected) { db, s ->
            if (actor != DemoProfile.PARENT || !rule.valid || (rule.limit != null && s.savings == null)) return@change
            if (task != null && task !in DemoTask.values() && task !in s.work.rules) return@change
            if (s.work.proposals.any { it.task == task }) return@change
            val key = task?.name ?: "T" + java.util.UUID.randomUUID()
            db.execSQL("""INSERT OR REPLACE INTO task_rules VALUES(?,?,?,?,?,?,?,?,?,?,?)""",
                arrayOf(key, normalized(rule.title), rule.points, normalized(rule.description), rule.limit,
                    rule.window.name, if (rule.shared) 1 else 0, if (rule.exclusive) 1 else 0, rule.minutes,
                    rule.photos.name, rule.photoLimit))
        }

    fun taskRate(actor: DemoProfile, expected: DemoAccounts, task: DemoTask, points: Long?) =
        change(actor, expected) { db, s ->
            if (actor != DemoProfile.PARENT || task !in s.work.rules ||
                s.work.proposals.any { it.task == task }) return@change
            if (points == null) db.delete("task_rates","child=? AND task=?",arrayOf(s.child.id.toString(),task.name))
            else if (points in 0..1_000_000) db.execSQL("INSERT OR REPLACE INTO task_rates VALUES(?,?,?)",
                arrayOf(s.child.id,task.name,points))
        }

    fun act(profile: DemoProfile, task: DemoTask, expected: DemoAccounts, review: Review = Review.APPROVE,
            note: String = "", unpaid: Boolean = false, award: Long? = null) =
        changeAt(profile, expected) { db, s, now ->
            val owner = profile == DemoProfile.PARENT
            val rule = s.work.rules[task]
            if (profile == DemoProfile.SECOND || (task !in DemoTask.values() && rule == null)) return@changeAt
            if (note.isNotBlank() && !validText(note, 1000)) return@changeAt
            if (review != Review.APPROVE && (if (owner) note.isBlank() else review != Review.CANCEL)) return@changeAt
            val run = s.work.open(task)
            val time = now.toEpochMilli()
            if (run?.steps?.lastOrNull()?.at?.let { time < it } == true) return@changeAt
            if (run == null && (task in s.work.blocked || (task in s.work.full) != unpaid)) return@changeAt
            if (run != null && unpaid) return@changeAt
            val rate = if (unpaid) 0L else run?.rate ?: s.rateFor(task)
            val reward = award ?: rate
            if (award != null && (!owner || review != Review.APPROVE || reward !in 0..1_000_000 ||
                    (run?.free == true && reward != 0L))) return@changeAt
            val next = s.family.advance(profile, task, review, reward)
            if (next == s.family) return@changeAt
            val step = next.state(task)
            if (step == TaskState.SUBMITTED && run?.canSubmit != true) return@changeAt
            val credit = if (step == TaskState.APPROVED) reward else 0L
            if (credit > 1_000_000_000L - s.points) return@changeAt
            val event = DemoEvent("${task.name}/${step.name}", credit, 0, reviewer = if (owner) OWNER else 0)
            val id = db.append(s, event, note, time)
            if (run == null) {
                db.execSQL("""INSERT INTO work_runs VALUES(?,?,?,?,?,?,?,?,?,?,'ACTIVE',0,?,0,?,?,NULL)""",
                    arrayOf(id,s.child.id,task.name,rule?.title ?: s.catalog[task]?.title.orEmpty(),
                        rule?.description.orEmpty(), rate, s.savings?.today?.toString(), if (unpaid) 1 else 0,
                        if (rule?.exclusive == true) 1 else 0, (rule?.minutes ?: MAX_WORK_MINUTES) * 60000L, time,
                        (rule?.photos ?: PhotoMode.OFF).name, rule?.photoLimit ?: 3))
            } else {
                db.updateRun(run.id, step, time, credit)
                if (step == TaskState.SUBMITTED) db.execSQL(
                    "UPDATE work_photos SET submission=? WHERE run=? AND submission IS NULL", arrayOf(id,run.id))
                if (!step.open) db.execSQL("UPDATE work_runs SET closedAt=? WHERE id=?", arrayOf(time,run.id))
                if (step == TaskState.APPROVED) s.work.proposals.find { it.task == task }?.let {
                    db.proposalStep(it.id, ProposalState.COMPLETED, it.offered, true, time)
                }
                if (step == TaskState.APPROVED && s.growth.enabled) {
                    db.execSQL("INSERT INTO xp_awards VALUES(?,?,?)", arrayOf(run.id,s.child.id,time))
                }
            }
        }

    fun levels(actor: DemoProfile, expected: DemoAccounts, enabled: Boolean, levels: List<Level>) =
        change(actor, expected) { db, s ->
            if (actor != DemoProfile.PARENT || !validLevels(levels)) return@change
            val id = s.child.id
            val next = levels.map { it.copy(title = normalized(it.title)) }
            val changed = next != s.growth.levels
            db.execSQL("INSERT OR REPLACE INTO growth VALUES(?,?,?)", arrayOf(id,
                if (enabled) 1 else 0, if (changed || s.growth.notice) 1 else 0))
            if (changed) {
                db.delete("levels", "child=?", arrayOf(id.toString()))
                for (level in next) db.execSQL("INSERT INTO levels VALUES(?,?,?)",
                    arrayOf(id, level.threshold, level.title))
            }
        }

    fun acknowledgeLevels(actor: DemoProfile, expected: DemoAccounts) =
        change(actor, expected) { db, s ->
            if (actor.childId == s.child.id && s.growth.enabled)
                db.execSQL("UPDATE growth SET notice=0 WHERE child=?", arrayOf(s.child.id))
        }

    fun bonus(actor: DemoProfile, expected: DemoAccounts, points: Long, reason: String) =
        change(actor, expected) { db, s ->
            if (actor != DemoProfile.PARENT || !validText(reason, 1000) ||
                points !in 1..(1_000_000_000L - s.points)) return@change
            db.append(s, DemoEvent("growth/bonus", points, 0, reviewer = OWNER), reason)
        }

    fun enableBadges(actor: DemoProfile, expected: DemoAccounts, enabled: Boolean) =
        change(actor, expected) { db, s ->
            if (actor != DemoProfile.PARENT || enabled == s.badges.enabled) return@change
            db.execSQL("UPDATE children SET badges=?,version=version+1 WHERE id=?", arrayOf(if (enabled) 1 else 0,s.child.id))
            if (enabled && s.badges.list.isEmpty()) {
                db.execSQL("INSERT INTO badges(child,name,criterion,threshold,points,icon) VALUES(?,'','FIRST',1,0,0)",
                    arrayOf(s.child.id))
            }
        }

    fun defineBadge(actor: DemoProfile, expected: DemoAccounts, id: Long?, rule: BadgeRule) =
        change(actor, expected) { db, s ->
            if (actor != DemoProfile.PARENT || !s.badges.enabled || !rule.valid) return@change
            val name = normalized(rule.name)
            if (id == null) {
                db.execSQL("""INSERT INTO badges(child,name,criterion,threshold,points,icon) VALUES(?,?,?,?,?,?)""",
                    arrayOf(s.child.id,name,rule.criterion.name,rule.threshold,rule.reward,rule.icon))
            } else {
                val old = s.badges.list.singleOrNull { it.id == id } ?: return@change
                val keep = old.rule.criterion == rule.criterion
                db.execSQL("""UPDATE badges SET name=?,criterion=?,threshold=?,points=?,icon=?,progress=? WHERE id=?""",
                    arrayOf(name,rule.criterion.name,rule.threshold,rule.reward,rule.icon,if (keep) old.progress else 0L,id))
            }
        }

    fun manualBadge(actor: DemoProfile, expected: DemoAccounts, id: Long) =
        changeAt(actor, expected) { db, s, now ->
            if (actor == DemoProfile.PARENT && s.badges.enabled &&
                s.badges.list.any { it.id == id && it.earned == null && it.rule.criterion == Criterion.MANUAL })
                db.grantBadge(id, now)
        }

    fun flagBadge(actor: DemoProfile, expected: DemoAccounts, id: Long, flagged: Boolean) =
        change(actor, expected) { db, s ->
            if ((flagged || actor == DemoProfile.PARENT) && actor != DemoProfile.SECOND &&
                s.badges.list.any { it.id == id && it.earned != null })
                db.execSQL("UPDATE badges SET flagged=? WHERE id=?", arrayOf(if (flagged) 1 else 0,id))
        }

    fun badgeReward(actor: DemoProfile, expected: DemoAccounts, id: Long, accept: Boolean) =
        changeAt(actor, expected) { db, s, now ->
            if (actor != DemoProfile.PARENT) return@changeAt
            val badge = s.badges.list.singleOrNull { it.id == id && it.decision == RewardState.WAITING }
                ?: return@changeAt
            if (accept) {
                if (badge.reward !in 1..(1_000_000_000L - s.points)) return@changeAt
                db.append(s, DemoEvent("growth/badge/$id", badge.reward, 0, reviewer = OWNER), badge.rule.name)
            }
            val result = if (accept) RewardState.ACCEPTED else RewardState.DECLINED
            db.execSQL("UPDATE badges SET decision=?,decided=? WHERE id=?", arrayOf(result.name,now.toEpochMilli(),id))
        }

    fun configure(actor: DemoProfile, expected: DemoAccounts, individual: Boolean, rate: Rate?) =
        change(actor, expected) { db, state ->
            if (actor != DemoProfile.PARENT || rate?.valid == false) return@change
            val owner = if (individual) state.child.id else 0L
            if (rate == null) db.delete("rates", "owner=?", arrayOf(owner.toString()))
            else db.execSQL("INSERT OR REPLACE INTO rates VALUES(?,?,?)", arrayOf(owner, rate.points, rate.minor))
        }

    fun threshold(actor: DemoProfile, expected: DemoAccounts, kind: Kind, minor: Long?) =
        change(actor, expected) { db, _ ->
            if (actor != DemoProfile.PARENT || (minor != null && minor !in 0..MAX_OPERATION)) return@change
            if (minor == null) db.delete("thresholds", "kind=?", arrayOf(kind.name))
            else {
                db.execSQL("INSERT OR REPLACE INTO thresholds VALUES(?,?)", arrayOf(kind.name, minor))
                db.execSQL("""UPDATE requests SET needsBoth=1 WHERE kind=? AND amount>?
                    AND stage IN ('PENDING','AWAITING_HANDOVER')""", arrayOf(kind.name, minor))
                if (kind == Kind.REPAYMENT) {
                    db.execSQL("""UPDATE requests SET needsBoth=1 WHERE kind='LOAN' AND reaction='AUTO'
                        AND amount>? AND stage='PENDING'""", arrayOf(minor))
                }
                db.recheckHandover()
            }
        }

    fun reviewer(actor: DemoProfile, expected: DemoAccounts, enabled: Boolean) =
        change(actor, expected) { db, _ ->
            if (actor != DemoProfile.PARENT) return@change
            db.execSQL("UPDATE reviewer SET enabled=?", arrayOf(if (enabled) 1 else 0))
            if (!enabled) {
                db.execSQL("""UPDATE requests SET autoSuspended=1 WHERE kind='LOAN' AND reaction='AUTO'
                    AND stage='POSTED' AND (approvals & 2)<>0""")
                db.execSQL("UPDATE requests SET approvals=approvals & 1 WHERE stage IN ('PENDING','AWAITING_HANDOVER')")
                db.recheckHandover()
            }
        }

    private fun SQLiteDatabase.submit(current: DemoAccounts, request: Request): Long {
        val id = insertOrThrow("requests", null, ContentValues().apply {
            put("child", current.child.id)
            put("kind", request.kind.name)
            put("amount", request.amount)
            put("packetPoints", request.quote?.rate?.points)
            put("packetMinor", request.quote?.rate?.minor)
            put("packets", request.quote?.count)
            put("note", request.note)
            put("stage", request.stage.name)
            put("goal", request.goalId)
            put("loanRef", request.loanId)
            put("recipient", request.recipient?.id)
            put("original", request.original)
            put("automatic", request.automatic)
            put("needsBoth", current.needsBoth(request.kind, request.amount))
            put("approvals", request.approvals)
        })
        append(current, DemoEvent(request.kind.name + "/" + request.stage.name, 0,
            if (request.stage == Stage.POSTED) request.delta else 0L, id,
            reviewer = if (request.kind == Kind.CORRECTION) OWNER else request.approvals))
        return id
    }

    fun loanLimit(actor: DemoProfile, expected: DemoAccounts, limit: Long) = change(actor, expected) { db, state ->
        if (actor != DemoProfile.PARENT || limit !in 0..MAX_BALANCE) return@change
        db.execSQL("UPDATE children SET loanLimit=?, version=version+1 WHERE id=?", arrayOf(limit, state.child.id))
    }

    fun borrow(actor: DemoProfile, expected: DemoAccounts, amount: Long, purpose: String) =
        change(actor, expected) { db, state ->
            if (!state.canBorrow(actor, amount, purpose)) return@change
            db.submit(state, Request(0, Kind.LOAN, amount, note = normalized(purpose)))
        }

    fun offer(actor: DemoProfile, expected: DemoAccounts, id: Long, terms: LoanTerms) =
        change(actor, expected) { db, state ->
            val loan = state.pending.find { it.kind == Kind.LOAN && it.id == id } ?: return@change
            if (actor != DemoProfile.PARENT || !terms.valid(loan.amount) || loan.terms == terms) return@change
            val both = loan.needsBoth || (terms.arrears == ArrearsPolicy.AUTO &&
                state.needsBoth(Kind.REPAYMENT, loan.amount, loan.id))
            db.execSQL("""UPDATE requests SET months=?,bps=?,reaction=?,accepted=0,approvals=0,
                needsBoth=? WHERE id=?""", arrayOf(terms.months, terms.bps, terms.arrears.name, if (both) 1 else 0, id))
            db.append(state, DemoEvent("LOAN/OFFER", 0, 0, id, reviewer = OWNER),
                "${terms.months}/${terms.bps}/${terms.arrears.name}")
        }

    fun acceptTerms(actor: DemoProfile, expected: DemoAccounts, id: Long) = change(actor, expected) { db, state ->
        if (actor.childId != state.child.id || state.pending.none {
            it.kind == Kind.LOAN && it.id == id && it.terms != null && !it.accepted
        }) return@change
        db.execSQL("UPDATE requests SET accepted=1 WHERE id=?", arrayOf(id))
        db.append(state, DemoEvent("LOAN/ACCEPT", 0, 0, id))
    }

    fun repay(actor: DemoProfile, expected: DemoAccounts, id: Long, amount: Long) =
        change(actor, expected) { db, state ->
            if (!state.canPay(actor, id, amount)) return@change
            db.submit(state, Request(0, Kind.REPAYMENT, amount, loanId = id))
        }

    fun cash(actor: DemoProfile, expected: DemoAccounts, kind: Kind, amount: Long, note: String) =
        change(actor, expected) { db, state ->
            val request = state.cashRequest(actor, kind, amount, note) ?: return@change
            db.submit(state, request)
        }

    fun exchange(actor: DemoProfile, expected: DemoAccounts, count: Long) = change(actor, expected) { db, state ->
        if (actor.childId != state.child.id) return@change
        val quote = state.quote(count) ?: return@change
        db.submit(state, Request(0, Kind.EXCHANGE, quote.minor, quote))
    }

    fun createGoal(actor: DemoProfile, expected: DemoAccounts, name: String, target: Long, separate: Boolean) =
        change(actor, expected) { db, state ->
            if (actor == DemoProfile.SECOND || !validText(name, 100) || target !in 1..MAX_BALANCE) return@change
            val id = db.insertOrThrow("goals", null, ContentValues().apply {
                put("child", state.child.id)
                put("name", normalized(name))
                put("target", target)
                put("separate", separate)
            })
            db.append(state, DemoEvent("goal/create", 0, 0, goalId = id))
        }

    fun allocate(actor: DemoProfile, expected: DemoAccounts, id: Long, amount: Long) =
        change(actor, expected) { db, state ->
            if (actor.childId != state.child.id || amount !in 1..MAX_OPERATION || amount > state.available ||
                state.goals.none { it.id == id && !it.archived && it.separate }) return@change
            db.execSQL("UPDATE goals SET allocated=allocated+? WHERE id=?", arrayOf(amount, id))
            db.append(state, DemoEvent("goal/allocate", 0, 0, goalId = id, allocation = amount))
        }

    fun archive(actor: DemoProfile, expected: DemoAccounts, id: Long) = change(actor, expected) { db, state ->
        if (actor == DemoProfile.SECOND || state.goals.none { it.id == id && it.canArchive(state) }) return@change
        db.execSQL("UPDATE goals SET archived=1 WHERE id=?", arrayOf(id))
        db.append(state, DemoEvent("goal/archive", 0, 0, goalId = id))
    }

    fun fromGoal(actor: DemoProfile, expected: DemoAccounts, id: Long, kind: Kind, amount: Long) =
        change(actor, expected) { db, state ->
            val request = state.goalRequest(actor, id, kind, amount) ?: return@change
            db.submit(state, request)
        }

    fun enableTransfers(actor: DemoProfile, expected: DemoAccounts, enabled: Boolean) =
        change(actor, expected) { db, state ->
            if (actor != DemoProfile.PARENT || state.transfersEnabled == enabled) return@change
            db.execSQL("UPDATE children SET canSend=?,version=version+1 WHERE id=?",
                arrayOf(if (enabled) 1 else 0, state.child.id))
        }

    fun transfer(actor: DemoProfile, expected: DemoAccounts, to: Recipient, amount: Long, note: String) =
        change(actor, expected) { db, state ->
            if (!state.canTransfer(actor, to, amount, note)) return@change
            db.submit(state, Request(0, Kind.TRANSFER, amount, note = normalized(note), recipient = to))
        }

    private fun SQLiteDatabase.cancelIncoming(recipient: Long) {
        val incoming = buildList {
            rawQuery("""SELECT child,id FROM requests WHERE recipient=? AND kind='TRANSFER'
                AND stage='PENDING' ORDER BY id""", arrayOf(recipient.toString())).use {
                while (it.moveToNext()) add(it.getLong(0) to it.getLong(1))
            }
        }
        for ((sender, id) in incoming) {
            val state = read(this, sender)
            execSQL("UPDATE requests SET stage='CANCELLED' WHERE id=?", arrayOf(id))
            append(state, DemoEvent("TRANSFER/CANCELLED", 0, 0, id, reviewer = OWNER))
        }
    }

    fun correct(actor: DemoProfile, expected: DemoAccounts, original: Long, amount: Long, reason: String) =
        change(actor, expected) { db, state ->
            if (actor != DemoProfile.PARENT || !validText(reason, 1000)) return@change
            val reversal = state.reversal(original, amount) ?: return@change
            db.submit(state, Request(0, Kind.CORRECTION, amount, note = normalized(reason),
                original = original, recipient = reversal.original.recipient))
        }

    fun decide(actor: DemoProfile, expected: DemoAccounts, id: Long, decision: Decision) = changeAt(actor, expected) { db, state, now ->
        val request = state.pending.find { it.id == id } ?: return@changeAt
        val stage = state.decide(actor, request, decision) ?: return@changeAt
        val reviewer = state.policy.bit(actor)
        val approvals = if (decision == Decision.APPROVE) request.approvals or reviewer else request.approvals
        val posted = stage == Stage.POSTED
        val reversal = if (posted && request.kind == Kind.CORRECTION) state.reversal(request) ?: return@changeAt else null
        if (posted && (request.kind == Kind.TRANSFER || reversal?.original?.kind == Kind.TRANSFER)) {
            val to = request.recipient ?: return@changeAt
            if (to !in db.recipients(state.child.id)) return@changeAt
            val prior = read(db, to.id, now)
            if (db.closeMonths(to.id, now) != null) return@changeAt
            val receiver = finish(db, prior, read(db, to.id, now), now)
            val incoming = if (reversal == null) request.amount else -request.amount
            if (incoming !in -receiver.available..(MAX_BALANCE - receiver.minor)) return@changeAt
            // Both entries and the request commit in this single SQLite transaction.
            db.append(receiver, DemoEvent(request.kind.name + "/RECEIVED", 0, incoming, id, reviewer = reviewer))
            finish(db, receiver, read(db, to.id, now), now)
        }
        db.execSQL("UPDATE requests SET stage=?, approvals=? WHERE id=?", arrayOf(stage.name, approvals, id))
        reversal?.loan?.let {
            db.execSQL("INSERT INTO loan_adjustments(request,loan,original,interest,principal) VALUES(?,?,?,?,?)",
                arrayOf(id, it.id, reversal.original.id, it.interest, it.principal))
        }
        if (posted && request.kind == Kind.LOAN) {
            val start = requireNotNull(state.savings).today
            db.execSQL("UPDATE requests SET started=? WHERE id=?", arrayOf(start.toString(), id))
        }
        if (posted && request.kind == Kind.REPAYMENT) {
            db.recordPayment(id, requireNotNull(request.loanId), requireNotNull(state.repaymentSplit(request)))
        }
        val goalId = reversal?.original?.goalId ?: request.goalId
        val allocation = reversal?.allocation ?: if (posted && goalId != null) -request.amount else 0L
        if (allocation != 0L) {
            db.execSQL("UPDATE goals SET allocated=allocated+? WHERE id=?", arrayOf(allocation, goalId))
        }
        db.append(state, DemoEvent(request.kind.name + "/" + stage.name,
            if (posted) reversal?.points ?: -(request.quote?.points ?: 0L) else 0L,
            if (posted) reversal?.minor ?: request.delta else 0L, id, goalId, allocation, reviewer))
    }
}
