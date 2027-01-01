package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

fun withStore(block: (DemoStore) -> Unit) {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    val db = "test-${UUID.randomUUID()}.db"
    try { fixtureStore(context, db).use(block) } finally { context.deleteDatabase(db) }
}

class ProfileTest {
    private val parent = DemoProfile.PARENT
    private val child = DemoProfile.CHILD
    private val other = Child(0, " e\u0301 ", 2015, avatars.first(), true)

    @Test fun isolatedAccountsAndRevokedViews() = withStore { store ->
        val original = store.children()
        assertFalse(store.saveChild(child, original, other))
        assertTrue(store.saveChild(parent, original, other))
        assertFalse(store.saveChild(parent, original, other))
        val second = store.read(2)
        assertEquals("é", second.child.name)
        assertEquals(second, store.act(child, DemoTask.TABLE, second))
        val actor = DemoProfile.child(2)
        val active = store.act(actor, DemoTask.TABLE, second)
        val submitted = store.act(actor, DemoTask.TABLE, active)
        assertTrue(store.saveChild(parent, store.children(), second.child.copy(active = false)))
        val frozen = store.read(2)
        assertEquals(frozen, store.act(parent, DemoTask.TABLE, frozen))
        assertTrue(store.saveChild(parent, store.children(), second.child))
        val refreshed = store.read(2)
        assertEquals(refreshed, store.act(parent, DemoTask.TABLE, submitted))
        assertEquals(5L, store.act(parent, DemoTask.TABLE, refreshed).points)
        assertEquals(0L, store.read().points)
        assertTrue(store.read().history.isEmpty())
    }

    @Test fun profileLimits() = withStore { store ->
        assertFalse(store.saveChild(parent, store.children(), other.copy(name = " ")))
        assertFalse(store.saveChild(parent, store.children(), other.copy(name = "x".repeat(101))))
        repeat(9) { assertTrue(store.saveChild(parent, store.children(), other)) }
        assertFalse(store.saveChild(parent, store.children(), other))
    }
}
