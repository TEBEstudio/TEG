package pl.tebestudio.teg

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** One synthetic family, one child, one exchange request at a fixed demo rate. */
class DemoStore(context: Context, database: String = "synthetic-family.db") : SQLiteOpenHelper(context, database, null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY, source TEXT UNIQUE NOT NULL, points INTEGER NOT NULL, minor INTEGER NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) =
        error("Unsupported synthetic family schema")

    fun read(): DemoAccounts = read(readableDatabase)

    private fun read(db: SQLiteDatabase): DemoAccounts {
        val states = mutableMapOf<DemoTask, TaskState>()
        val awards = mutableMapOf<DemoTask, Long>()
        val history = mutableListOf<DemoEvent>()
        var balance = 0L
        var money = 0L
        var exchange = Exchange.NONE
        db.rawQuery("SELECT source, points, minor FROM events ORDER BY id", null).use { rows ->
            while (rows.moveToNext()) {
                val source = rows.getString(0)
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
                        if (state == TaskState.APPROVED) awards[task] = points
                    }
                }
            }
        }
        return DemoAccounts(FamilySnapshot(states, awards), balance, money, exchange, history)
    }

    fun act(profile: DemoProfile, task: DemoTask?, expected: DemoAccounts): DemoAccounts {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val current = read(db)
            if (current != expected) return current
            val event = if (task != null) {
                val next = current.family.advance(profile, task)
                if (next == current.family) return current
                DemoEvent("${task.name}/${next.state(task).name}", next.points - current.family.points, 0)
            } else current.exchangeEvent(profile) ?: return current
            db.insertOrThrow("events", null, ContentValues().apply {
                put("source", event.source)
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

enum class Exchange { NONE, REQUESTED, POSTED }
data class DemoEvent(val source: String, val points: Long, val minor: Long)
data class DemoAccounts(val family: FamilySnapshot, val points: Long, val minor: Long, val exchange: Exchange, val history: List<DemoEvent>) {
    fun exchangeEvent(profile: DemoProfile): DemoEvent? = when {
        points < 10 -> null
        exchange == Exchange.NONE && profile == DemoProfile.CHILD -> DemoEvent("exchange/request", 0, 0)
        exchange == Exchange.REQUESTED && profile == DemoProfile.PARENT -> DemoEvent("exchange/post", -10, 100)
        else -> null
    }
}
