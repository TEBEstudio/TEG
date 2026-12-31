package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

data class Goal(
    val id: Long, val name: String, val target: Long, val separate: Boolean,
    val allocated: Long = 0, val archived: Boolean = false
) {
    fun progress(account: DemoAccounts) = if (separate) allocated else account.minor

    fun free(account: DemoAccounts): Long = allocated - account.pending
        .filter { it.goalId == id && it.kind == Kind.WITHDRAWAL }.sumOf { it.amount }

    fun canArchive(account: DemoAccounts) = !archived && allocated == 0L && account.pending.none { it.goalId == id }
}

internal fun SQLiteDatabase.addGoals() {
    execSQL("""CREATE TABLE goals(id INTEGER PRIMARY KEY, child INTEGER NOT NULL, name TEXT NOT NULL,
        target INTEGER NOT NULL, separate INTEGER NOT NULL, allocated INTEGER NOT NULL DEFAULT 0,
        archived INTEGER NOT NULL DEFAULT 0, CHECK(allocated >= 0))""")
    execSQL("ALTER TABLE requests ADD COLUMN goal INTEGER")
    execSQL("ALTER TABLE events ADD COLUMN goal INTEGER")
    execSQL("ALTER TABLE events ADD COLUMN allocation INTEGER NOT NULL DEFAULT 0")
}

internal fun SQLiteDatabase.goals(childId: Long): List<Goal> = buildList {
    rawQuery("SELECT id,name,target,separate,allocated,archived FROM goals WHERE child=? ORDER BY id",
        arrayOf(childId.toString())).use { rows ->
        while (rows.moveToNext()) add(Goal(rows.getLong(0), rows.getString(1), rows.getLong(2),
            rows.getInt(3) == 1, rows.getLong(4), rows.getInt(5) == 1))
    }
}
