package pl.tebestudio.teg

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** One synthetic family, one child, one exchange request at a fixed demo rate. */
class DemoStore(context: Context, database: String = "synthetic-family.db") : SQLiteOpenHelper(context, database, null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY, source TEXT UNIQUE NOT NULL, points INTEGER NOT NULL, minor INTEGER NOT NULL)")
        extendSchema(db)
    }

    private fun extendSchema(db: SQLiteDatabase) {
        db.execSQL("ALTER TABLE events ADD COLUMN note TEXT NOT NULL DEFAULT ''")
        db.execSQL("CREATE TABLE catalog (task TEXT PRIMARY KEY, title TEXT NOT NULL, reward INTEGER NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) extendSchema(db)
    }

    fun read(): DemoAccounts = read(readableDatabase)

    private fun read(db: SQLiteDatabase): DemoAccounts {
        val catalog = mutableMapOf<DemoTask, CatalogItem>()
        db.rawQuery("SELECT task,title,reward FROM catalog", null).use { rows ->
            while (rows.moveToNext()) catalog[DemoTask.valueOf(rows.getString(0))] = CatalogItem(rows.getString(1), rows.getLong(2))
        }
        val notes = mutableMapOf<DemoTask, String>()
        var revision = 0L
        val states = mutableMapOf<DemoTask, TaskState>()
        val awards = mutableMapOf<DemoTask, Long>()
        val history = mutableListOf<DemoEvent>()
        var balance = 0L
        var money = 0L
        var exchange = Exchange.NONE
        db.rawQuery("SELECT source, points, minor, note, id FROM events ORDER BY id", null).use { rows ->
            while (rows.moveToNext()) {
                revision = rows.getLong(4)
                val source = rows.getString(0).substringBefore("#")
                val points = rows.getLong(1)
                if (points != 0L || rows.getLong(2) != 0L) {
                    history += DemoEvent(source, points, rows.getLong(2))
                }
                balance = Math.addExact(balance, points)
                money = Math.addExact(money, rows.getLong(2))
                when (source) {
                    "exchange/request" -> exchange = Exchange.REQUESTED
                    "exchange/post" -> exchange = Exchange.POSTED
                    else -> {
                        val (key, step) = source.split("/")
                        val task = DemoTask.valueOf(key)
                        val state = TaskState.valueOf(step)
                        states[task] = state
                        if (rows.getString(3).isNotBlank()) notes[task] = rows.getString(3)
                        if (state == TaskState.APPROVED) awards[task] = points
                    }
                }
            }
        }
        return DemoAccounts(FamilySnapshot(states, awards), balance, money, exchange, history, catalog, notes, revision)
    }

    fun edit(profile: DemoProfile, task: DemoTask, item: CatalogItem): DemoAccounts {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val current = read(db)
            if (profile != DemoProfile.PARENT || current.family.state(task) != TaskState.AVAILABLE ||
                item.reward !in 0L..1_000_000L || !validText(item.title, 100)) return current
            db.replaceOrThrow("catalog", null, ContentValues().apply {
                put("task", task.name)
                put("title", java.text.Normalizer.normalize(item.title.trim(), java.text.Normalizer.Form.NFC))
                put("reward", item.reward)
            })
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        return read()
    }

    fun act(profile: DemoProfile, task: DemoTask?, expected: DemoAccounts, review: Review = Review.APPROVE, note: String = ""): DemoAccounts {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val current = read(db)
            if (current != expected) return current
            val event = if (task != null) {
                if (review != Review.APPROVE && (profile != DemoProfile.PARENT || current.family.state(task) != TaskState.SUBMITTED || !validText(note, 1000))) return current
                val next = current.family.advance(profile, task, review, current.catalog[task]?.reward ?: task.points)
                if (next == current.family) return current
                DemoEvent("${task.name}/${next.state(task).name}", next.points - current.family.points, 0)
            } else current.exchangeEvent(profile) ?: return current
            db.insertOrThrow("events", null, ContentValues().apply {
                put("source", event.source + "#" + current.revision)
                put("note", note.trim())
                put("points", event.points)
                put("minor", event.minor)
            })
            val result = read(db)
            db.setTransactionSuccessful()
            return result
        } finally {
            db.endTransaction()
        }
    }
}

data class CatalogItem(val title: String, val reward: Long)
enum class Exchange { NONE, REQUESTED, POSTED }
data class DemoEvent(val source: String, val points: Long, val minor: Long)
data class DemoAccounts(val family: FamilySnapshot, val points: Long, val minor: Long, val exchange: Exchange, val history: List<DemoEvent>, val catalog: Map<DemoTask, CatalogItem>, val notes: Map<DemoTask,String>, val revision: Long) {
    fun exchangeEvent(profile: DemoProfile): DemoEvent? = when {
        points < 10 -> null
        exchange == Exchange.NONE && profile == DemoProfile.CHILD -> DemoEvent("exchange/request", 0, 0)
        exchange == Exchange.REQUESTED && profile == DemoProfile.PARENT -> DemoEvent("exchange/post", -10, 100)
        else -> null
    }
}
