package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import java.util.UUID

internal fun SQLiteDatabase.addRemovals() {
    execSQL("CREATE TABLE removed_profiles(seq INTEGER PRIMARY KEY, child INTEGER UNIQUE NOT NULL, batch TEXT UNIQUE NOT NULL)")
}

internal fun SQLiteDatabase.removalBatches() = buildList {
    rawQuery("SELECT batch FROM removed_profiles ORDER BY seq", null).use { rows ->
        while (rows.moveToNext()) add(UUID.fromString(rows.getString(0)).toString())
    }
}

internal data class RemovalPreview(
    val family: String, val child: Child, val version: Long, val hasHistory: Boolean,
    val copies: List<BackupInfo>
) {
    val ready get() = !child.active && !hasHistory
}

// DEC-039: history is stronger than a nonzero balance. Include both sides of transfers,
// zero postings, closed requests, archived goals and work that was never rewarded.
private fun SQLiteDatabase.hasHistory(id: Long) = rawQuery("""
    SELECT 1 FROM events WHERE child=?1
    UNION ALL SELECT 1 FROM requests WHERE child=?1 OR recipient=?1
    UNION ALL SELECT 1 FROM work_runs WHERE child=?1
    UNION ALL SELECT 1 FROM proposals WHERE child=?1
    UNION ALL SELECT 1 FROM goals WHERE child=?1
    UNION ALL SELECT 1 FROM periods WHERE child=?1
    UNION ALL SELECT 1 FROM savings_rates WHERE owner=?1
    UNION ALL SELECT 1 FROM xp_awards WHERE child=?1
    UNION ALL SELECT 1 FROM badges WHERE child=?1
    LIMIT 1
""", arrayOf(id.toString())).use { it.moveToFirst() }

internal fun DemoStore.removalPreview(actor: DemoProfile, id: Long, copies: List<BackupInfo>): RemovalPreview {
    require(actor == DemoProfile.PARENT)
    val db = readableDatabase
    require(db.settings() != null)
    val child = requireNotNull(children().singleOrNull { it.id == id })
    val version = db.rawQuery("SELECT version FROM children WHERE id=?",arrayOf(id.toString())).use {
        check(it.moveToFirst())
        it.getLong(0)
    }
    return RemovalPreview(db.archivePolicy().family, child, version, db.hasHistory(id), copies)
}

// Keep only the retired ID and archive generation. Never edit history or reuse the ID.
internal fun SQLiteDatabase.removeEmptyProfile(id: Long, batch: String, historicalCopy: Boolean = false) {
    require(!hasHistory(id))
    val args = arrayOf(id.toString())
    val count = delete("children", if (historicalCopy) "id=?" else "id=? AND active=0", args)
    check(count == 1 || historicalCopy)
    for (table in listOf("daily_limits","task_rates","catalog","growth","levels"))
        delete(table, "child=?", args)
    delete("notice_settings", "member=?", args)
    delete("notice_marks", "member=?", args)
    delete("rates", "owner=?", args)
    execSQL("INSERT INTO removed_profiles(child,batch) VALUES(?,?)", arrayOf(id, batch))
}
