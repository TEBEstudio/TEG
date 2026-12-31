package pl.tebestudio.teg

import java.math.BigDecimal

const val MAX_OPERATION = 10_000_000L
const val MAX_BALANCE = 100_000_000L

fun parseMoney(input: String): Long? {
    val value = input.trim().replace(',', '.')
    if (!value.matches(Regex("[0-9]{1,7}(\\.[0-9]{1,2})?"))) return null
    return BigDecimal(value).movePointRight(2).longValueExact().takeIf { it in 1..MAX_OPERATION }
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

enum class Kind { EXCHANGE }
enum class Stage { PENDING, POSTED, REJECTED, CANCELLED }
enum class Decision { APPROVE, REJECT, CANCEL }

data class Request(
    val id: Long, val kind: Kind, val amount: Long,
    val quote: Quote? = null, val note: String = "", val stage: Stage = Stage.PENDING
) {
    val open get() = stage == Stage.PENDING
}

data class Policies(val family: Rate? = null, val individual: Rate? = null) {
    val effective get() = individual ?: family
}

data class CatalogItem(val title: String, val reward: Long)
data class DemoEvent(val source: String, val points: Long, val minor: Long, val requestId: Long? = null)

data class DemoAccounts(
    val family: FamilySnapshot, val points: Long, val minor: Long,
    val history: List<DemoEvent>, val catalog: Map<DemoTask, CatalogItem>,
    val notes: Map<DemoTask, String>, val revision: Long, val child: Child,
    val version: Long, val policies: Policies, val requests: List<Request>
) {
    val pending get() = requests.filter { it.open }
    val availablePoints get() = points - pending.sumOf { it.quote?.points ?: 0L }
    fun quote(count: Long) = policies.effective?.quote(count, availablePoints, minor)
    fun accepts(actor: DemoProfile) = child.active && (actor == DemoProfile.PARENT || actor.childId == child.id)

    fun decide(actor: DemoProfile, request: Request, decision: Decision): Stage? {
        if (!accepts(actor) || !request.open) return null
        return when (decision) {
            Decision.CANCEL -> Stage.CANCELLED.takeIf { actor.childId == child.id }
            Decision.REJECT -> Stage.REJECTED.takeIf { actor == DemoProfile.PARENT }
            Decision.APPROVE -> Stage.POSTED.takeIf {
                actor == DemoProfile.PARENT && request.amount <= MAX_BALANCE - minor
            }
        }
    }
}
