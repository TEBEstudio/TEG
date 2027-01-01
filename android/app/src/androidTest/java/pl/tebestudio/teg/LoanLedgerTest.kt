package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.time.*
import java.util.UUID
import java.util.concurrent.Executors

class LoanLedgerTest {
    private val parent = DemoProfile.PARENT
    private val second = DemoProfile.SECOND
    private val child = DemoProfile.CHILD
    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "test-${UUID.randomUUID()}.db"
    private val origin = Instant.parse("2025-01-31T12:00:00Z")
    private var time = origin
    private val clock = object : Clock() {
        override fun instant() = time
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = Clock.fixed(time, zone)
    }
    private val terms = LoanTerms(6, 1000, ArrearsPolicy.MANUAL)
    private fun database() = fixtureStore(ctx, name, clock = clock)
    private fun ledger(test: (DemoStore) -> Unit) {
        try {
            database().use {
                assertTrue(it.createFamily(parent, FamilySettings("Test", "Owner", "PLN", "Europe/Warsaw")))
                test(it)
            }
        } finally { ctx.deleteDatabase(name) }
    }

    private fun issue(db: DemoStore, offer: LoanTerms = terms): DemoAccounts {
        val enabled = db.loanLimit(parent, db.read(), 60000)
        var s = db.borrow(child, enabled, 60000, "Test")
        val id = s.pending.single().id
        s = db.offer(parent, s, id, offer)
        s = db.acceptTerms(child, s, id)
        return db.decide(parent, s, id, Decision.APPROVE)
    }

    @Test fun correctClosedPaymentWithoutInterestDuringTheGap() = ledger { db ->
        var s = issue(db)
        val loan = s.loans.single().id
        s = db.repay(child, s, loan, 60000)
        val payment = s.pending.single().id
        s = db.decide(parent, s, payment, Decision.APPROVE)
        time = origin.plusSeconds(86400 * 10)
        s = db.correct(parent, s, payment, 20000, "Test")
        val id = s.pending.single().id
        s = db.decide(parent, s, id, Decision.APPROVE)
        assertEquals(20000L, s.minor)
        assertEquals(20000L, s.outstanding)
        assertEquals(0L, s.debt(loan)!!.interest)
        assertEquals(2, s.debt(loan)!!.rows.size)
        time = time.plusSeconds(86400)
        db.close()
        database().use {
            val next = it.read()
            assertEquals(5L, next.debt(loan)!!.interest)
            assertEquals(20000L, next.debt(loan)!!.rows.sumOf { row -> row.principal })
            assertEquals(next, it.decide(parent, s, id, Decision.APPROVE))
        }
    }

    @Test fun undoSplitPaymentThenReducePrincipalWithoutChangingSignedContract() = ledger { db ->
        var s = issue(db)
        val loan = s.loans.single().id
        time = origin.plusSeconds(86400 * 10)
        s = db.repay(child, s, loan, 10000)
        val payment = s.pending.single().id
        s = db.decide(parent, s, payment, Decision.APPROVE)
        assertEquals(164L, s.loans.single().payments.single().interest)
        for (part in listOf(9900L, 100L)) {
            s = db.correct(parent, s, payment, part, "Test")
            s = db.decide(parent, s, s.pending.single().id, Decision.APPROVE)
        }
        assertEquals(60000L, s.outstanding)
        assertEquals(164L, s.debt(loan)!!.interest)
        s = db.correct(parent, s, loan, 10000, "Test")
        s = db.decide(parent, s, s.pending.single().id, Decision.APPROVE)
        assertEquals(50000L, s.minor)
        assertEquals(50000L, s.outstanding)
        assertEquals(60000L, s.loans.single().amount)
        assertEquals(164L, s.debt(loan)!!.interest)
        assertEquals(5, s.debt(loan)!!.rows.size)
    }

    @Test fun loanReductionCannotInvalidatePendingPayment() = ledger { db ->
        var s = issue(db)
        val loan = s.loans.single().id
        s = db.repay(child, s, loan, 30000)
        s = db.cash(parent, s, Kind.DEPOSIT, 60000, "Test")
        s = db.correct(parent, s, loan, 40000, "Test")
        val id = s.pending.last().id
        assertEquals(s, db.decide(parent, s, id, Decision.APPROVE))
        s = db.decide(parent, s, s.pending.first().id, Decision.APPROVE)
        assertEquals(s, db.decide(parent, s, id, Decision.APPROVE))
    }

    @Test fun noDefaultCreditAndConcurrentReservations() = ledger { db ->
        val s = db.read()
        assertEquals(s, db.borrow(child, s, 100, "Test"))
        assertEquals(s, db.loanLimit(child, s, 100))
        val enabled = db.loanLimit(parent, s, 100)
        assertEquals(enabled, db.borrow(parent, enabled, 10, "Test"))
        assertEquals(enabled, db.borrow(child, enabled, 10, " "))
        val pool = Executors.newFixedThreadPool(2)
        try {
            val attempts = List(2) { pool.submit<Long> {
                database().use { it.borrow(child, enabled, 100, "Test").reservedLoans }
            } }
            attempts.forEach { assertEquals(100L, it.get()) }
        } finally { pool.shutdownNow() }
        val pending = db.read()
        assertEquals(0L, pending.creditLeft)
        assertEquals(pending, db.borrow(child, pending, 1, "Test"))
        val cancelled = db.decide(child, pending, pending.pending.single().id, Decision.CANCEL)
        assertEquals(100L, cancelled.creditLeft)
        assertTrue(cancelled.history.isEmpty())
    }

    @Test fun consentResetTwoReviewersAndNoAmendments() = ledger { db ->
        var s = db.loanLimit(parent, db.read(), 100000)
        s = db.threshold(parent, s, Kind.LOAN, 1)
        s = db.reviewer(parent, s, true)
        s = db.borrow(child, s, 60000, "Test")
        val id = s.pending.single().id
        assertEquals(s, db.offer(child, s, id, terms))
        assertEquals(s, db.offer(parent, s, id, terms.copy(months = 37)))
        s = db.offer(parent, s, id, terms)
        assertEquals(s, db.decide(parent, s, id, Decision.APPROVE))
        s = db.acceptTerms(child, s, id)
        s = db.decide(parent, s, id, Decision.APPROVE)
        assertEquals(0L, s.minor)
        assertEquals(s, db.decide(parent, s, id, Decision.APPROVE))
        s = db.offer(parent, s, id, terms.copy(bps = 0))
        assertEquals(0, s.pending.single().approvals)
        assertFalse(s.pending.single().accepted)
        s = db.acceptTerms(child, s, id)
        s = db.decide(second, s, id, Decision.APPROVE)
        s = db.reviewer(parent, s, false)
        assertEquals(0, s.pending.single().approvals)
        s = db.reviewer(parent, s, true)
        s = db.decide(parent, s, id, Decision.APPROVE)
        val posted = db.decide(second, s, id, Decision.APPROVE)
        assertEquals(60000L, posted.minor)
        assertEquals(40000L, posted.creditLeft)
        assertEquals(posted, db.decide(second, s, id, Decision.APPROVE))
        assertEquals(posted, db.decide(child, posted, id, Decision.CANCEL))
        assertEquals(posted, db.offer(parent, posted, id, terms))
    }

    @Test fun paymentUsesSettlementDayAndPreservesSplitAcrossRestart() = ledger { db ->
        var s = issue(db)
        val id = s.loans.single().id
        s = db.loanLimit(parent, s, 0)
        s = db.repay(child, s, id, 10493)
        assertEquals(49507L, s.available)
        assertEquals(s, db.repay(child, s, id, 49508))
        val payment = s.pending.single().id
        time = origin.plus(Duration.ofDays(30))
        val posted = db.decide(parent, s, payment, Decision.APPROVE)
        val paid = posted.loans.single().payments.single()
        assertEquals(493L, paid.interest)
        assertEquals(10000L, paid.principal)
        assertEquals(50000L, posted.outstanding)
        assertEquals(0L, posted.reserved)
        assertEquals(posted, db.decide(parent, s, payment, Decision.APPROVE))
        db.close()
        database().use { assertEquals(posted, it.read()) }
    }

    @Test fun autoUsesOnlyFreeMoneyAfterDueDateAndWorksAfterRestart() = ledger { db ->
        var s = issue(db, terms.copy(bps = 0, arrears = ArrearsPolicy.AUTO))
        s = db.createGoal(child, s, "Test", 50000, true)
        s = db.allocate(child, s, s.goals.single().id, 50000)
        s = db.cash(child, s, Kind.WITHDRAWAL, 7000, "")
        val withdrawal = s.pending.single().id
        time = origin.plus(Duration.ofDays(28))
        assertEquals(60000L, db.read().outstanding)
        time = origin.plus(Duration.ofDays(29))
        val partial = db.read()
        assertEquals(57000L, partial.outstanding)
        assertEquals(0L, partial.available)
        assertEquals(50000L, partial.allocated)
        assertEquals(7000L, partial.reserved)
        assertTrue(partial.loans.single().payments.single().automatic)
        database().use { assertEquals(partial, it.read()) }
        val released = db.decide(parent, partial, withdrawal, Decision.REJECT)
        assertEquals(50000L, released.outstanding)
        assertEquals(50000L, released.minor)
        assertEquals(0L, released.available)
        assertEquals(2, released.loans.single().payments.size)
        assertEquals(released, db.read())
    }

    @Test fun noAutomaticDebitForReminderOrManual() = ledger { db ->
        issue(db, terms.copy(arrears = ArrearsPolicy.REMIND))
        db.loanLimit(parent, db.read(), 120000)
        var s = db.borrow(child, db.read(), 60000, "Test")
        val id = s.pending.single().id
        s = db.offer(parent, s, id, terms)
        s = db.acceptTerms(child, s, id)
        db.decide(parent, s, id, Decision.APPROVE)
        time = origin.plus(Duration.ofDays(60))
        val late = db.read()
        assertEquals(120000L, late.minor)
        assertTrue(late.loans.all { late.debt(it.id)!!.overdue && it.payments.isEmpty() })
    }

    @Test fun autoNeedsPriorApprovalsAndStopsOnRevocation() = ledger { db ->
        var s = db.threshold(parent, db.read(), Kind.REPAYMENT, 1)
        s = db.reviewer(parent, s, true)
        assertTrue(s.policy.secondEnabled)
        val offered = issue(db, terms.copy(arrears = ArrearsPolicy.AUTO))
        assertTrue(offered.loans.isEmpty())
        val id = offered.pending.single().id
        s = db.decide(second, offered, id, Decision.APPROVE)
        assertEquals(60000L, s.minor)
        s = db.reviewer(parent, s, false)
        db.reviewer(parent, s, true)
        time = origin.plus(Duration.ofDays(60))
        assertEquals(60000L, db.read().minor)
        assertTrue(db.read().requests.first().autoSuspended)
    }

    @Test fun failedPostingRollsBackPaymentAndApprovalsThenTwoRetriesSettleOnce() = ledger { db ->
        val issued = issue(db)
        val pending = db.repay(child, issued, issued.loans.single().id, 10000)
        val id = pending.pending.single().id
        val sql = db.writableDatabase
        sql.execSQL("""CREATE TEMP TRIGGER fail_payment BEFORE INSERT ON events
            WHEN NEW.source LIKE 'REPAYMENT/POSTED%' BEGIN SELECT RAISE(ABORT,'test'); END""")
        try {
            db.decide(parent, pending, id, Decision.APPROVE)
            fail("Expected failed ledger posting")
        } catch (_: android.database.sqlite.SQLiteException) {
            assertEquals(pending, db.read())
        } finally { sql.execSQL("DROP TRIGGER fail_payment") }
        val pool = Executors.newFixedThreadPool(2)
        try {
            val attempts = List(2) { pool.submit<Long> {
                database().use { it.decide(parent, pending, id, Decision.APPROVE).minor }
            } }
            attempts.forEach { assertEquals(50000L, it.get()) }
        } finally { pool.shutdownNow() }
        val result = db.read()
        assertEquals(1, result.loans.single().payments.size)
        assertEquals(50000L, result.outstanding)
        assertEquals(2, result.history.size)
    }

    @Test fun debtAndCreditAreIsolatedBetweenProfiles() = ledger { db ->
        val issued = issue(db)
        assertTrue(db.saveChild(parent, db.children(), Child(0, "Test", null, null, true)))
        val other = db.read(2)
        assertEquals(0L, other.outstanding)
        assertEquals(0L, other.loanLimit)
        val id = issued.loans.single().id
        assertEquals(issued, db.repay(DemoProfile.child(2), issued, id, 100))
        val funded = db.cash(parent, other, Kind.DEPOSIT, 100, "Test")
        assertEquals(funded, db.repay(DemoProfile.child(2), funded, id, 100))
    }

    @Test fun repaymentCannotSpendEarmarkedMoneyOrExceedDebt() = ledger { db ->
        var s = issue(db, terms.copy(bps = 0))
        val id = s.loans.single().id
        s = db.cash(parent, s, Kind.DEPOSIT, 100, "Test")
        assertEquals(s, db.repay(child, s, id, 60001))
        s = db.createGoal(child, s, "Test", 10000, true)
        s = db.allocate(child, s, s.goals.single().id, 10000)
        assertEquals(s, db.repay(child, s, id, 50101))
        s = db.repay(child, s, id, 50100)
        s = db.decide(parent, s, s.pending.single().id, Decision.REJECT)
        assertEquals(50100L, s.available)
        s = db.cash(parent, s, Kind.DEPOSIT, 10000, "Test")
        s = db.repay(parent, s, id, 60000)
        s = db.decide(parent, s, s.pending.single().id, Decision.APPROVE)
        assertEquals(0L, s.outstanding)
        assertEquals(100L, s.available)
        assertEquals(10000L, s.allocated)
        assertEquals(60000L, s.creditLeft)
    }
}
