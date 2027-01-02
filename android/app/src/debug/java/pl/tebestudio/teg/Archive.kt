package pl.tebestudio.teg

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val MAX_BYTES = 8 * 1024 * 1024
private const val FORMAT = 1

private fun SQLiteDatabase.tables() = buildList {
    rawQuery("""SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'
        AND name NOT IN ('android_metadata','device_receipts') ORDER BY name""", null).use {
        while (it.moveToNext()) add(it.getString(0))
    }
}

internal fun SQLiteDatabase.columns(table: String) = buildList {
    rawQuery("PRAGMA table_info($table)", null).use {
        while (it.moveToNext()) add(it.getString(1))
    }
}.sorted()

private class BoundedBytes : ByteArrayOutputStream() {
    override fun write(b: ByteArray, off: Int, len: Int) {
        require(size() + len <= MAX_BYTES)
        super.write(b, off, len)
    }
    override fun write(b: Int) {
        require(size() < MAX_BYTES)
        super.write(b)
    }
}

// Columns and table names come only from the installed schema. Image bytes and drafts stay on the device.
internal fun SQLiteDatabase.archiveTables(schema: Int) = tables().filterNot {
    (schema == 22 && it in setOf("notice_marks","notice_settings")) || (schema < 24 && it == "removed_profiles")
}

internal fun SQLiteDatabase.snapshot(schema: Int = version): ByteArray {
    val bytes = BoundedBytes()
    JsonWriter(bytes.writer(Charsets.UTF_8)).use { json ->
        json.beginObject().name("format").value(FORMAT.toLong()).name("schema").value(schema.toLong())
            .name("photosIncluded").value(false).name("tables").beginObject()
        for (table in archiveTables(schema)) {
            val projection = columns(table).joinToString { if (it == "jpeg") "NULL" else it }
            val filter = if (table == "work_photos") "WHERE submission IS NOT NULL" else ""
            json.name(table).beginArray()
            rawQuery("SELECT $projection FROM $table $filter ORDER BY rowid", null).use { rows ->
                while (rows.moveToNext()) {
                    json.beginArray()
                    for (i in 0 until rows.columnCount) when (rows.getType(i)) {
                        Cursor.FIELD_TYPE_NULL -> json.nullValue()
                        Cursor.FIELD_TYPE_INTEGER -> json.value(rows.getLong(i))
                        Cursor.FIELD_TYPE_STRING -> json.value(rows.getString(i))
                        else -> error("type")
                    }
                    json.endArray()
                }
            }
            json.endArray()
        }
        json.endObject().endObject()
    }
    return bytes.toByteArray()
}

internal fun DemoStore.archiveData(actor: DemoProfile): ByteArray {
    require(actor == DemoProfile.PARENT)
    return transaction { db ->
        require(db.settings() != null)
        db.snapshot()
    }
}

internal fun DemoStore.restoreData(actor: DemoProfile, data: ByteArray, family: String) =
    installRecords(actor,data,family,null)

// For an online refresh the caller must supply the exact last acknowledged local state.
// Check it again inside the write transaction, retaining the existing ledger rows.
internal fun DemoStore.installRecords(actor: DemoProfile, data: ByteArray, family: String, expected: ByteArray?) {
    require(actor == DemoProfile.PARENT && data.size <= MAX_BYTES)
    transaction { db ->
        if (expected == null) require(db.settings() == null && children().isEmpty())
        else {
            require(db.archivePolicy().family == family && db.snapshot().contentEquals(expected))
            require(db.rawQuery("SELECT 1 FROM work_photos WHERE jpeg IS NOT NULL OR submission IS NULL LIMIT 1",null)
                .use { !it.moveToFirst() })
        }
        val sourceSchema = JsonReader(data.inputStream().reader(Charsets.UTF_8)).use { json ->
            json.beginObject()
            require(json.nextName() == "format" && json.nextInt() == FORMAT)
            require(json.nextName() == "schema")
            val schema = json.nextInt()
            require(schema in 22..db.version)
            require(json.nextName() == "photosIncluded" && !json.nextBoolean())
            require(json.nextName() == "tables")
            json.beginObject()
            for (table in db.archiveTables(schema)) {
                require(json.nextName() == table)
                val columns = db.columns(table)
                var keep = 0
                if (table == "events" && expected != null) {
                    keep = db.rawQuery("SELECT count(*) FROM events",null).use { it.moveToFirst(); it.getInt(0) }
                } else db.delete(table, null, null)
                val sql = "INSERT INTO $table(${columns.joinToString()}) VALUES(${columns.joinToString { "?" }})"
                db.compileStatement(sql).use { stmt ->
                    json.beginArray()
                    while (json.hasNext()) {
                        json.beginArray()
                        for (i in 1..columns.size) when (json.peek()) {
                            JsonToken.NULL -> { json.nextNull(); stmt.bindNull(i) }
                            JsonToken.STRING -> stmt.bindString(i, json.nextString())
                            JsonToken.NUMBER -> stmt.bindLong(i, json.nextLong())
                            else -> error("type")
                        }
                        json.endArray()
                        if (keep > 0) keep-- else stmt.executeInsert()
                    }
                    json.endArray()
                }
            }
            json.endObject()
            json.endObject()
            require(json.peek() == JsonToken.END_DOCUMENT)
            schema
        }
        require(db.archivePolicy().family == family && db.settings()?.valid == true)
        require(db.isDatabaseIntegrityOk && db.snapshot(sourceSchema).contentEquals(data))
    }
}

internal data class ArchivePolicy(val family: String, val megabytes: Int)

internal fun SQLiteDatabase.addArchivePolicy() {
    execSQL("""CREATE TABLE archive_policy(family TEXT PRIMARY KEY, megabytes INTEGER NOT NULL CHECK(megabytes>0))""")
    execSQL("INSERT INTO archive_policy VALUES(?,250)", arrayOf(java.util.UUID.randomUUID().toString()))
}

internal fun SQLiteDatabase.archivePolicy() = rawQuery("SELECT family,megabytes FROM archive_policy", null).use {
    check(it.moveToFirst())
    ArchivePolicy(java.util.UUID.fromString(it.getString(0)).toString(), it.getInt(1))
}

internal fun DemoStore.archiveLimit(actor: DemoProfile, megabytes: Int) {
    require(actor == DemoProfile.PARENT && megabytes > 0)
    writableDatabase.execSQL("UPDATE archive_policy SET megabytes=?", arrayOf(megabytes))
}

internal class ArchiveCodec(private val key: SecretKey, private val family: String) {
    private val aad = "TEG-$FORMAT-$family".toByteArray()

    fun seal(data: ByteArray): ByteArray {
        require(data.size <= MAX_BYTES)
        val zip = BoundedBytes()
        ZipOutputStream(zip).use {
            it.putNextEntry(ZipEntry("family.json"))
            it.write(data)
            it.closeEntry()
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        require(cipher.iv.size == 12)
        cipher.updateAAD(aad)
        return cipher.iv + cipher.doFinal(zip.toByteArray())
    }

    fun open(bytes: ByteArray): ByteArray {
        require(bytes.size in 29..(MAX_BYTES + 28))
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, bytes, 0, 12))
        cipher.updateAAD(aad)
        val zip = cipher.doFinal(bytes, 12, bytes.size - 12)
        val data = BoundedBytes()
        ZipInputStream(ByteArrayInputStream(zip)).use {
            require(it.nextEntry?.name == "family.json")
            it.copyTo(data)
            require(it.nextEntry == null)
        }
        return data.toByteArray()
    }
}
