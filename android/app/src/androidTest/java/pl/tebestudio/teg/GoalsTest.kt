package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test

class GoalsTest {
    private val child = DemoProfile.CHILD
    private val parent = DemoProfile.PARENT

    private fun seed(store: DemoStore): DemoAccounts {
        val funded = store.cash(parent, store.read(), Kind.DEPOSIT, 10000, "Test")
        val created = store.createGoal(child, funded, "Test", 8000, true)
        val id = created.goals.single().id
        assertEquals(created, store.allocate(parent, created, id, 100))
        val s = store.allocate(child, created, id, 8000)
        assertEquals(10000L, s.minor)
        assertEquals(2000L, s.available)
        assertEquals(s, store.cash(child, s, Kind.WITHDRAWAL, 3000, ""))
        assertEquals(s, store.allocate(child, s, id, 2001))
        assertEquals(s, store.archive(child, s, id))
        return s
    }

    @Test fun informationDoesNotAllocate() = withStore { store ->
        val s = store.createGoal(parent, seed(store), "Info", 5000, false)
        val goal = s.goals.last()
        assertEquals(10000L, goal.progress(s))
        assertEquals(2000L, s.available)
        assertEquals(s, store.allocate(child, s, goal.id, 100))
        assertTrue(store.archive(child, s, goal.id).goals.last().archived)
    }

    @Test fun purchaseLocksOnlyGoalAndPostsOnce() = withStore { store ->
        val seed = seed(store)
        val goal = seed.goals.single()
        val pending = store.fromGoal(child, seed, goal.id, Kind.WITHDRAWAL, 6000)
        val id = pending.pending.single().id
        assertEquals(2000L, goal.free(pending))
        assertEquals(2000L, pending.available)
        assertEquals(pending, store.fromGoal(child, pending, goal.id, Kind.RELEASE, 2001))
        assertEquals(pending, store.fromGoal(child, pending, goal.id, Kind.WITHDRAWAL, 2001))
        val approved = store.decide(parent, pending, id, Decision.APPROVE)
        assertEquals(8000L, approved.allocated)
        val posted = store.decide(parent, approved, id, Decision.HAND_OVER)
        assertEquals(4000L, posted.minor)
        assertEquals(2000L, posted.allocated)
        assertEquals(2000L, posted.available)
        assertEquals(posted, store.decide(parent, approved, id, Decision.HAND_OVER))
        assertEquals(id, posted.history.last().requestId)
        assertEquals(2, posted.history.size)
    }

    @Test fun releaseRechecksLocksAndCancellationKeepsAllocation() = withStore { store ->
        val seed = seed(store)
        val id = seed.goals.single().id
        val release = store.fromGoal(child, seed, id, Kind.RELEASE, 8000)
        val rid = release.pending.single().id
        val locked = store.fromGoal(child, release, id, Kind.WITHDRAWAL, 1)
        assertEquals(locked, store.decide(parent, locked, rid, Decision.APPROVE))
        val cancelled = store.decide(child, locked, locked.pending.last().id, Decision.CANCEL)
        assertEquals(8000L, cancelled.goals.single().free(cancelled))
        assertEquals(2000L, cancelled.available)
        assertEquals(cancelled, store.decide(child, cancelled, rid, Decision.APPROVE))
        val released = store.decide(parent, cancelled, rid, Decision.APPROVE)
        assertEquals(10000L, released.available)
        assertEquals(1, released.history.size)
        assertTrue(store.archive(child, released, id).goals.single().archived)
    }
}
