package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class FamilySetupTest {
    @Test fun emptyFamilyRequiresValidOwnerAndPersistsApartFromDemo() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "test-${UUID.randomUUID()}.db"
        val owner = DemoProfile.PARENT
        val family = FamilySettings("Test", "Owner", "EUR", "Europe/Warsaw")
        try {
            DemoStore(ctx, name, demo = false).use { store ->
                assertNull(store.family())
                assertTrue(store.children().isEmpty())
                assertFalse(store.createFamily(DemoProfile.CHILD, family))
                assertFalse(store.createFamily(owner, family.copy(zone = "+01:00")))
                assertFalse(store.createFamily(owner, family.copy(currency = "JPY")))
                assertFalse(store.createFamily(owner, family.copy(owner = " ")))
                assertTrue(store.createFamily(owner, family))
                assertTrue(store.saveChild(owner, emptyList(), Child(0, "Test", null, null, true)))
                store.cash(owner, store.read(), Kind.DEPOSIT, 100, "Test")
            }
            DemoStore(ctx, name, demo = false).use { store ->
                assertFalse(store.createFamily(owner, family.copy(currency = "GBP")))
                assertEquals(family, store.family())
                assertEquals(100L, store.read().minor)
                withStore { assertEquals(0L, it.read().minor) }
            }
        } finally { ctx.deleteDatabase(name) }
    }
}
