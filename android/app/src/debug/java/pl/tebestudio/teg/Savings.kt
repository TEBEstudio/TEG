package pl.tebestudio.teg

import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

fun parsePercent(value: String): Int? {
    val cleaned = value.trim().replace(',', '.')
    if (!cleaned.matches(Regex("[0-9]{1,3}(\\.[0-9]{1,2})?"))) return null
    return BigDecimal(cleaned).movePointRight(2).intValueExact().takeIf { it in 0..10_000 }
}

data class RateChange(val from: LocalDate, val individual: Boolean, val bps: Int?)
data class ClosedMonth(val month: YearMonth, val credited: Long, val closing: Long, val recorded: Long)
enum class InterestBlock { CLOCK, LIMIT }

data class Savings(
    val today: LocalDate,
    val changes: List<RateChange>,
    val periods: List<ClosedMonth>,
    val blocked: InterestBlock? = null
) {
    fun rate(day: LocalDate, individual: Boolean) =
        changes.lastOrNull { it.individual == individual && it.from <= day }?.bps

    fun effective(day: LocalDate) = rate(day, true) ?: rate(day, false) ?: 0

    fun calculate(month: YearMonth, opening: Long, movements: Map<LocalDate, Long>): PeriodMath.Capitalization {
        var balance = opening
        return PeriodMath.month(month, List(month.lengthOfMonth()) {
            val date = month.atDay(it + 1)
            balance = Math.addExact(balance, movements[date] ?: 0L)
            PeriodMath.Day(date, balance, effective(date))
        })
    }
}
