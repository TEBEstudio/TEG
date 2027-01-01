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
        assertEquals(2,plan.pending)
        assertFalse(plan.ready)
    }

    @Test fun transferSurvivesRemovalRestartAndArchiveRotation() = family { db, backup ->
        val funded = db.cash(owner, db.read(), Kind.DEPOSIT, 500, "Test")
        val enabled = db.enableTransfers(owner,funded,true)
        val pending = db.transfer(DemoProfile.CHILD,enabled,enabled.recipients.single(),500,"Test")
        db.decide(owner,pending,pending.pending.single().id,Decision.APPROVE)
        assertEquals(500L,db.read(2).minor)
        val before = db.read(2).history
        val old = backup.save(owner,true).copies.single()
        deactivate(db)
        val plan = backup.preview(owner,1)
        assertTrue(backup.remove(owner,plan,true))
        assertEquals(2L,db.children().single().id)
        assertThrows(IllegalArgumentException::class.java) { db.read(1) }
        assertFalse(db.saveChild(owner, db.children(),first.copy(id=1)))
        assertTrue(db.saveChild(owner,db.children(),first.copy(name="Gamma")))
        assertEquals(3L,db.children().last().id)
        assertEquals(before,db.read(2).history)
        val day = requireNotNull(db.calendar()).day
        val report = db.report(owner,null,ReportRange(day,day))
        assertEquals(500L, report.closing)
        assertEquals(report.transfersIn,report.transfersOut)
        val retired = db.ledgerProfiles().first()
        assertTrue(retired.name.isBlank() && retired.year == null && retired.avatar == null && !retired.active)
        assertThrows(NoSuchElementException::class.java) { backup.restore(owner,old) }
        assertEquals(2L,backup.restore(owner,backup.list(owner).single()).single().id)
        DemoStore(context,db.databaseName).use { reopened ->
            assertEquals(listOf(2L,3L),reopened.children().map { it.id })
            assertEquals(before,reopened.read(2).history)
            assertTrue(reopened.readableDatabase.isDatabaseIntegrityOk)
        }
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
}
