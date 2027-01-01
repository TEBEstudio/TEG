package pl.tebestudio.teg

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

internal enum class RangeKind { DAY, WEEK, MONTH, YEAR, CUSTOM }

internal data class ReportRange(val from: LocalDate, val through: LocalDate) {
    init { require(!through.isBefore(from)) }
    operator fun contains(date: LocalDate) = date >= from && date <= through
}

internal fun RangeKind.range(date: LocalDate, end: LocalDate, today: LocalDate): ReportRange? {
    if (date > today) return null
    val first = when (this) {
        RangeKind.WEEK -> Window.WEEK.start(date)
        RangeKind.MONTH -> date.withDayOfMonth(1)
        RangeKind.YEAR -> date.withDayOfYear(1)
        else -> date
    }
    val last = when (this) {
        RangeKind.DAY -> date
        RangeKind.WEEK -> first.plusDays(6)
        RangeKind.MONTH -> date.withDayOfMonth(date.lengthOfMonth())
        RangeKind.YEAR -> date.withDayOfYear(date.lengthOfYear())
        RangeKind.CUSTOM -> if (end < date || end > today) return null else end
    }
    return ReportRange(first, minOf(last, today))
}

internal data class Posting(
    val id: Long, val child: Long, val day: LocalDate?, val source: String, val points: Long,
    val minor: Long, val allocation: Long, val original: Long?, val request: Long?
)

internal data class WorkSample(val task: DemoTask, val title: String, val millis: Long?, val day: LocalDate)

internal data class Report(
    val range: ReportRange, val generated: Instant, val currency: String, val scope: List<Child>,
    val family: Boolean, val partial: Boolean, val revision: Long, val opening: Long, val openingPoints: Long,
    val entries: List<Posting>, val goals: Long, val principal: Long, val interestDue: Long,
    val principalPaid: Long, val interestPaid: Long, val work: List<WorkSample>,
    val rejected: Int, val returns: Int, val revised: Int, val pending: Int,
    val laterCorrections: List<Posting>
) {
    val closing = opening + entries.sumOf { it.minor }
    val points = openingPoints + entries.sumOf { it.points }
    val earned = entries.filter { it.source.endsWith("/APPROVED") || it.source.startsWith("growth/") }.sumOf { it.points }
    val corrections = entries.filter { it.original != null && (it.minor != 0L || it.points != 0L) }
    val average = work.mapNotNull { it.millis }.let { if (it.isEmpty()) null else it.sum() / it.size }
    val transfersIn = entries.filter { it.source == "TRANSFER/RECEIVED" }.sumOf { it.minor }
    val transfersOut = -amount("TRANSFER/POSTED")
    fun amount(source: String) = entries.filter { it.source == source }.sumOf { it.minor }
}

// Read the ledger and all linked work decisions from one SQLite snapshot. No implicit settlement.
internal fun DemoStore.report(actor: DemoProfile, childId: Long?, range: ReportRange): Report = transaction { db ->
    val now = clock.instant()
    val today = requireNotNull(db.businessDay(now))
    require(range.through <= today)
    val live = children()
    val roster = if (actor == DemoProfile.PARENT && childId == null) ledgerProfiles()
        else live.filter { childId == null || it.id == childId }
    require(roster.isNotEmpty() && (actor == DemoProfile.PARENT ||
        (actor.childId != null && actor.childId == childId && roster.single().active)))
    val scope = roster.map { it.id }.toSet()
    val postings = buildList {
        val args = scope.map { it.toString() }.toTypedArray()
        db.rawQuery("""SELECT e.id,e.child,e.effective,e.source,e.points,e.minor,e.allocation,r.original,e.request
            FROM events e LEFT JOIN requests r ON r.id=e.request
            WHERE e.child IN (${args.joinToString { "?" }}) ORDER BY e.id""", args).use { rows ->
            while (rows.moveToNext()) add(Posting(rows.getLong(0), rows.getLong(1),
                rows.getString(2)?.let(LocalDate::parse), rows.getString(3).substringBefore('#'),
                rows.getLong(4),rows.getLong(5),rows.getLong(6),
                if (rows.isNull(7)) null else rows.getLong(7), if (rows.isNull(8)) null else rows.getLong(8)))
        }
    }
    val prior = postings.filter { it.day == null || it.day < range.from }
    val period = postings.filter { it.day != null && it.day in range }
    val byId = postings.associateBy { it.id }
    val ids = period.filter { it.minor != 0L }.mapNotNull { it.request }.toSet()
    val later = postings.filter { it.original in ids && it.day != null && it.day > range.through && it.minor != 0L }
    var partial = postings.any { it.day == null }
    var principal = 0L
    var due = 0L
    var paid = 0L
    var fees = 0L
    val samples = mutableListOf<WorkSample>()
    var rejected = 0
    var returns = 0
    var revised = 0
    var pending = 0
    for (child in scope) {
        val plan = db.savings(child, today)
        val lastMonth = minOf(YearMonth.from(range.through), YearMonth.from(today).minusMonths(1))
        val opened = db.rawQuery("SELECT opened FROM children WHERE id=?",arrayOf(child.toString())).use {
            it.moveToFirst(); it.getString(0)?.let(LocalDate::parse)
        }
        if (live.any { it.id == child } && (plan.blocked != null || opened == null || (YearMonth.from(opened) <= lastMonth &&
                plan.periods.none { it.month == lastMonth }))) partial = true
        for (loan in db.loans(db.requests(child)).filter { it.start <= range.through }) {
            val payments = loan.payments.filter { it.date <= range.through }
            val debt = loan.copy(payments = payments).debt(range.through)
            principal += debt.principal
            due += debt.interest
            for (p in payments.filter { it.date in range && it.adjusts == null }) {
                paid += p.principal
                fees += p.interest
            }
        }
        for (run in inspectRestored(child).work.runs) {
            val steps = run.steps.filter { step -> byId[step.event]?.day?.let { it <= range.through } == true }
            if (steps.lastOrNull()?.state == TaskState.SUBMITTED) pending++
            val decisions = steps.filter { byId.getValue(it.event).day!! in range }
            val count = decisions.count { it.state == TaskState.RETURNED }
            returns += count
            if (count > 0) revised++
            rejected += decisions.count { it.state == TaskState.REJECTED }
            val approval = decisions.find { it.state == TaskState.APPROVED } ?: continue
            samples += WorkSample(run.task, run.title, run.spent.takeIf { run.steps.all { it.at != null } },
                requireNotNull(byId.getValue(approval.event).day))
        }
    }
    Report(range,now,requireNotNull(db.settings()).currency,roster,childId == null,partial,
        postings.lastOrNull()?.id ?: 0L,prior.sumOf { it.minor },prior.sumOf { it.points },period,
        prior.sumOf { it.allocation } + period.sumOf { it.allocation },principal,due,paid,fees,
        samples,rejected,returns,revised,pending,later)
}
