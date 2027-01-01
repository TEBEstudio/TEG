package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.time.*
import java.util.concurrent.Executors

class InboxTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val owner = DemoProfile.PARENT
    private val child = DemoProfile.CHILD
    private var now = Instant.parse("2026-02-01T22:00:00Z")
    private val clock = object : Clock() {
        override fun instant() = now
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = fixed(now, zone)
    }
    private fun fixture(block: (DemoStore) -> Unit) {
        DemoStore(context,null,false,clock).use { db ->
            check(db.createFamily(owner,FamilySettings("Test","Owner","PLN","Europe/Warsaw")))
            for (name in listOf("Alpha","Beta")) check(db.saveChild(owner,db.children(),Child(0,name,null,null,true)))
            block(db)
        }
    }

    @Test fun visibilityReadStateAndRetention() = fixture { db ->
        val s = db.cash(owner,db.read(),Kind.DEPOSIT,6000,"Test")
        val item = db.inbox(child).items.single()
        assertTrue(db.inbox(DemoProfile.child(2)).items.isEmpty())
        assertThrows(IllegalArgumentException::class.java) { db.inbox(DemoProfile.SECOND) }
        db.markRead(child,setOf(item.key),true)
        assertTrue(db.inbox(child).items.single().read)
        assertFalse(db.inbox(owner).items.single().read)
        assertEquals(s,db.read())
        check(db.saveChild(owner,db.children(),s.child.copy(active=false)))
        assertThrows(IllegalArgumentException::class.java) { db.inbox(child) }
        assertTrue(db.inbox(owner).items.isEmpty())
        check(db.saveChild(owner,db.children(),s.child))
        now = now.plusSeconds(90 * 86400)
        assertTrue(db.inbox(child).items.isEmpty())
        assertEquals(6000L,db.inspectRestored(1).minor)
    }

    @Test fun quietHoursFiltersDenialRetryAndConcurrentDelivery() = fixture { db ->
        val prefs = Preferences(system=true,quietFrom=LocalTime.of(22,0),quietTo=LocalTime.of(7,0))
        db.updatePreferences(child,prefs)
        db.cash(owner,db.read(),Kind.DEPOSIT,6000,"Test")
        assertFalse(db.deliver(child) { error("quiet") })
        assertEquals(1,db.inbox(child).items.size)
        now = now.plusSeconds(8 * 3600)
        db.updatePreferences(child,prefs.copy(topics=setOf(Topic.TASK)))
        assertFalse(db.deliver(child) { error("filtered") })
        db.updatePreferences(child,prefs)
        assertFalse(db.deliver(child) { false })
        val pool = Executors.newFixedThreadPool(2)
        try {
            val attempts = List(2) { pool.submit<Boolean> { db.deliver(child) { true } } }
            assertEquals(1,attempts.count { it.get() })
        } finally { pool.shutdownNow() }
        assertFalse(db.inbox(child).items.single().read)
    }

    @Test fun reminderRechecksOpenRequest() = fixture { db ->
        db.updatePreferences(owner, Preferences(system=true,everyHours=2))
        val s = db.cash(child,db.read(),Kind.DEPOSIT,3000,"Test")
        assertTrue(db.deliver(owner) { !it })
        now = now.plusSeconds(7199)
        assertFalse(db.deliver(owner) { true })
        now = now.plusSeconds(1)
        assertTrue(db.deliver(owner) { it })
        db.decide(owner,s,s.pending.single().id,Decision.APPROVE)
        assertTrue(db.deliver(owner) { !it })
        now = now.plusSeconds(7200)
        assertFalse(db.deliver(owner) { error("closed") })
    }

    @Test fun priorArchiveWithoutSettingsRestores() = fixture { db ->
        db.cash(owner,db.read(),Kind.DEPOSIT,3000,"Test")
        val bytes = db.readableDatabase.snapshot(22)
        DemoStore(context,null,false,clock).use { restored ->
            restored.restoreData(owner,bytes,db.readableDatabase.archivePolicy().family)
            assertEquals(3000L,restored.read().minor)
            assertFalse(restored.inbox(child).prefs.system)
        }
    }
}
