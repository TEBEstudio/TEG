package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

internal fun SQLiteDatabase.addFinance() {
    execSQL("CREATE TABLE rates (owner INTEGER PRIMARY KEY, points INTEGER NOT NULL, minor INTEGER NOT NULL)")
    execSQL("ALTER TABLE events ADD COLUMN request INTEGER")
    execSQL("""CREATE TABLE requests (
        id INTEGER PRIMARY KEY, child INTEGER NOT NULL, kind TEXT NOT NULL, amount INTEGER NOT NULL,
        packetPoints INTEGER, packetMinor INTEGER, packets INTEGER, note TEXT NOT NULL, stage TEXT NOT NULL)""")
    // v1–3 allowed exactly one request per profile, at the old demo rate.
    execSQL("""INSERT INTO requests
        SELECT id, child, 'EXCHANGE', 100, 10, 100, 1, '',
        CASE WHEN EXISTS (SELECT 1 FROM events p WHERE p.child=e.child AND p.source LIKE 'exchange/post%')
        THEN 'POSTED' ELSE 'PENDING' END FROM events e WHERE source LIKE 'exchange/request%'""")
    execSQL("""UPDATE events SET request=(SELECT id FROM requests WHERE child=events.child)
        WHERE source LIKE 'exchange/%'""")
}

internal fun SQLiteDatabase.rate(owner: Long): Rate? =
    rawQuery("SELECT points,minor FROM rates WHERE owner=?", arrayOf(owner.toString())).use {
        if (it.moveToFirst()) Rate(it.getLong(0), it.getLong(1)) else null
    }

internal fun SQLiteDatabase.requests(childId: Long): List<Request> = buildList {
    rawQuery("""SELECT id,kind,amount,packetPoints,packetMinor,packets,note,stage,goal,needsBoth,approvals,
        loanRef,months,bps,reaction,accepted,started,automatic,autoSuspended,
        recipient,(SELECT name FROM children WHERE id=requests.recipient),(SELECT scope FROM transfer_scope),original,
        CASE WHEN stage='POSTED' THEN
            (SELECT effective FROM events WHERE request=requests.id AND child=requests.child ORDER BY id DESC LIMIT 1)
        ELSE (SELECT effective FROM events WHERE request=requests.id AND child=requests.child ORDER BY id LIMIT 1) END
        FROM requests WHERE child=? ORDER BY id""", arrayOf(childId.toString())).use { rows ->
        while (rows.moveToNext()) {
            val quote = if (rows.isNull(3)) null else Quote(Rate(rows.getLong(3), rows.getLong(4)), rows.getLong(5))
            add(Request(rows.getLong(0), Kind.valueOf(rows.getString(1)), rows.getLong(2),
                quote, rows.getString(6), Stage.valueOf(rows.getString(7)),
                if (rows.isNull(8)) null else rows.getLong(8), rows.getInt(9) == 1, rows.getInt(10),
                if (rows.isNull(11)) null else rows.getLong(11),
                if (rows.isNull(12)) null else LoanTerms(rows.getInt(12), rows.getInt(13), ArrearsPolicy.valueOf(rows.getString(14))),
                rows.getInt(15) == 1, rows.getString(16)?.let(java.time.LocalDate::parse),
                rows.getInt(17) == 1, rows.getInt(18) == 1,
                if (rows.isNull(19)) null else Recipient(rows.getLong(19), rows.getString(20), rows.getString(21)),
                if (rows.isNull(22)) null else rows.getLong(22), rows.getString(23)?.let(java.time.LocalDate::parse)))
        }
    }
}
