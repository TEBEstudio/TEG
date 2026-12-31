package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

// Synthetic reviewers have distinct bits. The second reviewer can only decide requests.
const val OWNER = 1
const val REVIEWER = 2
const val BOTH = OWNER or REVIEWER

data class ApprovalPolicy(val thresholds: Map<Kind, Long>, val secondEnabled: Boolean) {
    fun needsBoth(kind: Kind, amount: Long) = thresholds[kind]?.let { amount > it } ?: false
    fun bit(actor: DemoProfile) = when {
        actor == DemoProfile.PARENT -> OWNER
        actor == DemoProfile.SECOND && secondEnabled -> REVIEWER
        else -> 0
    }
}

internal fun SQLiteDatabase.addApprovals() {
    execSQL("CREATE TABLE thresholds(kind TEXT PRIMARY KEY, minor INTEGER NOT NULL)")
    execSQL("CREATE TABLE reviewer(enabled INTEGER NOT NULL)")
    execSQL("INSERT INTO reviewer VALUES(0)")
    execSQL("ALTER TABLE requests ADD COLUMN needsBoth INTEGER NOT NULL DEFAULT 0")
    execSQL("ALTER TABLE requests ADD COLUMN approvals INTEGER NOT NULL DEFAULT 0")
    execSQL("UPDATE requests SET approvals=1 WHERE stage IN ('AWAITING_HANDOVER','POSTED')")
    execSQL("ALTER TABLE events ADD COLUMN reviewer INTEGER NOT NULL DEFAULT 0")
}

internal fun SQLiteDatabase.approvalPolicy(): ApprovalPolicy {
    val thresholds = mutableMapOf<Kind, Long>()
    rawQuery("SELECT kind,minor FROM thresholds", null).use {
        while (it.moveToNext()) thresholds[Kind.valueOf(it.getString(0))] = it.getLong(1)
    }
    val enabled = rawQuery("SELECT enabled FROM reviewer", null).use { it.moveToFirst(); it.getInt(0) == 1 }
    return ApprovalPolicy(thresholds, enabled)
}

// Tightening also applies before a physical handover. Relaxing never clears a latched requirement.
internal fun SQLiteDatabase.recheckHandover() {
    execSQL("""UPDATE requests SET stage='PENDING' WHERE stage='AWAITING_HANDOVER'
        AND (approvals=0 OR (needsBoth=1 AND approvals<>3))""")
}
