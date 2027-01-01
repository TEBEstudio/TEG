package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class DailyBalancesTest {
    private val first = LocalDate.of(2026,1,1)
    private fun entry(day: Long, cash: Long, source: String) =
        Posting(1,1,first.plusDays(day),source,0,cash,0,null,null)

    @Test fun orderByEffectiveDayAndCombineSameDay() {
        val rows = listOf(entry(5,-500,"WITHDRAWAL/POSTED"),entry(0,2000,"DEPOSIT/POSTED"),
            entry(0,-400,"CORRECTION/POSTED"),entry(2,0,"growth/bonus"))
        assertEquals(listOf(DailyBalance(first,1700),DailyBalance(first.plusDays(5),1200)),dailyBalances(100,rows))
    }
    @Test fun internalTransferLeavesFamilyBalanceFlat() {
        val entries = listOf(entry(0,300,"TRANSFER/RECEIVED"),entry(0,-300,"TRANSFER/POSTED"))
        assertEquals(500L,dailyBalances(500,entries).single().amount)
        assertTrue(dailyBalances(500,emptyList()).isEmpty())
    }
    @Test fun noMissingDaysInLongReport() {
        val entries = (1L..5000L).map { entry(it,1,"DEPOSIT/POSTED") }
        val result = dailyBalances(0,entries.reversed())
        assertEquals(5000,result.size)
        assertEquals(5000L,result.last().amount)
    }
}
