package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.math.BigInteger

class PeriodMathTest {
    private fun month(value: String, balance: (Int) -> Long, rate: (Int) -> Int): PeriodMath.Capitalization {
        val month = YearMonth.parse(value)
        return PeriodMath.month(month, List(month.lengthOfMonth()) {
            PeriodMath.Day(month.atDay(it + 1), balance(it), rate(it))
        })
    }

    @Test fun savingsVectors() {
        assertEquals(411L, month("2025-04", {100000}, {500}).minor)
        assertEquals(396L, month("2024-02", {100000}, {500}).minor)
        assertEquals(616L, month("2025-04", {if(it < 15) 100000 else 200000}, {500}).minor)
        assertEquals(685L, month("2025-04", {100000}, {if(it < 10) 500 else 1000}).minor)
        assertEquals(PeriodMath.Status.ZERO, month("2025-01", {1}, {100}).status)
        val first = month("2025-01", {100000}, {1200})
        val second = month("2025-02", {100000 + first.minor}, {1200})
        assertEquals(1019L, first.minor)
        assertEquals(930L, second.minor)
        assertEquals(LocalDate.parse("2025-03-01"), second.effective)
        assertEquals(PeriodMath.Status.BLOCKED, month("2025-01", {100000000}, {10000}).status)
    }

    @Test fun loanVectorsAndCarry() {
        val anchor = LocalDate.parse("2025-01-31")
        val plan = PeriodMath.schedule(10000, 3, anchor)
        assertEquals(listOf(3333L,3333L,3334L), plan.map { it.principal })
        assertEquals(listOf("2025-02-28","2025-03-31","2025-04-30"), plan.map { it.due.toString() })
        assertEquals("2024-02-29", PeriodMath.schedule(2,2,LocalDate.parse("2024-01-31")).first().due.toString())
        val start = LocalDate.parse("2025-04-01")
        val end = LocalDate.parse("2025-05-01")
        assertEquals(493L, PeriodMath.settle(PeriodMath.loanAccrual(60000,1000,start,end)).minor)
        assertEquals(411L, PeriodMath.settle(PeriodMath.loanAccrual(50000,1000,start,end)).minor)
        assertEquals(PeriodMath.Payment(500,3500), PeriodMath.payment(4000,60000,500))
        assertFalse(PeriodMath.loanAllowed(100000,70000,20000,10100))
        assertTrue(PeriodMath.loanAllowed(100000,70000,20000,10000))
        val exact = PeriodMath.daily(PeriodMath.Day(start,365,5000))
        val first = PeriodMath.settle(exact)
        assertEquals(1L, first.minor)
        val zero = PeriodMath.settle(BigInteger.ZERO,first.carry)
        assertEquals(0L,zero.minor)
        assertEquals(first.carry,zero.carry)
        val last = PeriodMath.settle(exact,zero.carry,true)
        assertEquals(0L,last.minor)
        assertEquals(BigInteger.ZERO,last.carry)
    }

    @Test fun halfUpBoundariesAndExactConversion() {
        val day = LocalDate.of(2025, 1, 1)
        val unit = PeriodMath.daily(PeriodMath.Day(day, 365, 10000))
        val half = unit.shiftRight(1)
        assertEquals(0L, PeriodMath.settle(half - BigInteger.ONE).minor)
        assertEquals(PeriodMath.Settlement(1, -half), PeriodMath.settle(half))
        assertEquals(0L, PeriodMath.settle(BigInteger.ZERO, -half).minor)
        assertThrows(IllegalArgumentException::class.java) { PeriodMath.settle(BigInteger.ZERO, half) }
        assertThrows(IllegalArgumentException::class.java) { PeriodMath.settle(BigInteger.ZERO, -half - BigInteger.ONE) }
        val max = unit * BigInteger.valueOf(Long.MAX_VALUE)
        assertEquals(Long.MAX_VALUE, PeriodMath.settle(max).minor)
        assertThrows(ArithmeticException::class.java) { PeriodMath.settle(max + half) }
    }

    @Test fun savingsRoundOnlyAfterSummingAndLoanSplitsAtNewYear() {
        // Two quarter-grosz days must round to a single grosz at month end.
        assertEquals(1L, month("2025-01", { if (it < 2) 365 else 0 }, { 2500 }).minor)
        val dec = LocalDate.of(2024, 12, 31)
        val exact = PeriodMath.loanAccrual(365L * 366, 10000, dec, dec.plusDays(2))
        assertEquals(731L, PeriodMath.settle(exact).minor)
    }

    @Test fun rejectInvalidAndMissingDays() {
        val start = LocalDate.parse("2025-04-01")
        assertThrows(IllegalArgumentException::class.java) { PeriodMath.month(YearMonth.from(start), listOf(PeriodMath.Day(start,1,1))) }
        assertThrows(IllegalArgumentException::class.java) { PeriodMath.daily(PeriodMath.Day(start,1,10001)) }
        assertThrows(IllegalArgumentException::class.java) { PeriodMath.payment(101,90,10) }
        assertThrows(IllegalArgumentException::class.java) { PeriodMath.schedule(2,3,start) }
        assertThrows(IllegalArgumentException::class.java) { PeriodMath.loanAccrual(100,100,start,start.minusDays(1)) }
    }
}
