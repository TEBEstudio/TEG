package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

data class Level(val threshold: Int, val title: String = "")

val defaultLevels = listOf(0,10,25,50,100,200,350,500,750,1000).map { Level(it) }

fun validLevels(levels: List<Level>) = levels.firstOrNull()?.threshold == 0 &&
    levels.zipWithNext().all { (a,b) -> a.threshold < b.threshold } &&
    levels.all { it.title.isEmpty() || validText(it.title, 100) }

data class Growth(val enabled: Boolean = false, val xp: Int = 0, val levels: List<Level> = defaultLevels,
                  val notice: Boolean = false) {
    val index get() = levels.indexOfLast { it.threshold <= xp }
    val current get() = levels[index]
    val next get() = levels.getOrNull(index + 1)
}

internal fun SQLiteDatabase.addGrowth() {
    execSQL("CREATE TABLE growth(child INTEGER PRIMARY KEY,enabled INTEGER NOT NULL,notice INTEGER NOT NULL)")
    execSQL("CREATE TABLE levels(child INTEGER,threshold INTEGER,title TEXT NOT NULL,PRIMARY KEY(child,threshold))")
    execSQL("CREATE TABLE xp_awards(run INTEGER PRIMARY KEY,child INTEGER NOT NULL,recorded INTEGER NOT NULL)")
    execSQL("CREATE INDEX child_xp ON xp_awards(child)")
}

internal fun SQLiteDatabase.growth(child: Long): Growth {
    val args = arrayOf(child.toString())
    val settings = rawQuery("""SELECT enabled,notice,(SELECT count(*) FROM xp_awards WHERE child=g.child)
        FROM growth g WHERE child=?""", args).use {
        if (!it.moveToFirst()) return Growth()
        Growth(enabled = it.getInt(0) == 1, xp = it.getInt(2), notice = it.getInt(1) == 1)
    }
    val levels = buildList {
        rawQuery("SELECT threshold,title FROM levels WHERE child=? ORDER BY threshold", args).use {
            while (it.moveToNext()) add(Level(it.getInt(0), it.getString(1)))
        }
    }
    return settings.copy(levels = levels.ifEmpty { defaultLevels })
}
