package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

// Synthetic reviewers have distinct bits. The second reviewer can only decide requests.
const val OWNER = 1
const val REVIEWER = 2
const val BOTH = OWNER or REVIEWER

data class DailyLimit(val minor: Long, val kinds: Set<Kind>)

data class ApprovalPolicy(val thresholds: Map<Kind, Long>, val secondEnabled: Boolean,
                          val daily: DailyLimit? = null) {
    fun needsBoth(kind: Kind, amount: Long) = thresholds[kind]?.let { amount > it } ?: false
    fun bit(actor: DemoProfile) = when {
        actor == DemoProfile.PARENT -> OWNER
        actor == DemoProfile.SECOND && secondEnabled -> REVIEWER
        else -> 0
    }
}

internal fun SQLiteDatabase.addApprovals() {
    execSQL("CREATE TABLE thresholds(kind TEXT PRIMARY KEY, minor INTEGER NOT NULL)")
    execSQL("CREATE TABLE reviewer(enabled INTEGER NOT NULL)")
    execSQL("INSERT INTO reviewer VALUES(0)")
    execSQL("ALTER TABLE requests ADD COLUMN needsBoth INTEGER NOT NULL DEFAULT 0")
    execSQL("ALTER TABLE requests ADD COLUMN approvals INTEGER NOT NULL DEFAULT 0")
    execSQL("UPDATE requests SET approvals=1 WHERE stage IN ('AWAITING_HANDOVER','POSTED')")
    execSQL("ALTER TABLE events ADD COLUMN reviewer INTEGER NOT NULL DEFAULT 0")
}

internal fun SQLiteDatabase.addDailyLimits() {
    execSQL("CREATE TABLE daily_limits(child INTEGER PRIMARY KEY, minor INTEGER NOT NULL, kinds TEXT NOT NULL)")
    execSQL("CREATE INDEX request_days ON events(request,child,id)")
}

internal fun SQLiteDatabase.approvalPolicy(child: Long? = null): ApprovalPolicy {
    val thresholds = mutableMapOf<Kind, Long>()
    rawQuery("SELECT kind,minor FROM thresholds", null).use {
        while (it.moveToNext()) thresholds[Kind.valueOf(it.getString(0))] = it.getLong(1)
    }
    val enabled = rawQuery("SELECT enabled FROM reviewer", null).use { it.moveToFirst(); it.getInt(0) == 1 }
    val daily = child?.let { id ->
        rawQuery("SELECT minor,kinds FROM daily_limits WHERE child=?", arrayOf(id.toString())).use {
            if (it.moveToFirst()) DailyLimit(it.getLong(0), it.getString(1).split(',').map(Kind::valueOf).toSet())
            else null
        }
    }
    return ApprovalPolicy(thresholds, enabled, daily)
}

fun DemoAccounts.needsBoth(kind: Kind, amount: Long, except: Long? = null): Boolean {
    if (policy.needsBoth(kind, amount)) return true
    val limit = policy.daily ?: return false
    if (kind !in limit.kinds) return false
    val today = savings?.today ?: return true
    val counted = requests.asSequence().filter {
        it.id != except && it.day == today && it.kind in limit.kinds &&
            (it.stage == Stage.POSTED || (it.open && it.kind != Kind.CORRECTION && it.kind != Kind.DEPOSIT))
    }.sumOf { it.amount }
    return counted > limit.minor - amount
}

internal fun SQLiteDatabase.latchDailyLimit(s: DemoAccounts): Boolean {
    if (s.policy.daily == null) return false
    val affected = s.pending.filter { r ->
        !r.needsBoth && (s.needsBoth(r.kind, r.amount, r.id) ||
            (r.terms?.arrears == ArrearsPolicy.AUTO && s.needsBoth(Kind.REPAYMENT, r.amount, r.id)))
    }
    if (affected.isEmpty()) return false
    for (r in affected) execSQL("UPDATE requests SET needsBoth=1 WHERE id=?", arrayOf(r.id))
    recheckHandover()
    return true
}

// Tightening also applies before a physical handover. Relaxing never clears a latched requirement.
internal fun SQLiteDatabase.recheckHandover() {
    execSQL("""UPDATE requests SET stage='PENDING' WHERE stage='AWAITING_HANDOVER'
        AND (approvals=0 OR (needsBoth=1 AND approvals<>3))""")
}
