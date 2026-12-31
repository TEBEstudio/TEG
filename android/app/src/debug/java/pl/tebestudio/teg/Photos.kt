package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.time.Instant

internal fun SQLiteDatabase.addPhotos() {
    for (table in listOf("task_rules", "work_runs")) {
        execSQL("ALTER TABLE $table ADD COLUMN photoMode TEXT NOT NULL DEFAULT 'OFF'")
        execSQL("ALTER TABLE $table ADD COLUMN photoLimit INTEGER NOT NULL DEFAULT 3")
    }
    execSQL("ALTER TABLE work_runs ADD COLUMN closedAt INTEGER")
    execSQL("CREATE TABLE photo_policy(days INTEGER NOT NULL CHECK(days>0))")
    execSQL("INSERT INTO photo_policy VALUES(90)")
    execSQL("""CREATE TABLE work_photos(id INTEGER PRIMARY KEY AUTOINCREMENT,
        run INTEGER NOT NULL, submission INTEGER, jpeg BLOB)""")
    execSQL("CREATE INDEX photos_by_run ON work_photos(run,submission)")
}

internal fun SQLiteDatabase.photoRefs(child: Long): Map<Long,List<PhotoRef>> {
    val result = mutableMapOf<Long,MutableList<PhotoRef>>()
    rawQuery("""SELECT p.run,p.id,p.submission,p.jpeg IS NOT NULL FROM work_photos p
        JOIN work_runs w ON w.id=p.run WHERE w.child=? ORDER BY p.id""", arrayOf(child.toString())).use {
        while (it.moveToNext()) result.getOrPut(it.getLong(0)) { mutableListOf() } +=
            PhotoRef(it.getLong(1), if (it.isNull(2)) null else it.getLong(2), it.getInt(3) == 1)
    }
    return result
}

internal fun SQLiteDatabase.retentionDays() = rawQuery("SELECT days FROM photo_policy", null).use {
    check(it.moveToFirst())
    it.getInt(0)
}

internal fun SQLiteDatabase.purgeClosedPhotos(now: Instant) {
    val cutoff = now.toEpochMilli() - retentionDays() * 86_400_000L
    execSQL("""UPDATE work_photos SET jpeg=NULL WHERE jpeg IS NOT NULL AND submission IS NOT NULL
        AND run IN (SELECT id FROM work_runs WHERE closedAt<=?
        AND state IN ('APPROVED','REJECTED','CANCELLED','EXPIRED'))""", arrayOf(cutoff))
}

fun DemoStore.photoRetention(actor: DemoProfile, expected: DemoAccounts, days: Int) =
    change(actor, expected) { db, _ ->
        if (actor == DemoProfile.PARENT && days > 0) db.execSQL("UPDATE photo_policy SET days=?", arrayOf(days))
    }

// Decode only bounded still images. A fresh JPEG carries no original filename, EXIF or location.
private fun sanitizedPhoto(input: InputStream): ByteArray {
    val data = ByteArrayOutputStream()
    val buffer = ByteArray(16384)
    while (true) {
        val n = input.read(buffer)
        if (n < 0) break
        require(n > 0 && data.size() + n <= 12 * 1024 * 1024)
        data.write(buffer, 0, n)
    }
    val source = ImageDecoder.createSource(ByteBuffer.wrap(data.toByteArray()))
    val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        require(!info.isAnimated && info.mimeType in setOf("image/jpeg","image/png","image/webp","image/heif","image/heic"))
        val w = info.size.width
        val h = info.size.height
        require(w > 0 && h > 0 && w.toLong() * h <= 64_000_000)
        val edge = maxOf(w,h)
        if (edge > 1280) decoder.setTargetSize(maxOf(1, w * 1280 / edge), maxOf(1, h * 1280 / edge))
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
    }
    try {
        val out = ByteArrayOutputStream()
        require(bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out))
        require(out.size() in 1..1_500_000)
        return out.toByteArray()
    } finally { bitmap.recycle() }
}

fun DemoStore.attachPhoto(actor: DemoProfile, expected: DemoAccounts, task: DemoTask, input: InputStream): DemoAccounts {
    if (actor.childId != expected.child.id) return expected
    val jpeg = try { sanitizedPhoto(input) } catch (_: Exception) { return expected }
    return change(actor, expected) { db, s ->
        val run = s.work.open(task) ?: return@change
        if (run.state != TaskState.ACTIVE || run.mode == PhotoMode.OFF || run.drafts.size >= run.photoLimit) return@change
        db.execSQL("INSERT INTO work_photos(run,jpeg) VALUES(?,?)", arrayOf(run.id, jpeg))
    }
}

fun DemoStore.discardPhoto(actor: DemoProfile, expected: DemoAccounts, id: Long) =
    change(actor, expected) { db, s ->
        if (actor.childId == s.child.id && s.work.runs.any { run -> run.drafts.any { it.id == id } })
            db.delete("work_photos", "id=? AND submission IS NULL", arrayOf(id.toString()))
    }

fun DemoStore.photo(actor: DemoProfile, child: Long, id: Long): ByteArray? {
    if (actor != DemoProfile.PARENT && actor.childId != child) return null
    val visibility = if (actor == DemoProfile.PARENT) "AND p.submission IS NOT NULL" else ""
    return readableDatabase.rawQuery("""SELECT p.jpeg FROM work_photos p JOIN work_runs w ON w.id=p.run
        JOIN children c ON c.id=w.child WHERE p.id=? AND c.id=? AND c.active=1 $visibility""",
        arrayOf(id.toString(),child.toString())).use {
        if (it.moveToFirst() && !it.isNull(0)) it.getBlob(0) else null
    }
}
