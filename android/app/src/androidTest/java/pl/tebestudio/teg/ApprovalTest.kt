package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test

class ApprovalTest {
    private val first = DemoProfile.PARENT
    private val second = DemoProfile.SECOND
    private val child = DemoProfile.CHILD

    @Test fun strictThresholdAndDifferentReviewers() = withStore { store ->
        var s = store.read()
        assertEquals(s, store.threshold(child, s, Kind.DEPOSIT, 100))
        s = store.threshold(first, s, Kind.DEPOSIT, 100)
        s = store.cash(first, s, Kind.DEPOSIT, 100, "Test")
        assertEquals(100L, s.minor)
        s = store.cash(first, s, Kind.DEPOSIT, 101, "Test")
        assertEquals(100L, s.minor)
        val id = s.pending.single().id
        assertEquals(s, store.decide(first, s, id, Decision.APPROVE))
        assertEquals(s, store.decide(second, s, id, Decision.APPROVE))
        s = store.threshold(first, s, Kind.DEPOSIT, null)
        assertTrue(s.pending.single().needsBoth)
        s = store.reviewer(first, s, true)
        assertEquals(s, store.cash(second, s, Kind.DEPOSIT, 10, "Test"))
        assertEquals(s, store.threshold(second, s, Kind.DEPOSIT, 1))
        assertEquals(201L, store.decide(second, s, id, Decision.APPROVE).minor)
    }

    @Test fun changesBeforeHandoverRequireRecheck() = withStore { store ->
        var s = store.cash(first, store.read(), Kind.DEPOSIT, 100, "Test")
        s = store.cash(child, s, Kind.WITHDRAWAL, 75, "")
        val id = s.pending.single().id
        s = store.decide(first, s, id, Decision.APPROVE)
        assertEquals(Stage.AWAITING_HANDOVER, s.pending.single().stage)
        s = store.threshold(first, s, Kind.WITHDRAWAL, 0)
        assertEquals(Stage.PENDING, s.pending.single().stage)
        assertEquals(s, store.decide(first, s, id, Decision.HAND_OVER))
        s = store.reviewer(first, s, true)
        s = store.decide(second, s, id, Decision.APPROVE)
        assertEquals(Stage.AWAITING_HANDOVER, s.pending.single().stage)
        val before = s
        s = store.reviewer(first, s, false)
        assertEquals(s, store.decide(first, before, id, Decision.HAND_OVER))
        assertEquals(s, store.decide(first, s, id, Decision.HAND_OVER))
        assertEquals(25L, s.available)
        assertEquals(100L, s.minor)
        s = store.reviewer(first, s, true)
        s = store.decide(second, s, id, Decision.APPROVE)
        assertEquals(25L, store.decide(first, s, id, Decision.HAND_OVER).minor)
    }
}
