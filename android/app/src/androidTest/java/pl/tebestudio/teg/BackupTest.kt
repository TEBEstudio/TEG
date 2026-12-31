package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import javax.crypto.KeyGenerator
import org.junit.Assert.*
import org.junit.Test

class BackupTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val owner = DemoProfile.PARENT
    private val child = DemoProfile.CHILD
    private fun key() = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    private fun family(block: (DemoStore, File) -> Unit) {
        DemoStore(context, null, false).use { db ->
            check(db.createFamily(owner, FamilySettings("Test", "Owner", "PLN","Europe/Warsaw")))
            check(db.saveChild(owner, db.children(), Child(0,"Alpha",null,null,true)))
            val folder = File(context.noBackupFilesDir, "archives/" + db.readableDatabase.archivePolicy().family)
            try { block(db, folder) } finally { folder.deleteRecursively() }
        }
    }

    @Test fun roundTripProtectsPendingReservationsAndRefusesOverwrite() = family { db, _ ->
        val s = db.cash(owner, db.read(), Kind.DEPOSIT, 6000, "Test")
        val pending = db.cash(child, s, Kind.WITHDRAWAL, 2000, "Test")
        assertEquals(4000L, pending.available)
        val data = db.archiveData(owner)
        val family = db.readableDatabase.archivePolicy().family
        assertThrows(IllegalArgumentException::class.java) { db.archiveData(child) }
        assertThrows(IllegalArgumentException::class.java) { db.restoreData(owner, data, family) }
        DemoStore(context, null, false).use { other ->
            assertThrows(IllegalArgumentException::class.java) { other.restoreData(owner, data, "wrong") }
            assertNull(other.family())
            other.restoreData(owner, data, family)
            assertEquals(pending, other.read())
        }
        assertEquals(pending, db.read())
    }

    @Test fun rejectsChangedBytesWrongFamilyAndWrongKey() {
        val secret = key()
        val codec = ArchiveCodec(secret, "a")
        val data = "Test".toByteArray()
        val bytes = codec.seal(data)
        assertFalse(bytes.contentEquals(codec.seal(data)))
        assertArrayEquals(data, codec.open(bytes))
        assertThrows(Exception::class.java) { ArchiveCodec(secret, "b").open(bytes) }
        assertThrows(Exception::class.java) { ArchiveCodec(key(), "a").open(bytes) }
        bytes[13] = bytes[13].inc()
        assertThrows(Exception::class.java) { codec.open(bytes) }
    }

    @Test fun autoWaitsOneDayAndOnlyVerifiedNewCopiesRotate() = family { db, folder ->
        var time = 1_800_000_000_000L
        val secret = key()
        val backup = LocalBackups(context, db, { time }) { _, _ -> secret }
        assertThrows(IllegalArgumentException::class.java) { backup.save(child, true) }
        assertTrue(backup.save(owner, false).created)
        assertEquals(250, db.readableDatabase.archivePolicy().megabytes)
        db.archiveLimit(owner, 2)
        time += 86_399_999
        assertFalse(backup.save(owner, false).created)
        time++
        assertTrue(backup.save(owner, false).created)
        time += 86_400_000
        assertFalse(backup.save(owner, false).created)
        repeat(5) { backup.save(owner, true) }
        assertEquals(7, folder.listFiles()!!.size)
        val files = folder.listFiles()!!.toSet()
        val bad = files.maxBy { it.name }
        bad.writeBytes(byteArrayOf(0))
        assertThrows(Exception::class.java) { backup.save(owner, false) }
        assertEquals(files, folder.listFiles()!!.toSet())
        val copies = backup.save(owner, true).copies
        assertEquals(7, copies.size)
        assertThrows(Exception::class.java) { backup.restore(owner, copies[1]) }
        assertEquals(1, backup.restore(owner, copies.first()).size)
        assertThrows(IllegalArgumentException::class.java) { backup.restore(child, copies.first()) }
    }
}
