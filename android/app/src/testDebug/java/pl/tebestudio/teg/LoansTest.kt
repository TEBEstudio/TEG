package pl.tebestudio.teg

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class LoansTest {
    private val start = LocalDate.of(2025, 1, 31)
    private val loan = Loan(1, 60000, LoanTerms(6, 1000, ArrearsPolicy.MANUAL), start)

    @Test fun carryAcrossSixSettlementsAndClose() {
        var current = loan
        val paid = (1..6).map {
            val debt = current.debt(start.plusDays(30L * it))
            val split = requireNotNull(debt.split(10000L + debt.interest))
            current = current.copy(payments = current.payments + split)
            split.interest
        }
        assertEquals(listOf(493L, 411L, 329L, 246L, 165L, 82L), paid)
        assertEquals(1726L, paid.sum())
        val closed = current.debt(start.plusYears(2))
        assertEquals(0L, closed.total)
        assertTrue(closed.rows.isEmpty())
        assertNull(closed.split(1))
    }

    @Test fun calendarAndTailAfterEarlyPayment() {
        val zero = loan.copy(amount = 10000, terms = LoanTerms(3, 0, ArrearsPolicy.REMIND))
        val first = zero.debt(start)
        assertEquals(listOf(3333L,3333L,3334L), first.rows.map { it.principal })
        assertEquals(listOf(28,31,30), first.rows.map { it.date.dayOfMonth })
        val paid = requireNotNull(first.split(4000))
        val after = zero.copy(payments = listOf(paid)).debt(start.plusDays(1))
        assertEquals(listOf(3333L,2667L), after.rows.map { it.principal })
        assertEquals(listOf(28,31), after.rows.map { it.date.dayOfMonth })
        assertEquals(0L, after.interest)
        assertNull(after.split(6001))
        assertFalse(zero.terms.valid(2))
        assertFalse(zero.terms.copy(months = 37).valid(10000))
        assertFalse(zero.terms.copy(bps = 10001).valid(10000))
    }

    @Test fun overdueInterestFirstThenOldestPrincipal() {
        val day = start.plusDays(60)
        val debt = loan.debt(day)
        assertEquals(986L, debt.interest)
        assertTrue(debt.overdue)
        assertEquals(20986L, debt.due)
        val fees = requireNotNull(debt.split(500))
        assertEquals(0L, fees.principal)
        val second = loan.copy(payments = listOf(fees)).debt(day)
        val payment = requireNotNull(second.split(12486))
        assertEquals(486L, payment.interest)
        assertEquals(12000L, payment.principal)
        val after = loan.copy(payments = listOf(fees, payment)).debt(day)
        assertEquals(8000L, after.due)
        assertEquals(LocalDate.of(2025,3,31), after.rows.first().date)
        assertEquals(0L, after.interest)
    }

    @Test fun accruedInterestIsNeverCapitalized() {
        val sameDay = loan.debt(start)
        assertEquals(0L, sameDay.interest)
        assertNull(sameDay.split(60001))
        val after = loan.debt(start.plusYears(2))
        assertEquals(12000L, after.interest)
        assertEquals(72000L, after.due)
        assertEquals(after.total, after.rows.sumOf { it.principal + it.interest })
    }
}
