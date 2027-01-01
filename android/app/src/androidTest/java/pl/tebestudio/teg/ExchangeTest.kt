package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID
import java.util.concurrent.Executors

class ExchangeTest {
    private val child = DemoProfile.CHILD
    private val parent = DemoProfile.PARENT

    private fun earn(store: DemoStore): DemoAccounts {
        val task = DemoTask.PLANTS
        val started = store.act(child, task, store.read())
        return store.act(parent, task, store.act(child, task, started))
    }

    @Test fun reservationSnapshotAndIndependentOverride() = withStore { store ->
        val earned = earn(store)
        assertEquals(earned, store.exchange(child, earned, 1))
        assertEquals(earned, store.configure(child, earned, false, Rate(1, 200)))
        val family = store.configure(parent, earned, false, Rate(1, 50))
        val individual = store.configure(parent, family, true, Rate(3, 500))
        assertTrue(store.saveChild(parent, store.children(), Child(0, "Test", null, null, true)))
        assertEquals(Rate(1, 50), store.read(2).policies.effective)
        assertEquals(individual, store.exchange(child, family, 1))
        val first = store.exchange(child, individual, 2)
        assertEquals(4L, first.availablePoints)
        assertEquals(first, store.exchange(child, first, 2))
        val second = store.exchange(child, first, 1)
        val changed = store.configure(parent, second, true, null)
        assertEquals(Rate(1, 50), changed.policies.effective)
        val id = first.pending.single().id
        assertEquals(changed, store.decide(child, changed, id, Decision.APPROVE))
        val posted = store.decide(parent, changed, id, Decision.APPROVE)
        assertEquals(1000L, posted.minor)
        assertEquals(4L, posted.points)
        assertEquals(1L, posted.availablePoints)
        assertEquals(posted, store.decide(parent, posted, id, Decision.APPROVE))
        val rejected = store.decide(parent, posted, posted.pending.single().id, Decision.REJECT)
        assertEquals(4L, rejected.availablePoints)
        val next = store.exchange(child, rejected, 4)
        assertEquals(4L, store.decide(child, next, next.pending.single().id, Decision.CANCEL).availablePoints)
    }

    @Test fun competingSubmissionsReserveOnlyOnce() = withStore { store ->
        val state = store.configure(parent, earn(store), false, Rate(6, 1))
        val pool = Executors.newFixedThreadPool(2)
        try {
            val attempts = List(2) { pool.submit<DemoAccounts> { store.exchange(child, state, 1) } }
            attempts.forEach { assertEquals(4L, it.get().availablePoints) }
            assertEquals(1, store.read().pending.size)
        } finally { pool.shutdownNow() }
    }

    @Test fun v2MigrationKeepsPendingQuoteWithoutEnablingNewRequests() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "test-${UUID.randomUUID()}.db"
        try {
            context.openOrCreateDatabase(name, 0, null).use { db ->
                db.execSQL("CREATE TABLE catalog (task TEXT PRIMARY KEY,title TEXT NOT NULL,reward INTEGER NOT NULL)")
                db.execSQL("INSERT INTO catalog VALUES('TABLE','Test',17)")
                db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY, source TEXT UNIQUE NOT NULL, points INTEGER NOT NULL, minor INTEGER NOT NULL, note TEXT NOT NULL DEFAULT '')")
                db.execSQL("INSERT INTO events VALUES(1,'PLANTS/APPROVED#0',10,0,''),(2,'exchange/request#1',0,0,'')")
                db.version = 2
            }
            fixtureStore(context, name).use { store ->
                val state = store.read()
                assertEquals(17L, state.catalog[DemoTask.TABLE]?.reward)
                assertEquals(0L, state.availablePoints)
                assertNull(state.policies.effective)
                assertEquals(100L, store.decide(parent, state, state.pending.single().id, Decision.APPROVE).minor)
            }
        } finally { context.deleteDatabase(name) }
    }
}
