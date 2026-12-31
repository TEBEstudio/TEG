package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class PracticeLedgerTest {
    @Test fun retryAndReopenPreserveTaskAndExchangeEntries() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = "test-${UUID.randomUUID()}.db"
        val child = DemoProfile.CHILD
        val parent = DemoProfile.PARENT
        val task = DemoTask.PLANTS
        try {
            DemoStore(context, database).use { store ->
                val empty = store.read()
                val active = store.act(child, task, empty)
                assertEquals(active, store.act(child, task, empty))
                val submitted = store.act(child, task, active)
                val approved = store.act(parent, task, submitted)
                assertEquals(10L, approved.points)
                assertEquals(approved, store.act(parent, task, submitted))
                val requested = store.act(child, null, approved)
                assertEquals(10L, requested.points)
                assertEquals(requested, store.act(child, null, requested))
                val posted = store.act(parent, null, requested)
                assertEquals(0L, posted.points)
                assertEquals(100L, posted.minor)
                assertEquals(posted, store.act(parent, null, requested))
            }
            DemoStore(context, database).use { store ->
                val restored = store.read()
                assertEquals(listOf(10L, -10L), restored.history.map { it.points })
                assertEquals(listOf(0L, 100L), restored.history.map { it.minor })
                assertEquals(Exchange.POSTED, restored.exchange)
                assertEquals(TaskState.APPROVED, restored.family.state(task))
                assertEquals(0L, restored.points)
                assertEquals(100L, restored.minor)
            }
        } finally {
            context.deleteDatabase(database)
        }
    }
}
