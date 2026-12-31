package pl.tebestudio.teg

import java.math.BigInteger
import java.time.LocalDate
import java.time.YearMonth

/** Exact ACT/ACT calculations; caller must supply complete, verified closing balances. */
object PeriodMath {
    private val denominator = BigInteger.valueOf(10_000L * 365 * 366)
    private val half = denominator.shiftRight(1) // The ACT/ACT denominator is even.
    private val balanceLimit = 100_000_000L
    private val operationLimit = 10_000_000L
    data class Day(val date: LocalDate, val balance: Long, val basisPoints: Int)
    enum class Status { ZERO, READY, BLOCKED }
    data class Capitalization(val minor: Long, val effective: LocalDate, val status: Status)
    data class Settlement(val minor: Long, val carry: BigInteger)
    data class Payment(val interest: Long, val principal: Long)
    data class Installment(val due: LocalDate, val principal: Long)

    fun daily(day: Day): BigInteger {
        require(day.balance in 0..balanceLimit && day.basisPoints in 0..10_000)
        val factor = if (day.date.isLeapYear) 365L else 366L
        return BigInteger.valueOf(day.balance).multiply(BigInteger.valueOf(day.basisPoints.toLong()))
            .multiply(BigInteger.valueOf(factor))
    }

    private fun roundedNonnegative(numerator: BigInteger): Long {
        require(numerator.signum() >= 0)
        val rounded = numerator.add(half).divide(denominator)
        if (rounded.bitLength() > 63) throw ArithmeticException("Long overflow")
        return rounded.toLong()
    }

    fun month(month: YearMonth, days: List<Day>): Capitalization {
        require(days.size == month.lengthOfMonth())
        var sum = BigInteger.ZERO
        days.forEachIndexed { index, day ->
            require(day.date == month.atDay(index + 1))
            sum = sum.add(daily(day))
        }
        val minor = roundedNonnegative(sum)
        val status = when {
            minor > operationLimit || minor > balanceLimit - days.last().balance -> Status.BLOCKED
            minor == 0L -> Status.ZERO
            else -> Status.READY
        }
        return Capitalization(minor, month.plusMonths(1).atDay(1), status)
    }

    /** Original calendar anchor, not the previously shortened installment date. */
    fun schedule(principal: Long, count: Int, anchor: LocalDate): List<Installment> {
        require(principal in 1..operationLimit && count in 1..36 && count.toLong() <= principal)
        val part = principal / count
        return List(count) { index ->
            val month = YearMonth.from(anchor).plusMonths(index + 1L)
            val date = month.atDay(minOf(anchor.dayOfMonth, month.lengthOfMonth()))
            Installment(date, if (index == count - 1) principal - part * (count - 1) else part)
        }
    }

    /** Exact numerator for constant outstanding principal, excluding the repayment day. */
    fun loanAccrual(principal: Long, basisPoints: Int, start: LocalDate, endExclusive: LocalDate): BigInteger {
        require(principal in 0..balanceLimit && basisPoints in 0..10_000 && endExclusive >= start)
        var day = start
        var total = BigInteger.ZERO
        while (day < endExclusive) {
            val end = minOf(endExclusive, LocalDate.of(day.year, 12, 31).plusDays(1))
            val count = java.time.temporal.ChronoUnit.DAYS.between(day, end)
            total = total.add(daily(Day(day, principal, basisPoints)).multiply(BigInteger.valueOf(count)))
            day = end
        }
        return total
    }

    fun settle(exact: BigInteger, carry: BigInteger = BigInteger.ZERO, final: Boolean = false): Settlement {
        require(exact.signum() >= 0 && carry >= half.negate() && carry < half)
        val sum = exact.add(carry)
        // A previous half-up settlement can leave a negative half-grosz remainder.
        // Never book negative interest when no further interest has accrued.
        val minor = roundedNonnegative(sum.max(BigInteger.ZERO))
        return Settlement(minor, if (final) BigInteger.ZERO else sum.subtract(denominator.multiply(BigInteger.valueOf(minor))))
    }

    fun payment(amount: Long, principal: Long, interest: Long): Payment {
        require(amount in 1..operationLimit && principal in 0..balanceLimit && interest in 0..balanceLimit)
        require(amount <= principal + interest)
        val paidInterest = minOf(amount, interest)
        return Payment(paidInterest, amount - paidInterest)
    }

    fun loanAllowed(limit: Long, outstanding: Long, reserved: Long, requested: Long): Boolean {
        require(limit in 0..balanceLimit && outstanding in 0..balanceLimit && reserved in 0..balanceLimit)
        require(requested in 1..operationLimit)
        return outstanding + reserved + requested <= limit
    }
}
