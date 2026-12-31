package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.Executors

class CorrectionTest {
    private val child = DemoProfile.CHILD
    private val owner = DemoProfile.PARENT

    @Test fun partialCorrectionRequiresReasonApprovalAndRemainingValue() = withStore { db ->
        var s = db.cash(owner, db.read(), Kind.DEPOSIT, 1000, "Test")
        val source = s.requests.single()
        assertEquals(s, db.correct(child, s, source.id, 100, "Test"))
        assertEquals(s, db.correct(owner, s, source.id, 100, " "))
        s = db.reviewer(owner, s, true)
        s = db.threshold(owner, s, Kind.CORRECTION, 300)
        s = db.correct(owner, s, source.id, 400, "Test")
        val id = s.pending.single().id
        assertEquals(1000L, s.available)
        assertEquals(s, db.correct(owner, s, source.id, 601, "Test"))
        assertEquals(s, db.decide(child, s, id, Decision.CANCEL))
        s = db.decide(owner, s, id, Decision.APPROVE)
        assertEquals(1000L, s.minor)
        assertEquals(s, db.decide(owner, s, id, Decision.APPROVE))
        s = db.decide(DemoProfile.SECOND, s, id, Decision.APPROVE)
        assertEquals(600L, s.minor)
        assertEquals(source, s.requests.first())
        assertEquals(600L, s.remaining(source))
        assertEquals(s, db.correct(owner, s, id, 100, "Test"))
        s = db.correct(owner, s, source.id, 600, "Test")
        s = db.decide(owner, s, s.pending.single().id, Decision.REJECT)
        assertEquals(600L, s.remaining(source))
    }

    @Test fun onlyOriginalWholePackagesAndConcurrentRetry() = withStore { db ->
        var s = db.act(child, DemoTask.PLANTS, db.read())
        s = db.act(owner, DemoTask.PLANTS, db.act(child, DemoTask.PLANTS, s))
        s = db.configure(owner, s, false, Rate(5, 250))
        s = db.exchange(child, s, 2)
        val original = s.pending.single().id
        s = db.decide(owner, s, original, Decision.APPROVE)
        s = db.configure(owner, s, false, Rate(1, 100))
        assertEquals(s, db.correct(owner, s, original, 100, "Test"))
        val pending = db.correct(owner, s, original, 250, "Test")
        val pool = Executors.newFixedThreadPool(2)
        try {
            val attempts = List(2) { pool.submit<DemoAccounts> {
                db.decide(owner, pending, pending.pending.single().id, Decision.APPROVE)
            } }
            attempts.forEach {
                val result = it.get()
                assertEquals(5L, result.availablePoints)
                assertEquals(250L, result.available)
            }
        } finally { pool.shutdownNow() }
        assertEquals(1, db.read().history.count { it.source == "CORRECTION/POSTED" })
    }

    @Test fun noDebitOfEarmarkedMoneyAndGoalPurchaseRestoresAllocation() = withStore { db ->
        var s = db.cash(owner, db.read(), Kind.DEPOSIT, 1000, "Test")
        val deposit = s.requests.single().id
        s = db.createGoal(child, s, "Test", 1000, true)
        val goal = s.goals.single().id
        s = db.allocate(child, s, goal, 1000)
        s = db.correct(owner, s, deposit, 1000, "Test")
        val held = s.pending.single().id
        assertEquals(s, db.decide(owner, s, held, Decision.APPROVE))
        s = db.fromGoal(child, s, goal, Kind.WITHDRAWAL, 700)
        val purchase = s.pending.last().id
        s = db.decide(owner, s, purchase, Decision.APPROVE)
        s = db.decide(owner, s, purchase, Decision.HAND_OVER)
        s = db.correct(owner, s, purchase, 500, "Test")
        s = db.decide(owner, s, s.pending.last().id, Decision.APPROVE)
        assertEquals(800L, s.minor)
        assertEquals(800L, s.allocated)
        assertEquals(0L, s.available)
    }

    @Test fun transferReversesBothEntriesOrNeither() = withStore { db ->
        assertTrue(db.saveChild(owner, db.children(), Child(0, "Test", null, null, true)))
        var s = db.cash(owner, db.read(), Kind.DEPOSIT, 1000, "Test")
        s = db.enableTransfers(owner, s, true)
        s = db.transfer(child, s, s.recipients.single(), 1000, "")
        val original = s.pending.single().id
        s = db.decide(owner, s, original, Decision.APPROVE)
        s = db.correct(owner, s, original, 1000, "Test")
        val id = s.pending.single().id
        val other = db.cash(DemoProfile.child(2), db.read(2), Kind.WITHDRAWAL, 1, "")
        assertEquals(s, db.decide(owner, s, id, Decision.APPROVE))
        db.decide(owner, other, other.pending.single().id, Decision.REJECT)
        val sql = db.writableDatabase
        sql.execSQL("""CREATE TEMP TRIGGER fail_reverse BEFORE INSERT ON events
            WHEN NEW.source LIKE 'CORRECTION/POSTED%' BEGIN SELECT RAISE(ABORT,'test'); END""")
        try {
            db.decide(owner, s, id, Decision.APPROVE)
            fail("Expected rollback")
        } catch (_: android.database.sqlite.SQLiteException) {
            assertEquals(s, db.read())
            assertEquals(1000L, db.read(2).minor)
        } finally { sql.execSQL("DROP TRIGGER fail_reverse") }
        s = db.decide(owner, s, id, Decision.APPROVE)
        assertEquals(1000L, s.minor)
        assertEquals(0L, db.read(2).minor)
        assertEquals(id, db.read(2).history.last().requestId)
        assertEquals(2L, s.history.last().peer)
        assertEquals(1L, db.read(2).history.last().peer)
    }
}
