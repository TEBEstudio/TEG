package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class PracticeLedgerTest {
    @Test fun catalogAndRepeatedReview() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val db = "test-${UUID.randomUUID()}.db"
        val child = DemoProfile.CHILD
        val parent = DemoProfile.PARENT
        val task = DemoTask.PLANTS
        try {
            fixtureStore(ctx, db).use { store ->
                val item = CatalogItem("Test", 37)
                assertTrue(store.edit(child, task, item).catalog.isEmpty())
                var s = store.edit(parent, task, item)
                repeat(2) {
                    s = store.act(child, task, s)
                    s = store.act(child, task, s)
                    s = store.act(parent, task, s, Review.RETURN, "Again")
                    assertEquals(TaskState.RETURNED, s.family.state(task))
                    assertEquals("Again", s.notes[task])
                }
                s = store.act(child, task, s)
                s = store.act(child, task, s)
                val approved = store.act(parent, task, s)
                assertEquals(37L, approved.points)
                s = store.act(child, DemoTask.TABLE, approved)
                s = store.act(child, DemoTask.TABLE, s)
                s = store.act(parent, DemoTask.TABLE, s, Review.REJECT, "Incomplete")
                assertEquals(TaskState.REJECTED, s.family.state(DemoTask.TABLE))
                assertEquals(37L, s.points)
            }
        } finally { ctx.deleteDatabase(db) }
    }

    @Test fun retryAndReopenPreserveTaskAndExchangeEntries() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = "test-${UUID.randomUUID()}.db"
        val child = DemoProfile.CHILD
        val parent = DemoProfile.PARENT
        val task = DemoTask.PLANTS
        try {
            fixtureStore(context, database).use { store ->
                val empty = store.read()
                val active = store.act(child, task, empty)
                assertEquals(active, store.act(child, task, empty))
                val submitted = store.act(child, task, active)
                val approved = store.act(parent, task, submitted)
                assertEquals(10L, approved.points)
                assertEquals(approved, store.act(parent, task, submitted))
                val configured = store.configure(parent, approved, false, Rate(10, 100))
                val requested = store.exchange(child, configured, 1)
                assertEquals(10L, requested.points)
                assertEquals(requested, store.exchange(child, requested, 1))
                val posted = store.decide(parent, requested, requested.pending.single().id, Decision.APPROVE)
                assertEquals(0L, posted.points)
                assertEquals(100L, posted.minor)
                assertEquals(posted, store.decide(parent, requested, requested.pending.single().id, Decision.APPROVE))
            }
            fixtureStore(context, database).use { store ->
                val restored = store.read()
                assertEquals(listOf(10L, -10L), restored.history.map { it.points })
                assertEquals(listOf(0L, 100L), restored.history.map { it.minor })
                assertEquals(Stage.POSTED, restored.requests.single().stage)
                assertEquals(TaskState.APPROVED, restored.family.state(task))
                assertEquals(0L, restored.points)
                assertEquals(100L, restored.minor)
            }
        } finally {
            context.deleteDatabase(database)
        }
    }
}
