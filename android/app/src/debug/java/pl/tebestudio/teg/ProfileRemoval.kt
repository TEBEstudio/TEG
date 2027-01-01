package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

// A closed ledger identity never becomes a selectable profile or a reusable child ID.
internal fun SQLiteDatabase.addRemovals() {
    execSQL("CREATE TABLE removed_profiles(seq INTEGER PRIMARY KEY, child INTEGER UNIQUE NOT NULL, batch TEXT UNIQUE NOT NULL)")
}

internal fun SQLiteDatabase.removalBatches() = buildList {
    rawQuery("SELECT batch FROM removed_profiles ORDER BY rowid", null).use { rows ->
        while (rows.moveToNext()) add(java.util.UUID.fromString(rows.getString(0)).toString())
    }
}

internal data class RemovalPreview(
    val family: String, val child: Child, val version: Long, val revision: Long,
    val points: Long, val minor: Long, val debt: Long, val pending: Int, val photos: Int,
    val copies: List<BackupInfo>
) {
    val ready get() = !child.active && points == 0L && minor == 0L && debt == 0L && pending == 0
}

internal fun DemoStore.removalPreview(actor: DemoProfile, id: Long, copies: List<BackupInfo>): RemovalPreview {
    require(actor == DemoProfile.PARENT && children().any { it.id == id })
    val db = readableDatabase
    require(db.settings() != null)
    val state = inspectRestored(id)
    fun count(sql: String) = db.rawQuery(sql, arrayOf(id.toString())).use {
        check(it.moveToFirst())
        it.getInt(0)
    }
    val incoming = count("SELECT count(*) FROM requests WHERE recipient=? AND stage IN ('PENDING','AWAITING_HANDOVER')")
    val photos = count("SELECT count(*) FROM work_photos WHERE jpeg IS NOT NULL AND run IN (SELECT id FROM work_runs WHERE child=?)")
    val savings = requireNotNull(state.savings)
    val opened = db.rawQuery("SELECT opened FROM children WHERE id=?",arrayOf(id.toString())).use {
        check(it.moveToFirst())
        java.time.LocalDate.parse(it.getString(0))
    }
    val lastDue = java.time.YearMonth.from(savings.today).minusMonths(1)
    val unsettled = savings.blocked != null || (java.time.YearMonth.from(opened) <= lastDue &&
        savings.periods.none { it.month == lastDue })
    val pending = (if (unsettled) 1 else 0) + incoming + state.pending.size + state.goals.count { !it.archived || it.allocated != 0L } +
        state.work.runs.count { it.state.open } + state.work.proposals.count { it.pending }
    val debt = state.loans.sumOf { it.debt(savings.today).total }
    return RemovalPreview(db.archivePolicy().family, state.child, state.version, state.revision,
        state.points, state.minor, debt, pending, photos, copies)
}

// Called inside the same transaction as the repeated eligibility check and backup verification.
internal fun SQLiteDatabase.closeProfile(plan: RemovalPreview) {
    require(plan.ready)
    val id = plan.child.id
    val args = arrayOf(id.toString())
    execSQL("INSERT INTO removed_profiles(child,batch) VALUES(?,?)",
        arrayOf(id, java.util.UUID.randomUUID().toString()))
    execSQL("""UPDATE children SET name='',year=NULL,avatar=NULL,active=0,version=version+1,
        loanLimit=0,canSend=0,badges=0 WHERE id=?""", arrayOf(id))
    delete("work_photos", "run IN (SELECT id FROM work_runs WHERE child=?)", args)
    delete("notice_settings", "member=?", args)
    delete("notice_marks", "member=?", args)
    delete("daily_limits", "child=?", args)
    delete("task_rates", "child=?", args)
    delete("rates", "owner=?", args)
    // Keep posted entries and their immutable references, including transfers and task comments.
}
