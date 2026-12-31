package pl.tebestudio.teg

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.*
import org.junit.Test

class SavingsTest {
    private val first = LocalDate.of(2025, 1, 1)
    private fun account(vararg rates: RateChange) = Savings(first, rates.toList(), emptyList())

    @Test fun overrideOffAndInheritance() {
        val s = account(RateChange(first, false, 500), RateChange(first.plusDays(2), true, 0),
            RateChange(first.plusDays(3), false, 1000), RateChange(first.plusDays(4), true, null))
        assertEquals(listOf(0, 500, 500, 0, 0, 1000), (-1L..4L).map { s.effective(first.plusDays(it)) })
        assertEquals(0, s.rate(first.plusDays(3), true))
    }

    @Test fun exactInput() {
        assertEquals(0, parsePercent("0"))
        assertEquals(125, parsePercent("1,25"))
        assertEquals(10000, parsePercent("100.00"))
        for (invalid in listOf("", "-0.01", "1.001", "100.01", "1e2")) assertNull(parsePercent(invalid))
    }

    @Test fun closingBalancesAndRatesUseCalendarDays() {
        val april = YearMonth.of(2025, 4)
        val start = april.atDay(1)
        val s = account(RateChange(start, false, 500), RateChange(april.atDay(11), false, 1000))
        assertEquals(685L, s.calculate(april, 100000, emptyMap()).minor)
        val fixed = account(RateChange(first, false, 500))
        assertEquals(616L, fixed.calculate(april, 0, mapOf(start to 100000L, april.atDay(16) to 100000L)).minor)
    }
}
