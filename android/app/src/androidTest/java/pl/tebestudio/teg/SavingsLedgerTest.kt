package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.time.*
import java.util.UUID
import java.util.concurrent.Executors

class SavingsLedgerTest {
    private val parent = DemoProfile.PARENT
    private val child = DemoProfile.CHILD
    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val family = FamilySettings("Test", "Owner", "PLN", "Europe/Warsaw")
    private val name = "test-${UUID.randomUUID()}.db"
    private var time = Instant.parse("2024-12-31T12:00:00Z")
    private val clock = object : Clock() {
        override fun instant() = time
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = fixed(time, zone)
    }

    private fun database() = fixtureStore(ctx, name, clock = clock)
    private fun runLedger(test: (DemoStore) -> Unit) {
        try {
            database().use {
                assertTrue(it.createFamily(parent, family))
                test(it)
            }
        } finally { ctx.deleteDatabase(name) }
    }

    @Test fun transferClosesBothMonthsBeforeMovingMoneyAndSurvivesRestart() = runLedger { store ->
        assertTrue(store.saveChild(parent, store.children(), Child(0, "Test", null, null, true)))
        var s = store.setInterest(parent, store.read(), false, 1200)
        s = store.cash(parent, s, Kind.DEPOSIT, 100000, "Test")
        store.cash(parent, store.read(2), Kind.DEPOSIT, 100000, "Test")
        s = store.enableTransfers(parent, s, true)
        val held = store.transfer(child, s, s.recipients.single(), 5000, "")
        val id = held.pending.single().id
        time = Instant.parse("2025-01-31T23:00:00Z")
        val sent = store.decide(parent, held, id, Decision.APPROVE)
        val received = store.read(2)
        for (account in listOf(sent, received)) {
            assertEquals(listOf(0L, 1019L), account.savings!!.periods.map { it.credited })
            assertEquals("2025-02-01", account.history.last().effective.toString())
            assertEquals(id, account.history.last().requestId)
        }
        assertEquals(96019L, sent.minor)
        assertEquals(106019L, received.minor)
        store.close()
        database().use {
            assertEquals(sent, it.decide(parent, held, id, Decision.APPROVE))
            assertEquals(received, it.read(2))
        }
    }

    @Test fun dailyLimitCountsMixedRequestsOnceAndLatchesAcrossMidnight() = runLedger { db ->
        assertTrue(db.saveChild(parent, db.children(), Child(0, "Test", null, null, true)))
        var s = db.reviewer(parent, db.read(), true)
        val limit = DailyLimit(20000, setOf(Kind.DEPOSIT, Kind.WITHDRAWAL))
        assertEquals(s, db.dailyLimit(child, s, limit))
        s = db.dailyLimit(parent, s, limit)
        s = db.cash(parent, s, Kind.DEPOSIT, 14000, "Test")
        s = db.cash(child, s, Kind.WITHDRAWAL, 6000, "")
        val first = s.pending.single().id
        s = db.decide(parent, s, first, Decision.APPROVE)
        assertEquals(Stage.AWAITING_HANDOVER, s.pending.single().stage)
        s = db.cash(child, s, Kind.WITHDRAWAL, 2000, "")
        assertTrue(s.pending.all { it.needsBoth && it.stage == Stage.PENDING })
        assertEquals(22000L, db.cash(parent, db.read(2), Kind.DEPOSIT, 22000, "Test").minor)
        s = db.decide(parent, s, s.pending.last().id, Decision.REJECT)
        time = Instant.parse("2024-12-31T23:00:00Z")
        s = db.cash(parent, s, Kind.DEPOSIT, 20000, "Test")
        assertEquals(34000L, s.minor)
        s = db.dailyLimit(parent, s, null)
        assertTrue(s.pending.single().needsBoth)
        assertEquals(s, db.decide(parent, s, first, Decision.HAND_OVER))
        s = db.decide(DemoProfile.SECOND, s, first, Decision.APPROVE)
        assertEquals(28000L, db.decide(parent, s, first, Decision.HAND_OVER).minor)
    }

    @Test fun dailyThresholdRechecksHandoverAndDirectDeposit() = runLedger { db ->
        var s = db.cash(parent, db.read(), Kind.DEPOSIT, 14000, "Test")
        s = db.cash(child, s, Kind.WITHDRAWAL, 8000, "")
        val id = s.pending.single().id
        s = db.decide(parent, s, id, Decision.APPROVE)
        s = db.dailyLimit(parent, s, DailyLimit(20000, setOf(Kind.DEPOSIT, Kind.WITHDRAWAL)))
        assertEquals(Stage.PENDING, s.pending.single().stage)
        s = db.decide(parent, s, id, Decision.REJECT)
        s = db.cash(parent, s, Kind.DEPOSIT, 6001, "Test")
        assertTrue(s.pending.single().needsBoth)
        assertEquals(14000L, s.minor)
        db.close()
        database().use { assertEquals(s, it.read()) }
    }

    @Test fun delayedPostingAndRetryAcrossRestart() = runLedger { store ->
        var s = store.setInterest(parent, store.read(), false, 1200)
        assertEquals(0, s.savings!!.effective(LocalDate.parse("2024-12-31")))
        assertEquals(1200, s.savings!!.effective(LocalDate.parse("2025-01-01")))
        s = store.cash(parent, s, Kind.DEPOSIT, 100000, "Test")
        time = Instant.parse("2025-04-04T10:00:00Z")
        val posted = store.cash(parent, s, Kind.DEPOSIT, 100, "Test")
        assertEquals(listOf(0L, 1019L, 930L, 1039L), posted.savings!!.periods.map { it.credited })
        assertEquals(103088L, posted.minor)
        assertEquals(posted, store.cash(parent, s, Kind.DEPOSIT, 100, "Test"))
        val entries = posted.history.filter { it.source == "interest/post" }
        assertEquals(listOf("2025-02-01","2025-03-01","2025-04-01"), entries.map { it.effective.toString() })
        assertTrue(entries.all { it.recorded == time.toEpochMilli() })
        store.close()
        database().use { assertEquals(posted, it.read()) }
    }

    @Test fun reservationsAndGoalsDoNotReduceInterest() = runLedger { store ->
        time = Instant.parse("2025-03-31T21:59:00Z")
        var s = store.read()
        assertEquals(s, store.setInterest(child, s, false, 500))
        assertEquals(s, store.setInterest(DemoProfile.SECOND, s, true, 500))
        assertEquals(s, store.setInterest(parent, s, false, 10001))
        s = store.setInterest(parent, s, false, 500)
        time = Instant.parse("2025-03-31T22:00:00Z")
        s = store.cash(parent, s, Kind.DEPOSIT, 100000, "Test")
        assertEquals("2025-04-01", s.history.single().effective.toString())
        s = store.createGoal(child, s, "Test", 30000, true)
        s = store.allocate(child, s, s.goals.single().id, 30000)
        s = store.cash(child, s, Kind.WITHDRAWAL, 20000, "")
        assertEquals(50000L, s.available)
        time = Instant.parse("2025-05-01T10:00:00Z")
        assertEquals(50411L, store.read().available)
    }

    @Test fun overrideOffThenReturnToFamily() = runLedger { store ->
        assertTrue(store.saveChild(parent, store.children(), Child(0, "Test", null, null, true)))
        val familyRate = store.setInterest(parent, store.read(), false, 500)
        val off = store.setInterest(parent, familyRate, true, 0)
        val jan = LocalDate.of(2025, 1, 1)
        assertEquals(0, off.savings!!.effective(jan))
        assertEquals(500, store.read(2).savings!!.effective(jan))
        time = Instant.parse("2025-01-01T12:00:00Z")
        val inherited = store.setInterest(parent, off, true, null)
        assertEquals(0, inherited.savings!!.effective(jan))
        assertEquals(500, inherited.savings!!.effective(jan.plusDays(1)))
    }

    @Test fun excessBalanceAndClockRollbackBlockCash() = runLedger { store ->
        var s = store.setInterest(parent, store.read(), false, 10000)
        repeat(10) { s = store.cash(parent, s, Kind.DEPOSIT, MAX_OPERATION, "Test") }
        time = Instant.parse("2025-02-01T10:00:00Z")
        val blocked = store.cash(child, s, Kind.WITHDRAWAL, 1, "")
        assertEquals(InterestBlock.LIMIT, blocked.savings!!.blocked)
        assertTrue(blocked.pending.isEmpty())
        assertEquals(MAX_BALANCE, blocked.minor)
        assertEquals(1, blocked.savings!!.periods.size)
        time = Instant.parse("2025-01-04T10:00:00Z")
        val rollback = store.read()
        assertEquals(InterestBlock.CLOCK, rollback.savings!!.blocked)
        assertEquals(rollback, store.cash(child, rollback, Kind.WITHDRAWAL, 1, ""))
    }

    @Test fun legacyCashIsOpeningBalanceWithoutFabricatedDates() {
        try {
            ctx.openOrCreateDatabase(name, 0, null).use { db ->
                db.execSQL("CREATE TABLE catalog (task TEXT PRIMARY KEY,title TEXT NOT NULL,reward INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY, source TEXT UNIQUE NOT NULL, points INTEGER NOT NULL, minor INTEGER NOT NULL, note TEXT NOT NULL DEFAULT '')")
                db.execSQL("""INSERT INTO events VALUES(1,'PLANTS/APPROVED#0',10,0,''),
                    (2,'exchange/request#1',0,0,''),(3,'exchange/post#2',-10,100,'')""")
                db.version = 2
            }
            database().use { store ->
                assertTrue(store.createFamily(parent, family))
                val old = store.read()
                assertEquals(100L, old.minor)
                assertTrue(old.history.all { it.effective == null && it.recorded == null })
                store.setInterest(parent, old, false, 1200)
                time = Instant.parse("2025-02-01T10:00:00Z")
                val result = store.read()
                assertEquals(101L, result.minor)
                assertEquals(listOf(0L, 1L), result.savings!!.periods.map { it.credited })
                assertEquals(old.history, result.history.take(2))
            }
        } finally { ctx.deleteDatabase(name) }
    }

    @Test fun failedInsertRollsBackPeriodAndRetryReplaysOnce() = runLedger { store ->
        val s = store.setInterest(parent, store.read(), false, 1200)
        store.cash(parent, s, Kind.DEPOSIT, 100000, "Test")
        val db = store.writableDatabase
        db.execSQL("""CREATE TEMP TRIGGER fail_credit BEFORE INSERT ON events
            WHEN NEW.source LIKE 'interest/%' BEGIN SELECT RAISE(ABORT,'test'); END""")
        time = Instant.parse("2025-02-01T10:00:00Z")
        try {
            store.read()
            fail("Expected aborted credit")
        } catch (_: android.database.sqlite.SQLiteException) {
            db.rawQuery("SELECT count(*) FROM periods", null).use {
                it.moveToFirst()
                assertEquals(0, it.getInt(0))
            }
        } finally { db.execSQL("DROP TRIGGER fail_credit") }
        assertEquals(101019L, store.read().minor)
        assertEquals(101019L, store.read().minor)
    }

    @Test fun westwardChangeAfterDstDoesNotReopenMarch() = runLedger { store ->
        val s = store.setInterest(parent, store.read(), false, 1200)
        store.cash(parent, s, Kind.DEPOSIT, 100000, "Test")
        time = Instant.parse("2025-03-30T00:30:00Z")
        val before = requireNotNull(store.calendar())
        assertFalse(store.scheduleZone(child, before, "America/New_York"))
        assertFalse(store.scheduleZone(parent, before, "not-a-zone"))
        assertTrue(store.scheduleZone(parent, before, "America/New_York"))
        assertFalse(store.scheduleZone(parent, before, "Asia/Tokyo"))
        time = Instant.parse("2025-03-31T21:59:59Z")
        assertEquals("Europe/Warsaw", store.family()!!.zone)
        assertEquals(101949L, store.read().minor)
        time = Instant.parse("2025-03-31T22:00:00Z")
        database().use { reopened ->
            assertEquals("America/New_York", reopened.family()!!.zone)
            assertEquals("2025-04-01", reopened.calendar()!!.day.toString())
            val posted = reopened.read()
            assertEquals(102988L, posted.minor)
            time = Instant.parse("2025-04-01T04:00:00Z")
            assertEquals(posted, reopened.read())
        }
    }

    @Test fun cancelAndRescheduleEastwardAtOldZoneBoundary() = runLedger { store ->
        val original = store.calendar()!!
        assertTrue(store.scheduleZone(parent, original, "Asia/Tokyo"))
        assertTrue(store.scheduleZone(parent, store.calendar()!!, original.zone))
        assertNull(store.calendar()!!.pending)
        assertTrue(store.scheduleZone(parent, store.calendar()!!, "Asia/Tokyo"))
        time = Instant.parse("2024-12-31T22:59:59Z")
        assertEquals("2024-12-31", store.calendar()!!.day.toString())
        time = Instant.parse("2024-12-31T23:00:00Z")
        assertEquals("Asia/Tokyo", store.calendar()!!.zone)
        assertEquals("2025-01-01", store.calendar()!!.day.toString())
        assertEquals(1, store.read().savings!!.periods.size)
        assertFalse(store.scheduleZone(parent, original, "Europe/London"))
    }

    @Test fun concurrentOpenClosesOnlyOnce() = runLedger { store ->
        val s = store.setInterest(parent, store.read(), false, 1200)
        store.cash(parent, s, Kind.DEPOSIT, 100000, "Test")
        time = Instant.parse("2025-02-01T10:00:00Z")
        val pool = Executors.newFixedThreadPool(2)
        try {
            val attempts = List(2) { pool.submit<Long> { database().use { it.read().minor } } }
            attempts.forEach { assertEquals(101019L, it.get()) }
            assertEquals(2, store.read().history.size)
        } finally { pool.shutdownNow() }
    }
}
