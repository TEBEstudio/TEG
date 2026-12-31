package pl.tebestudio.teg

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DemoStore(context: Context, database: String = "synthetic-family.db") : SQLiteOpenHelper(context, database, null, 3) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE events (id INTEGER PRIMARY KEY, source TEXT UNIQUE NOT NULL, points INTEGER NOT NULL, minor INTEGER NOT NULL)")
        extendSchema(db)
        addProfiles(db)
    }

    private fun extendSchema(db: SQLiteDatabase) {
        db.execSQL("ALTER TABLE events ADD COLUMN note TEXT NOT NULL DEFAULT ''")
        db.execSQL("CREATE TABLE catalog (task TEXT PRIMARY KEY, title TEXT NOT NULL, reward INTEGER NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) extendSchema(db)
        if (oldVersion < 3) addProfiles(db)
    }

    private fun addProfiles(db: SQLiteDatabase) {
        db.execSQL("ALTER TABLE events ADD COLUMN child INTEGER NOT NULL DEFAULT 1")
        db.execSQL("CREATE INDEX child_events ON events(child,id)")
        db.execSQL("CREATE TABLE children(id INTEGER PRIMARY KEY, name TEXT NOT NULL, year INTEGER, avatar TEXT, active INTEGER NOT NULL, version INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("INSERT INTO children(id,name,active) VALUES(1,'',1)")
        db.execSQL("ALTER TABLE catalog RENAME TO old_catalog")
        db.execSQL("CREATE TABLE catalog(child INTEGER NOT NULL, task TEXT NOT NULL, title TEXT NOT NULL, reward INTEGER NOT NULL, PRIMARY KEY(child,task))")
        db.execSQL("INSERT INTO catalog SELECT 1,task,title,reward FROM old_catalog")
        db.execSQL("DROP TABLE old_catalog")
    }

    private fun children(db: SQLiteDatabase) = buildList {
        db.rawQuery("SELECT id,name,year,avatar,active FROM children ORDER BY id", null).use { rows ->
            while (rows.moveToNext()) add(Child(rows.getLong(0), rows.getString(1),
                if (rows.isNull(2)) null else rows.getInt(2), rows.getString(3), rows.getInt(4) == 1))
        }
    }

    fun children() = children(readableDatabase)

    private inline fun <T> transaction(block: (SQLiteDatabase) -> T): T {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val result = block(db)
            db.setTransactionSuccessful()
            return result
        } finally { db.endTransaction() }
    }

    fun saveChild(actor: DemoProfile, expected: List<Child>, child: Child): Boolean = transaction { db ->
        val current = children(db)
        if (actor != DemoProfile.PARENT || expected != current) return@transaction false
        val old = current.find { it.id == child.id }
        if (old == null && (child.id != 0L || current.size >= 10)) return@transaction false
        if (!validText(child.name, 100) && !(old?.name == "" && child.name == "")) return@transaction false
        if (child.year != null && child.year !in 1000..java.time.Year.now().value) return@transaction false
        if (child.avatar != null && child.avatar !in avatars) return@transaction false
        val values = ContentValues().apply {
            put("name", normalized(child.name))
            put("year", child.year)
            put("avatar", child.avatar)
            put("active", child.active)
        }
        if (old == null) db.insertOrThrow("children", null, values)
        else {
            db.update("children", values, "id=?", arrayOf(child.id.toString()))
            db.execSQL("UPDATE children SET version=version+1 WHERE id=?", arrayOf(child.id))
        }
        true
    }

    fun read(childId: Long = 1): DemoAccounts = transaction { read(it, childId) }

    private fun read(db: SQLiteDatabase, childId: Long): DemoAccounts {
        val args = arrayOf(childId.toString())
        val child = children(db).single { it.id == childId }
        val version = db.rawQuery("SELECT version FROM children WHERE id=?", args).use { it.moveToFirst(); it.getLong(0) }
        val catalog = mutableMapOf<DemoTask, CatalogItem>()
        db.rawQuery("SELECT task,title,reward FROM catalog WHERE child=?", args).use { rows ->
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
        db.rawQuery("SELECT source, points, minor, note, id FROM events WHERE child=? ORDER BY id", args).use { rows ->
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
        return DemoAccounts(FamilySnapshot(states, awards), balance, money, exchange, history, catalog, notes, revision, child, version)
    }

    fun edit(profile: DemoProfile, task: DemoTask, item: CatalogItem, expected: DemoAccounts = read()): DemoAccounts = transaction { db ->
        val current = read(db, expected.child.id)
        if (profile != DemoProfile.PARENT || current != expected || !current.child.active ||
            current.family.state(task) != TaskState.AVAILABLE || item.reward !in 0L..1_000_000L ||
            !validText(item.title, 100)) return@transaction current
        db.replaceOrThrow("catalog", null, ContentValues().apply {
            put("child", current.child.id)
            put("task", task.name)
            put("title", normalized(item.title))
            put("reward", item.reward)
        })
        read(db, current.child.id)
    }

    fun act(profile: DemoProfile, task: DemoTask?, expected: DemoAccounts, review: Review = Review.APPROVE, note: String = ""): DemoAccounts =
        transaction { db ->
            val current = read(db, expected.child.id)
            if (current != expected || !current.child.active || (profile.childId != null && profile.childId != current.child.id)) return@transaction current
            val event = if (task != null) {
                if (review != Review.APPROVE && (profile != DemoProfile.PARENT || current.family.state(task) != TaskState.SUBMITTED || !validText(note, 1000))) return@transaction current
                val next = current.family.advance(profile, task, review, current.catalog[task]?.reward ?: task.points)
                if (next == current.family) return@transaction current
                DemoEvent("${task.name}/${next.state(task).name}", next.points - current.family.points, 0)
            } else current.exchangeEvent(profile) ?: return@transaction current
            db.insertOrThrow("events", null, ContentValues().apply {
                put("child", current.child.id)
                put("source", event.source + "#" + current.child.id + ":" + current.revision)
                put("note", note.trim())
                put("points", event.points)
                put("minor", event.minor)
            })
            read(db, current.child.id)
        }
}

data class CatalogItem(val title: String, val reward: Long)
enum class Exchange { NONE, REQUESTED, POSTED }
data class DemoEvent(val source: String, val points: Long, val minor: Long)
data class DemoAccounts(val family: FamilySnapshot, val points: Long, val minor: Long, val exchange: Exchange, val history: List<DemoEvent>, val catalog: Map<DemoTask, CatalogItem>, val notes: Map<DemoTask,String>, val revision: Long, val child: Child, val version: Long) {
    fun exchangeEvent(profile: DemoProfile): DemoEvent? = when {
        points < 10 -> null
        exchange == Exchange.NONE && profile.childId == child.id -> DemoEvent("exchange/request", 0, 0)
        exchange == Exchange.REQUESTED && profile == DemoProfile.PARENT -> DemoEvent("exchange/post", -10, 100)
        else -> null
    }
}
