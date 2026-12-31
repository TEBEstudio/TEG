package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test

class CashTest {
    private val child = DemoProfile.CHILD
    private val parent = DemoProfile.PARENT

    @Test fun receivedCashAndRetry() = withStore { store ->
        val s = store.read()
        assertEquals(s, store.cash(child, s, Kind.DEPOSIT, 100, " "))
        assertEquals(s, store.cash(parent, s, Kind.WITHDRAWAL, 1, ""))
        assertEquals(s, store.cash(parent, s, Kind.DEPOSIT, MAX_OPERATION + 1, "x"))
        val requested = store.cash(child, s, Kind.DEPOSIT, 100, "Test")
        assertEquals(0L, requested.minor)
        assertTrue(requested.history.isEmpty())
        val id = requested.pending.single().id
        assertEquals(requested, store.decide(child, requested, id, Decision.APPROVE))
        val received = store.decide(parent, requested, id, Decision.APPROVE)
        assertEquals(100L, received.minor)
        assertEquals(received, store.decide(parent, requested, id, Decision.APPROVE))
        val direct = store.cash(parent, received, Kind.DEPOSIT, 200, "Test")
        assertEquals(300L, direct.minor)
        assertEquals(direct, store.cash(parent, received, Kind.DEPOSIT, 200, "Test"))
    }

    @Test fun withdrawalRequiresSeparateHandover() = withStore { store ->
        val s = store.cash(parent, store.read(), Kind.DEPOSIT, 1000, "Test")
        val pending = store.cash(child, s, Kind.WITHDRAWAL, 700, "")
        val id = pending.pending.single().id
        assertEquals(pending, store.decide(parent, pending, id, Decision.HAND_OVER))
        assertEquals(pending, store.cash(child, pending, Kind.WITHDRAWAL, 301, ""))
        val approved = store.decide(parent, pending, id, Decision.APPROVE)
        assertEquals(1000L, approved.minor)
        assertEquals(300L, approved.available)
        assertEquals(approved, store.decide(child, approved, id, Decision.HAND_OVER))
        val posted = store.decide(parent, approved, id, Decision.HAND_OVER)
        assertEquals(300L, posted.minor)
        assertEquals(0L, posted.reserved)
        assertEquals(posted, store.decide(parent, approved, id, Decision.HAND_OVER))
        assertEquals(listOf(1000L, -700L), posted.history.map { it.minor })
    }

    @Test fun rejectedAndCancelledRequestsReleaseWithoutPosting() = withStore { store ->
        var s = store.cash(parent, store.read(), Kind.DEPOSIT, 50, "Test")
        for ((actor, decision) in listOf(parent to Decision.REJECT, child to Decision.CANCEL)) {
            s = store.cash(child, s, Kind.WITHDRAWAL, 50, "")
            assertEquals(0L, s.available)
            s = store.decide(actor, s, s.pending.single().id, decision)
            assertEquals(50L, s.available)
            assertEquals(1, s.history.size)
        }
    }

    @Test fun balanceRecheckedAtConfirmation() = withStore { store ->
        var s = store.cash(child, store.read(), Kind.DEPOSIT, 1, "Test")
        repeat(10) { s = store.cash(parent, s, Kind.DEPOSIT, MAX_OPERATION, "Test") }
        assertEquals(MAX_BALANCE, s.minor)
        assertEquals(s, store.decide(parent, s, s.pending.single().id, Decision.APPROVE))
    }
}
