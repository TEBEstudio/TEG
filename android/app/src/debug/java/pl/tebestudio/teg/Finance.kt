package pl.tebestudio.teg

import java.math.BigDecimal

const val MAX_OPERATION = 10_000_000L
const val MAX_BALANCE = 100_000_000L

fun parseMoney(input: String, limit: Long = MAX_OPERATION): Long? {
    val value = input.trim().replace(',', '.')
    if (!value.matches(Regex("[0-9]{1,7}(\\.[0-9]{1,2})?"))) return null
    return BigDecimal(value).movePointRight(2).longValueExact().takeIf { it in 1..limit }
}

data class Rate(val points: Long, val minor: Long) {
    val valid get() = points in 1..1_000_000L && minor in 1..MAX_OPERATION
    fun quote(count: Long, available: Long, balance: Long): Quote? {
        if (!valid || count !in 1..10_000L || balance !in 0..MAX_BALANCE) return null
        val quote = Quote(this, count)
        return quote.takeIf { it.points <= available && it.minor <= MAX_OPERATION && it.minor <= MAX_BALANCE - balance }
    }
}

data class Quote(val rate: Rate, val count: Long) {
    val points get() = Math.multiplyExact(rate.points, count)
    val minor get() = Math.multiplyExact(rate.minor, count)
}

enum class Kind { EXCHANGE, DEPOSIT, WITHDRAWAL, RELEASE, LOAN, REPAYMENT, TRANSFER, CORRECTION }
enum class Stage { PENDING, AWAITING_HANDOVER, POSTED, REJECTED, CANCELLED }
enum class Decision { APPROVE, HAND_OVER, REJECT, CANCEL }

data class Request(
    val id: Long, val kind: Kind, val amount: Long,
    val quote: Quote? = null, val note: String = "", val stage: Stage = Stage.PENDING,
    val goalId: Long? = null, val needsBoth: Boolean = false, val approvals: Int = 0,
    val loanId: Long? = null, val terms: LoanTerms? = null, val accepted: Boolean = false,
    val started: java.time.LocalDate? = null, val automatic: Boolean = false, val autoSuspended: Boolean = false,
    val recipient: Recipient? = null, val original: Long? = null, val day: java.time.LocalDate? = null
) {
    val open get() = stage == Stage.PENDING || stage == Stage.AWAITING_HANDOVER
    val delta get() = when (kind) {
        Kind.WITHDRAWAL, Kind.REPAYMENT, Kind.TRANSFER -> -amount
        Kind.RELEASE -> 0L
        else -> amount
    }
}

data class Policies(val family: Rate? = null, val individual: Rate? = null) {
    val effective get() = individual ?: family
}

data class CatalogItem(val title: String, val reward: Long)
data class DemoEvent(val source: String, val points: Long, val minor: Long, val requestId: Long? = null,
    val goalId: Long? = null, val allocation: Long = 0, val reviewer: Int = 0,
    val effective: java.time.LocalDate? = null, val recorded: Long? = null, val peer: Long? = null,
    val original: Long? = null, val runId: Long? = null, val reason: String = "")

data class DemoAccounts(
    val family: FamilySnapshot, val points: Long, val minor: Long,
    val history: List<DemoEvent>, val catalog: Map<DemoTask, CatalogItem>,
    val notes: Map<DemoTask, String>, val revision: Long, val child: Child,
    val version: Long, val policies: Policies, val requests: List<Request>, val goals: List<Goal>,
    val policy: ApprovalPolicy, val savings: Savings? = null,
    val loanLimit: Long = 0, val loans: List<Loan> = emptyList(),
    val transfersEnabled: Boolean = false, val recipients: List<Recipient> = emptyList(),
    val work: WorkBoard = WorkBoard(), val growth: Growth = Growth(), val badges: Badges = Badges()
) {
    val pending get() = requests.filter { it.open }
    val availablePoints get() = points - pending.sumOf { it.quote?.points ?: 0L }
    val reserved get() = pending.filter {
        it.kind == Kind.TRANSFER || it.kind == Kind.REPAYMENT || (it.kind == Kind.WITHDRAWAL && it.goalId == null)
    }.sumOf { it.amount }
    val allocated get() = goals.sumOf { it.allocated }
    val available get() = minor - reserved - allocated

    fun goalRequest(actor: DemoProfile, id: Long, kind: Kind, amount: Long): Request? {
        if (!accepts(actor) || actor.childId != child.id || amount !in 1..MAX_OPERATION) return null
        val goal = goals.find { it.id == id && it.separate && !it.archived } ?: return null
        if (kind !in listOf(Kind.WITHDRAWAL, Kind.RELEASE) || amount > goal.free(this)) return null
        return Request(0, kind, amount, goalId = id)
    }

    fun cashRequest(actor: DemoProfile, kind: Kind, amount: Long, note: String): Request? {
        if (!accepts(actor) || actor == DemoProfile.SECOND || amount !in 1..MAX_OPERATION) return null
        if ((note.isNotBlank() || kind == Kind.DEPOSIT) && !validText(note, 1000)) return null
        when (kind) {
            Kind.EXCHANGE, Kind.RELEASE, Kind.LOAN, Kind.REPAYMENT, Kind.TRANSFER, Kind.CORRECTION -> return null
            Kind.WITHDRAWAL -> if (actor.childId != child.id || amount > available) return null
            Kind.DEPOSIT -> if (amount > MAX_BALANCE - minor) return null
        }
        val both = needsBoth(kind, amount)
        val stage = if (actor == DemoProfile.PARENT && !both) Stage.POSTED else Stage.PENDING
        return Request(0, kind, amount, note = normalized(note), stage = stage,
            needsBoth = both, approvals = policy.bit(actor))
    }

    fun quote(count: Long) = policies.effective?.quote(count, availablePoints, minor)
    fun accepts(actor: DemoProfile) = child.active && (policy.bit(actor) != 0 || actor.childId == child.id)

    fun decide(actor: DemoProfile, request: Request, decision: Decision): Stage? {
        if (!accepts(actor) || !request.open) return null
        val reviewer = policy.bit(actor)
        val both = request.needsBoth || needsBoth(request.kind, request.amount, request.id)
        return when (decision) {
            Decision.CANCEL -> Stage.CANCELLED.takeIf { request.kind != Kind.CORRECTION && actor.childId == child.id && request.stage == Stage.PENDING &&
                (request.approvals == 0 || request.kind == Kind.LOAN) }
            Decision.REJECT -> Stage.REJECTED.takeIf { reviewer != 0 }
            Decision.HAND_OVER -> Stage.POSTED.takeIf {
                reviewer != 0 && request.stage == Stage.AWAITING_HANDOVER &&
                    request.approvals != 0 && (!both || request.approvals == BOTH) &&
                    request.kind == Kind.WITHDRAWAL && request.amount <= minor
            }
            Decision.APPROVE -> when {
                reviewer == 0 || request.stage != Stage.PENDING || (request.approvals and reviewer) != 0 -> null
                request.kind == Kind.LOAN && (!request.accepted || request.terms?.valid(request.amount) != true ||
                    savings == null || request.amount > MAX_BALANCE - minor) -> null
                request.kind == Kind.REPAYMENT && repaymentSplit(request) == null -> null
                request.kind == Kind.TRANSFER && (request.recipient == null || available < 0) -> null
                both && (request.approvals or reviewer) != BOTH -> Stage.PENDING
                request.kind == Kind.CORRECTION -> Stage.POSTED.takeIf { reversal(request)?.fits(this) == true }
                request.kind == Kind.REPAYMENT || request.kind == Kind.TRANSFER -> Stage.POSTED
                request.kind == Kind.RELEASE -> Stage.POSTED.takeIf {
                    goals.any { it.id == request.goalId && !it.archived && it.free(this) >= request.amount }
                }
                request.kind == Kind.WITHDRAWAL -> Stage.AWAITING_HANDOVER
                request.amount <= MAX_BALANCE - minor -> Stage.POSTED
                else -> null
            }
        }
    }
}
