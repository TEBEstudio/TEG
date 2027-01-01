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
    private fun image(): java.io.InputStream {
        val bitmap = android.graphics.Bitmap.createBitmap(20, 20, android.graphics.Bitmap.Config.ARGB_8888)
        val out = java.io.ByteArrayOutputStream()
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        bitmap.recycle()
        return out.toByteArray().inputStream()
    }

    @Test fun requiredPhotoIsPrivateUntilSubmissionAndPolicyIsFrozen() =
        fixture(WorkRule("Test", 7, photos = PhotoMode.REQUIRED, photoLimit = 1)) { db, t ->
            var s = db.act(child, t, db.read())
            s = db.defineTask(owner, s, t, WorkRule("Test", 9))
            assertEquals(s, db.act(child, t, s))
            assertEquals(s, db.attachPhoto(owner, s, t, image()))
            assertEquals(s, db.attachPhoto(other, s, t, image()))
            assertEquals(s, db.attachPhoto(child, s, t, byteArrayOf(1,2).inputStream()))
            val prior = s
            s = db.attachPhoto(child, prior, t, image())
            assertEquals(s, db.attachPhoto(child, prior, t, image()))
            assertEquals(s, db.attachPhoto(child, s, t, image()))
            val id = s.work.open(t)!!.drafts.single().id
            assertNull(db.photo(owner, 1, id))
            assertNotNull(db.photo(child, 1, id))
            database().use { assertEquals(s, it.read()) }
            s = db.discardPhoto(child, s, id)
            assertNull(db.photo(child, 1, id))
            s = db.attachPhoto(child, s, t, image())
            val saved = s.work.open(t)!!.drafts.single().id
            s = db.act(child, t, s)
            assertNotNull(db.photo(owner, 1, saved))
            assertNull(db.photo(other, 1, saved))
            assertNull(db.photo(other, 2, saved))
            assertNull(db.photo(DemoProfile.SECOND, 1, saved))
            assertEquals(s, db.discardPhoto(child, s, saved))
            s = db.act(owner, t, s)
            assertEquals(7L, s.points)
            s = db.act(child, t, s)
            assertEquals(s, db.attachPhoto(child, s, t, image()))
        }

    @Test fun photoRetentionStartsAtFinalDecisionAndKeepsHistory() =
        fixture(WorkRule("Test", 7, photos = PhotoMode.REQUIRED)) { db, t ->
            var s = db.act(child, t, db.read())
            assertEquals(90, s.work.retentionDays)
            assertEquals(s, db.photoRetention(child, s, 1))
            assertEquals(s, db.photoRetention(owner, s, 0))
            s = db.act(child, t, db.attachPhoto(child, s, t, image()), note = "First")
            assertEquals(TaskState.SUBMITTED, s.family.state(t))
            time = time.plusSeconds(100 * 86400)
            s = db.read()
            val id = s.work.open(t)!!.photos.single().id
            assertNotNull(db.photo(owner, 1, id))
            s = db.act(owner, t, s, Review.RETURN, "Again")
            assertEquals(TaskState.RETURNED, s.family.state(t))
            time = time.plusSeconds(100 * 86400)
            assertNotNull(db.read().work.open(t))
            assertNotNull(db.photo(owner, 1, id))
            s = db.act(child, t, db.read())
            assertEquals(s, db.act(child, t, s))
            s = db.act(child, t, db.attachPhoto(child, s, t, image()), note = "Second")
            val run = s.work.open(t)!!
            assertEquals(run.steps.filter { it.state == TaskState.SUBMITTED }.map { it.event },
                run.photos.map { it.submission })
            s = db.act(owner, t, s)
            time = time.plusSeconds(90 * 86400 - 1)
            assertTrue(db.read().work.runs.single().photos.all { it.available })
            time = time.plusSeconds(1)
            val expired = db.read()
            assertNull(db.photo(owner, 1, id))
            assertTrue(expired.work.runs.single().photos.none { it.available })
            assertEquals(s.history, expired.history)
            assertEquals(s.work.runs.single().steps, expired.work.runs.single().steps)
        }

    @Test fun commentsSurviveInboxExpiryRestartAndArchiveRestore() =
        fixture(WorkRule("Test", 7)) { db, t ->
            var s = db.act(child,t,db.read())
            s = db.act(child,t,s,note = "Próba 1")
            s = db.act(owner,t,s,Review.RETURN,"Popraw")
            s = db.act(child,t,s)
            s = db.act(child,t,s,note = "Próba 2")
            s = db.act(owner,t,s,Review.REJECT,"Uzasadnienie")
            val expected = listOf("Próba 1","Popraw","Próba 2","Uzasadnienie")
            fun notes(value: DemoAccounts) = value.work.runs.single().steps.map { it.note }.filter(String::isNotEmpty)
            assertEquals(expected,notes(s))
            time = time.plusSeconds(365L * 86400)
            assertTrue(db.inbox(child).items.isEmpty())
            db.close()
            database().use { reopened ->
                assertEquals(expected,notes(reopened.read()))
                val data = reopened.archiveData(owner)
                DemoStore(context,null,false,clock).use { copy ->
                    copy.restoreData(owner,data,reopened.readableDatabase.archivePolicy().family)
                    assertEquals(expected,notes(copy.read()))
                    assertEquals(0L,copy.read().points)
                }
            }
        }

    @Test fun optionalPhotoMayBeOmittedAndOwnerCanConfigureRetention() =
        fixture(WorkRule("Test", 7, photos = PhotoMode.OPTIONAL)) { db, t ->
            val s = db.photoRetention(owner, db.read(), 30)
            assertEquals(30, s.work.retentionDays)
            assertEquals(TaskState.SUBMITTED, db.act(child, t, db.act(child, t, s)).family.state(t))
        }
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
