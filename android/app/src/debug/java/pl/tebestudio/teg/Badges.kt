package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import java.time.Instant

enum class Criterion { FIRST, COUNT, WORK_TIME, EARNED_POINTS, BALANCE, GOAL, PAID_OFF, MANUAL }
enum class RewardState { NONE, WAITING, ACCEPTED, DECLINED }

data class BadgeRule(val name: String, val criterion: Criterion, val threshold: Long = 1,
                     val reward: Long = 0, val icon: Int = 0) {
    val valid get() = validText(name, 100) && reward in 0..1_000_000_000L && icon in 0..3 &&
        when (criterion) {
            Criterion.COUNT, Criterion.EARNED_POINTS, Criterion.WORK_TIME -> threshold > 0
            Criterion.BALANCE -> threshold in 1..MAX_BALANCE
            else -> threshold == 1L
        }
}

data class Badge(val id: Long, val rule: BadgeRule, val progress: Long, val earned: Long?,
                 val reward: Long, val decision: RewardState, val flagged: Boolean)
data class Badges(val enabled: Boolean = false, val list: List<Badge> = emptyList())

internal fun SQLiteDatabase.addBadges() {
    execSQL("ALTER TABLE children ADD COLUMN badges INTEGER NOT NULL DEFAULT 0")
    execSQL("""CREATE TABLE badges(id INTEGER PRIMARY KEY, child INTEGER NOT NULL, name TEXT NOT NULL,
        criterion TEXT NOT NULL, threshold INTEGER NOT NULL, points INTEGER NOT NULL, icon INTEGER NOT NULL,
        progress INTEGER NOT NULL DEFAULT 0, earned INTEGER, reward INTEGER NOT NULL DEFAULT 0,
        decision TEXT NOT NULL DEFAULT 'NONE', decided INTEGER, flagged INTEGER NOT NULL DEFAULT 0)""")
    execSQL("CREATE INDEX child_badges ON badges(child,id)")
}

internal fun SQLiteDatabase.badges(child: Long): Badges {
    val args = arrayOf(child.toString())
    val enabled = rawQuery("SELECT badges FROM children WHERE id=?", args).use { it.moveToFirst(); it.getInt(0) == 1 }
    val list = buildList {
        rawQuery("""SELECT id,name,criterion,threshold,points,icon,progress,earned,reward,decision,flagged
            FROM badges WHERE child=? ORDER BY id""", args).use {
            while (it.moveToNext()) add(Badge(it.getLong(0),
                BadgeRule(it.getString(1), Criterion.valueOf(it.getString(2)), it.getLong(3), it.getLong(4), it.getInt(5)),
                it.getLong(6), if (it.isNull(7)) null else it.getLong(7), it.getLong(8),
                RewardState.valueOf(it.getString(9)), it.getInt(10) == 1))
        }
    }
    return Badges(enabled, list)
}

internal fun SQLiteDatabase.grantBadge(id: Long, now: Instant) {
    execSQL("""UPDATE badges SET earned=?,reward=points,
        decision=CASE WHEN points>0 THEN 'WAITING' ELSE 'NONE' END WHERE id=? AND earned IS NULL""",
        arrayOf(now.toEpochMilli(), id))
}

// Compare confirmations inside the same transaction. Enabling the feature or changing
// a definition alone never replays old events.
internal fun SQLiteDatabase.evaluateBadges(before: DemoAccounts, after: DemoAccounts, now: Instant): Boolean {
    if (!before.badges.enabled || !after.badges.enabled || !after.child.active ||
        before.revision == after.revision || after.savings?.blocked != null) return false
    val pending = before.work.runs.filter { it.state == TaskState.SUBMITTED }.map { it.id }.toSet()
    val approved = after.work.runs.filter { it.state == TaskState.APPROVED && it.id in pending }
    val earned = after.history.drop(before.history.size).filter {
        it.source.endsWith("/APPROVED") || it.source.startsWith("growth/")
    }.sumOf { it.points }
    var changed = false
    for (badge in after.badges.list) {
        if (badge.earned != null) continue
        val rule = badge.rule
        val increment = when (rule.criterion) {
            Criterion.FIRST, Criterion.COUNT -> approved.size.toLong()
            Criterion.WORK_TIME -> approved.sumOf { it.spent }
            Criterion.EARNED_POINTS -> earned
            Criterion.BALANCE -> if (before.minor < rule.threshold && after.minor >= rule.threshold) rule.threshold else 0
            Criterion.GOAL -> if (after.goals.any { goal ->
                !goal.archived && goal.progress(after) >= goal.target &&
                    before.goals.find { it.id == goal.id }?.let { it.progress(before) < it.target } == true
            }) 1L else 0L
            Criterion.PAID_OFF -> if (after.loans.any { loan ->
                after.debt(loan.id)?.total == 0L && (before.debt(loan.id)?.total ?: 0L) > 0L
            }) 1L else 0L
            Criterion.MANUAL -> 0L
        }
        if (increment <= 0L) continue
        val progress = Math.addExact(badge.progress, increment)
        execSQL("UPDATE badges SET progress=? WHERE id=?", arrayOf(progress, badge.id))
        if (progress >= rule.threshold) grantBadge(badge.id, now)
        changed = true
    }
    return changed
}
