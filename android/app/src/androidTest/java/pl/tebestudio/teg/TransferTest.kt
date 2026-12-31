package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.Executors

class TransferTest {
    private val child = DemoProfile.CHILD
    private val owner = DemoProfile.PARENT
    private val reviewer = DemoProfile.SECOND

    private fun setup(db: DemoStore): DemoAccounts {
        assertTrue(db.saveChild(owner, db.children(), Child(0, "Test", null, null, true)))
        val funded = db.cash(owner, db.read(), Kind.DEPOSIT, 6000, "Test")
        assertFalse(funded.transfersEnabled)
        assertEquals(funded, db.enableTransfers(child, funded, true))
        return db.enableTransfers(owner, funded, true)
    }

    @Test fun onlyOwnAvailableMoneyAndLocalRecipient() = withStore { db ->
        var s = setup(db)
        val to = s.recipients.single()
        withStore { other ->
            val foreign = setup(other).recipients.single()
            assertEquals(to.id, foreign.id)
            assertEquals(s, db.transfer(child, s, foreign, 5000, ""))
        }
        assertEquals(s, db.transfer(child, s, to.copy(id = 1), 1, ""))
        assertEquals(s, db.transfer(owner, s, to, 1, ""))
        assertEquals(s, db.transfer(DemoProfile.child(2), s, to, 1, ""))
        assertEquals(s, db.cash(child, s, Kind.TRANSFER, 1, ""))
        s = db.createGoal(child, s, "Test", 6000, true)
        s = db.allocate(child, s, s.goals.single().id, 1000)
        assertEquals(s, db.transfer(child, s, to, 5001, ""))
        val pending = db.transfer(child, s, to, 5000, " Test ")
        assertEquals("Test", pending.pending.single().note)
        assertEquals(0L, pending.available)
        assertEquals(pending, db.transfer(child, pending, to, 1, ""))
        assertEquals(pending, db.decide(child, pending, pending.pending.single().id, Decision.APPROVE))
        assertEquals(5000L, db.decide(owner, pending, pending.pending.single().id, Decision.REJECT).available)
        assertEquals(0L, db.read(2).minor)
    }

    @Test fun disablingBlocksOnlyNewRequestsAndDualReviewRemainsRequired() = withStore { db ->
        var s = db.reviewer(owner, setup(db), true)
        s = db.threshold(owner, s, Kind.TRANSFER, 4999)
        val to = s.recipients.single()
        s = db.transfer(child, s, to, 5000, "")
        val id = s.pending.single().id
        s = db.enableTransfers(owner, s, false)
        assertEquals(s, db.transfer(child, s, to, 1, ""))
        s = db.decide(owner, s, id, Decision.APPROVE)
        assertEquals(s, db.decide(owner, s, id, Decision.APPROVE))
        assertEquals(5000L, s.reserved)
        assertEquals(0L, db.read(2).minor)
        val posted = db.decide(reviewer, s, id, Decision.APPROVE)
        val other = db.read(2)
        assertEquals(1000L, posted.available)
        assertEquals(5000L, other.minor)
        assertEquals(6000L, posted.minor + other.minor)
        assertEquals(0L, posted.points + other.points)
        assertEquals(id, other.history.single().requestId)
        assertEquals(id, posted.history.last().requestId)
        assertEquals(1L, other.history.single().peer)
        assertEquals(2L, posted.history.last().peer)
        assertEquals(posted, db.decide(reviewer, s, id, Decision.APPROVE))
    }

    @Test fun deactivationCancelsEveryIncomingHoldEvenAfterFirstApproval() = withStore { db ->
        var s = db.threshold(owner, setup(db), Kind.TRANSFER, 0)
        repeat(2) { s = db.transfer(child, s, s.recipients.single(), 3000, "") }
        val id = s.pending.first().id
        s = db.decide(owner, s, id, Decision.APPROVE)
        val target = db.read(2).child
        assertTrue(db.saveChild(owner, db.children(), target.copy(active = false)))
        val released = db.read()
        assertTrue(released.recipients.isEmpty())
        assertEquals(2, released.requests.count { it.stage == Stage.CANCELLED })
        assertEquals(6000L, released.available)
        assertTrue(db.saveChild(owner, db.children(), target))
        assertTrue(db.decide(owner, s, id, Decision.APPROVE).pending.isEmpty())
        assertEquals(0L, db.read(2).minor)
    }

    @Test fun failureOnDebitRollsBackCreditAndRetryPostsOnce() = withStore { db ->
        val s = setup(db)
        val pending = db.transfer(child, s, s.recipients.single(), 5000, "")
        val id = pending.pending.single().id
        val sql = db.writableDatabase
        sql.execSQL("""CREATE TEMP TRIGGER fail_debit BEFORE INSERT ON events
            WHEN NEW.source LIKE 'TRANSFER/POSTED%' BEGIN SELECT RAISE(ABORT,'test'); END""")
        try {
            db.decide(owner, pending, id, Decision.APPROVE)
            fail("Expected rollback")
        } catch (_: android.database.sqlite.SQLiteException) {
            assertEquals(pending, db.read())
            assertTrue(db.read(2).history.isEmpty())
        } finally { sql.execSQL("DROP TRIGGER fail_debit") }
        val pool = Executors.newFixedThreadPool(2)
        try {
            val attempts = List(2) { pool.submit<Long> { db.decide(owner, pending, id, Decision.APPROVE).minor } }
            attempts.forEach { assertEquals(1000L, it.get()) }
        } finally { pool.shutdownNow() }
        assertEquals(5000L, db.read(2).history.single().minor)
    }

    @Test fun noPartialPostingAtRecipientBalanceLimit() = withStore { db ->
        val s = setup(db)
        val pending = db.transfer(child, s, s.recipients.single(), 1, "")
        var receiver = db.read(2)
        repeat((MAX_BALANCE / MAX_OPERATION).toInt()) {
            receiver = db.cash(owner, receiver, Kind.DEPOSIT, MAX_OPERATION, "Test")
        }
        val id = pending.pending.single().id
        assertEquals(pending, db.decide(owner, pending, id, Decision.APPROVE))
        assertEquals(receiver, db.read(2))
        assertEquals(6000L, db.decide(child, pending, id, Decision.CANCEL).available)
    }
}
