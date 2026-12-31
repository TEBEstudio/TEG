package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.time.*
import java.util.UUID
import java.util.concurrent.Executors

class WorkTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "test-${UUID.randomUUID()}.db"
    private var time = Instant.parse("2026-01-04T20:00:00Z")
    private val clock = object : Clock() {
        override fun instant() = time
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = fixed(time, zone)
    }
    private val owner = DemoProfile.PARENT
    private val child = DemoProfile.CHILD
    private val other = DemoProfile.child(2)
    private fun database() = DemoStore(context, name, clock = clock)
    private fun fixture(rule: WorkRule, test: (DemoStore, DemoTask) -> Unit) {
        try {
            database().use { db ->
                assertTrue(db.createFamily(owner, FamilySettings("Test","Owner","PLN","Europe/Warsaw")))
                assertTrue(db.saveChild(owner, db.children(), Child(0,"Test",null,null,true)))
                val s = db.read()
                assertEquals(s, db.defineTask(child, s, null, rule))
                assertEquals(s, db.defineTask(owner, s, null, rule.copy(limit = 10001)))
                test(db, db.defineTask(owner, s, null, rule).work.rules.keys.single())
            }
        } finally { context.deleteDatabase(name) }
    }

    @Test fun sevenDayCeilingAndUnicodeLimits() = fixture(WorkRule("Test", 7)) { db, t ->
        val rule = WorkRule("Test", 7, "🍀".repeat(2000), minutes = 10080)
        assertTrue(rule.valid)
        assertFalse(rule.copy(description = rule.description + "x").valid)
        assertFalse(rule.copy(minutes = 10081).valid)
        val s = db.act(child, t, db.read())
        assertEquals(s, db.act(child, t, s, note = "🍀".repeat(1001)))
        time = time.plusSeconds(7 * 86400 - 1)
        assertEquals(TaskState.ACTIVE, db.read().family.state(t))
        time = time.plusSeconds(1)
        val expired = db.read()
        assertEquals(TaskState.EXPIRED, expired.family.state(t))
        assertEquals(604800000L, expired.work.runs.single().spent)
        assertEquals(expired, db.act(child, t, s))
    }

    @Test fun onlyConfirmedIntervalsCountTowardWorkBadge() = fixture(WorkRule("Test", 7)) { db, t ->
        var s = db.enableBadges(owner, db.read(), true)
        s = db.defineBadge(owner, s, null, BadgeRule("Test", Criterion.WORK_TIME, 60000))
        s = db.act(child, t, s)
        time = time.plusSeconds(45)
        s = db.act(child, t, s)
        time = time.plusSeconds(1500)
        s = db.act(owner, t, s)
        assertEquals(45000L, s.badges.list.last().progress)
        s = db.act(child, t, s)
        time = time.plusSeconds(15)
        s = db.act(child, t, s)
        assertNull(s.badges.list.last().earned)
        assertNotNull(db.act(owner, t, s).badges.list.last().earned)
    }

    @Test fun correctionsKeepClockAndLockUntilExpiry() =
        fixture(WorkRule("Test", 10, exclusive = true, minutes = 60)) { db, t ->
            var s = db.act(child, t, db.read())
            time = time.plusSeconds(35 * 60)
            s = db.act(child, t, s, note = "First")
            assertEquals(35 * 60000L, s.work.open(t)!!.spent)
            val sibling = db.read(2)
            assertEquals(sibling, db.act(other, t, sibling))
            s = db.act(owner, t, s, Review.RETURN, "Again")
            s = db.act(child, DemoTask.TABLE, s)
            assertEquals(s, db.act(child, t, s))
            s = db.act(child, DemoTask.TABLE, s, Review.CANCEL)
            time = time.plusSeconds(7200)
            s = db.act(child, t, s)
            s = db.defineTask(owner, s, t, WorkRule("New", 30, minutes = 120))
            time = time.plusSeconds(25 * 60)
            s = db.act(child, t, s)
            assertEquals(TaskState.EXPIRED, s.family.state(t))
            val run = s.work.runs.first()
            assertEquals(3600000L, run.spent)
            assertEquals(listOf("", "First","Again","",""), run.steps.map { it.note })
            assertEquals(0L, s.points)
            assertEquals(TaskState.ACTIVE, db.act(other, t, db.read(2)).family.state(t))
        }

    @Test fun familyQuotaBelongsToStartWeekAndRepeatedAwardsAreSeparate() =
        fixture(WorkRule("Test", 10, limit = 1, window = Window.WEEK, shared = true)) { db, t ->
            var s = db.taskRate(owner, db.read(), t, 15)
            s = db.act(child, t, s)
            s = db.taskRate(owner, s, t, 25)
            assertTrue(t in db.read(2).work.full)
            time = time.plusSeconds(3 * 3600)
            assertFalse(t in db.read(2).work.full)
            s = db.act(child, t, db.read())
            s = db.act(owner, t, s)
            assertEquals(15L, s.points)
            assertEquals(LocalDate.parse("2026-01-04"), s.work.runs.single().startDay)
            s = db.act(child, t, s)
            s = db.act(child, t, s)
            val posted = db.act(owner, t, s)
            assertEquals(posted, db.act(owner, t, s))
            assertEquals(40L, posted.points)
            assertEquals(40L, posted.family.points)
            assertEquals(listOf(15L,25L), posted.work.runs.map { it.awarded })
            assertEquals(posted, db.act(child, t, posted))
            var unpaid = db.act(child, t, posted, unpaid = true)
            unpaid = db.act(child, t, unpaid)
            assertEquals(unpaid, db.act(owner, t, unpaid, award = 1))
            val done = db.act(owner, t, unpaid)
            assertEquals(40L, done.points)
            db.close()
            database().use { assertEquals(done, it.read()) }
        }

    @Test fun cancellationReleasesOnlyThisChildAndWithdrawalIsFinal() =
        fixture(WorkRule("Test", 7, limit = 1)) { db, t ->
            var s = db.act(child, t, db.read())
            assertFalse(t in db.read(2).work.full)
            s = db.act(child, t, s)
            assertEquals(s, db.act(owner, t, s, Review.CANCEL))
            s = db.act(owner, t, s, Review.CANCEL, "Test")
            assertFalse(t in s.work.full)
            assertTrue(s.work.runs.single().steps.last().byParent)
            s = db.act(child, t, s)
            s = db.act(child, t, s)
            s = db.act(child, t, s, Review.CANCEL)
            assertFalse(t in s.work.full)
            assertEquals(s, db.act(owner, t, s))
            assertEquals(0L, s.points)
        }

    @Test fun exclusiveStartRaceAndFailedAwardAreAtomic() =
        fixture(WorkRule("Test", 7, exclusive = true)) { db, t ->
            val views = listOf(db.read(), db.read(2))
            val pool = Executors.newFixedThreadPool(2)
            try {
                val starts = views.map { view -> pool.submit<DemoAccounts> {
                    database().use { it.act(DemoProfile.child(view.child.id), t, view) }
                } }
                val active = starts.map { it.get() }.single { it.family.state(t) == TaskState.ACTIVE }
                val submitted = db.act(DemoProfile.child(active.child.id), t, active)
                val sql = db.writableDatabase
                sql.execSQL("""CREATE TEMP TRIGGER fail_work BEFORE UPDATE ON work_runs
                    WHEN NEW.state='APPROVED' BEGIN SELECT RAISE(ABORT,'test'); END""")
                try {
                    db.act(owner, t, submitted)
                    fail("Missing rollback")
                } catch (_: android.database.sqlite.SQLiteException) {
                    assertEquals(submitted, db.read(active.child.id))
                } finally { sql.execSQL("DROP TRIGGER fail_work") }
                assertEquals(9L, db.act(owner, t, submitted, award = 9).points)
            } finally { pool.shutdownNow() }
        }
}
