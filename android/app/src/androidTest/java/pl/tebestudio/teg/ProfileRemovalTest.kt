package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID
import javax.crypto.KeyGenerator

class ProfileRemovalTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val owner = DemoProfile.PARENT
    private val first = Child(0,"Alpha",2018,avatars.first(),true)
    private val second = Child(0,"Beta",null,null,true)
    private val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    private fun family(block: (DemoStore, LocalBackups) -> Unit) {
        val name = "test-${UUID.randomUUID()}.db"
        val store = DemoStore(context, name)
        val folder = File(context.noBackupFilesDir, "archives/" + store.readableDatabase.archivePolicy().family)
        try {
            check(store.createFamily(owner, FamilySettings("Test","Owner","PLN","Europe/Warsaw")))
            check(store.saveChild(owner, store.children(), first))
            check(store.saveChild(owner, store.children(), second))
            block(store, LocalBackups(context, store) { _,_ -> key })
        } finally {
            store.close()
            context.deleteDatabase(name)
            folder.deleteRecursively()
        }
    }

    private fun deactivate(db: DemoStore) {
        check(db.saveChild(owner, db.children(), db.children().first().copy(active=false)))
    }

    @Test fun requiresFounderReauthorizationAndUnchangedPreview() = family { db, backup ->
        assertFalse(backup.preview(owner,1).ready)
        deactivate(db)
        val plan = backup.preview(owner,1)
        assertTrue(plan.ready)
        for (actor in listOf(DemoProfile.CHILD,DemoProfile.SECOND)) {
            assertThrows(IllegalArgumentException::class.java) { backup.preview(actor,1) }
            assertThrows(IllegalArgumentException::class.java) { backup.remove(actor,plan,true) }
        }
        assertThrows(IllegalArgumentException::class.java) { backup.remove(owner,plan,false) }
        assertTrue(db.saveChild(owner,db.children(),db.children().first().copy(active=true)))
        deactivate(db)
        assertThrows(IllegalArgumentException::class.java) { backup.remove(owner,plan,true) }
        assertEquals(2, db.children().size)
    }

    @Test fun nonzeroBalanceRefused() = family { db, backup ->
        db.cash(owner, db.read(), Kind.DEPOSIT, 500, "Test")
        deactivate(db)
        val plan = backup.preview(owner,1)
        assertFalse(plan.ready)
        assertThrows(IllegalArgumentException::class.java) { backup.remove(owner,plan,true) }
        assertEquals(500L, db.read().minor)
    }

    @Test fun unresolvedTaskAndDepositRefused() = family { db, backup ->
        val active = db.act(DemoProfile.CHILD,DemoTask.TABLE,db.read())
        db.cash(DemoProfile.CHILD,active,Kind.DEPOSIT,500,"Test")
        deactivate(db)
        val plan = backup.preview(owner,1)
        assertTrue(plan.hasHistory)
        assertFalse(plan.ready)
    }

    @Test fun postedTransferBlocksRemovalEvenAfterSettlement() = family { db, backup ->
        val funded = db.cash(owner, db.read(), Kind.DEPOSIT, 500, "Test")
        val enabled = db.enableTransfers(owner,funded,true)
        val pending = db.transfer(DemoProfile.CHILD,enabled,enabled.recipients.single(),500,"Test")
        db.decide(owner,pending,pending.pending.single().id,Decision.APPROVE)
        assertEquals(500L,db.read(2).minor)
        val before = db.read(2).history
        deactivate(db)
        assertEquals(0L,db.read(1).minor)
        val plan = backup.preview(owner,1)
        assertTrue(plan.hasHistory)
        assertThrows(IllegalArgumentException::class.java) { backup.remove(owner,plan,true) }
        assertEquals(before,db.read(2).history)
    }

    @Test fun emptyProfileRemovedFromDatabaseAndAllCopiesWithoutChangingSibling() = family { db, backup ->
        val old = backup.save(owner,true).copies.single()
        db.cash(owner, db.read(2), Kind.DEPOSIT, 500, "Test")
        val before = db.read(2).history
        deactivate(db)
        val plan = backup.preview(owner,1)
        assertTrue(backup.remove(owner,plan,true))
        assertEquals(2L,db.children().single().id)
        assertThrows(IllegalArgumentException::class.java) { db.read(1) }
        assertFalse(db.saveChild(owner, db.children(),first.copy(id=1)))
        assertTrue(db.saveChild(owner,db.children(),first.copy(name="Gamma")))
        assertEquals(3L,db.children().last().id)
        val copies = backup.list(owner)
        assertEquals(2,copies.size)
        assertEquals(old.time,copies.last().time)
        assertEquals(listOf(500L,0L),copies.map { backup.restore(owner,it).single().minor })
        DemoStore(context,db.databaseName).use { reopened ->
            assertEquals(listOf(2L,3L),reopened.children().map { it.id })
            assertEquals(before,reopened.read(2).history)
            assertTrue(reopened.readableDatabase.isDatabaseIntegrityOk)
        }
    }

    @Test fun rejectedDepositStillBlocksRemoval() = family { db, backup ->
        val pending = db.cash(DemoProfile.CHILD,db.read(),Kind.DEPOSIT,500,"Test")
        db.decide(owner,pending,pending.pending.single().id,Decision.REJECT)
        deactivate(db)
        assertEquals(0L,db.read().minor)
        assertTrue(backup.preview(owner,1).hasHistory)
    }

    @Test fun archiveFailureRollsBackAndKeepsOriginalCopy() = family { db, backup ->
        deactivate(db)
        val old = backup.save(owner,true).copies.single()
        val failure = LocalBackups(context,db) { _,_ -> error("Simulated storage error") }
        val plan = failure.preview(owner,1)
        assertThrows(IllegalStateException::class.java) { failure.remove(owner,plan,true) }
        assertEquals(plan,backup.preview(owner,1))
        assertEquals(2,backup.restore(owner,old).size)
    }

    @Test fun v23DatabaseAndCopyRemainReadable() = family { db, backup ->
        val bytes = db.readableDatabase.snapshot(23)
        val policy = db.readableDatabase.archivePolicy()
        DemoStore(context,null).use { copy ->
            copy.restoreData(owner,bytes,policy.family)
            assertEquals(db.children(),copy.children())
        }
        // Recreate the prior schema only in this test's newly created, private database.
        db.writableDatabase.execSQL("DROP TABLE removed_profiles")
        db.writableDatabase.version = 23
        db.close()
        assertEquals(24, db.readableDatabase.version)
        assertArrayEquals(bytes,db.readableDatabase.snapshot(23))
        assertFalse(backup.preview(owner,1).ready)
    }

    @Test fun rejectedTaskWithCommentAndPhotoIsHistory() = family { db, backup ->
        val task = DemoTask.TABLE
        db.defineTask(owner,db.read(),task,WorkRule("Test",9,photos=PhotoMode.REQUIRED))
        val data = java.io.ByteArrayOutputStream()
        val bitmap = android.graphics.Bitmap.createBitmap(24,24,android.graphics.Bitmap.Config.ARGB_8888)
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,data)
        bitmap.recycle()
        for (id in 1L..2L) {
            val child = DemoProfile.child(id)
            var s = db.act(child,task,db.read(id))
            s = db.attachPhoto(child,s,task,data.toByteArray().inputStream())
            s = db.act(child,task,s,note="Comment")
            s = db.act(owner,task,s,Review.REJECT,"Reason")
            assertEquals(TaskState.REJECTED,s.family.state(task))
        }
        deactivate(db)
        val preview = backup.preview(owner,1)
        assertTrue(preview.hasHistory)
        assertThrows(IllegalArgumentException::class.java) { backup.remove(owner,preview,true) }
        val history = db.inspectRestored(1).work.runs.single()
        assertEquals(1,history.photos.size)
        assertTrue(history.steps.any { it.note == "Comment" })
        assertEquals(1,db.read(2).work.runs.single().photos.size)
    }

    @Test fun newRetirementCannotReopenAPreviouslyClosedProfile() = family { db, backup ->
        // Remove in reverse ID order to check backup generation ordering.
        val rows = db.children()
        check(db.saveChild(owner,rows,rows.last().copy(active=false)))
        assertTrue(backup.remove(owner,backup.preview(owner,2),true))
        deactivate(db)
        assertTrue(backup.remove(owner,backup.preview(owner,1),true))
        assertTrue(db.children().isEmpty())
        for (copy in backup.list(owner)) assertTrue(backup.restore(owner,copy).isEmpty())
        assertTrue(db.saveChild(owner,db.children(),first))
        assertEquals(3L,db.children().single().id)
    }
}
