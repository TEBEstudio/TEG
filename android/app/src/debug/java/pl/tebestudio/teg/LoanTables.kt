package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import java.time.LocalDate

internal fun SQLiteDatabase.addAutoPolicy() {
    execSQL("ALTER TABLE requests ADD COLUMN autoSuspended INTEGER NOT NULL DEFAULT 0")
}

internal fun SQLiteDatabase.addLoans() {
    execSQL("ALTER TABLE children ADD COLUMN loanLimit INTEGER NOT NULL DEFAULT 0")
    execSQL("ALTER TABLE requests ADD COLUMN loanRef INTEGER")
    execSQL("ALTER TABLE requests ADD COLUMN months INTEGER")
    execSQL("ALTER TABLE requests ADD COLUMN bps INTEGER")
    execSQL("ALTER TABLE requests ADD COLUMN reaction TEXT")
    execSQL("ALTER TABLE requests ADD COLUMN accepted INTEGER NOT NULL DEFAULT 0")
    execSQL("ALTER TABLE requests ADD COLUMN started TEXT")
    execSQL("ALTER TABLE requests ADD COLUMN automatic INTEGER NOT NULL DEFAULT 0")
    execSQL("""CREATE TABLE payments(id INTEGER PRIMARY KEY, request INTEGER NOT NULL UNIQUE, loan INTEGER NOT NULL,
        day TEXT NOT NULL, interest INTEGER NOT NULL CHECK(interest>=0),
        principal INTEGER NOT NULL CHECK(principal>=0), automatic INTEGER NOT NULL)""")
    execSQL("CREATE INDEX loan_payments ON payments(loan,id)")
}

internal fun SQLiteDatabase.addLoanCorrections() {
    execSQL("""CREATE TABLE loan_adjustments(request INTEGER PRIMARY KEY, loan INTEGER NOT NULL,
        original INTEGER NOT NULL, interest INTEGER NOT NULL, principal INTEGER NOT NULL)""")
}

internal fun SQLiteDatabase.loans(requests: List<Request>): List<Loan> =
    requests.filter { it.kind == Kind.LOAN && it.stage == Stage.POSTED }.map { request ->
        val payments = mutableListOf<Repayment>()
        val key = request.id.toString()
        rawQuery("""SELECT e.effective,p.interest,p.principal,p.automatic,p.request,NULL,e.id FROM payments p
            JOIN events e ON e.request=p.request AND e.source LIKE 'REPAYMENT/POSTED#%' WHERE p.loan=?
            UNION ALL
            SELECT e.effective,a.interest,a.principal,0,a.request,a.original,e.id FROM loan_adjustments a
            JOIN events e ON e.request=a.request AND e.source LIKE 'CORRECTION/POSTED#%' WHERE a.loan=?
            ORDER BY 7""", arrayOf(key, key)).use { rows ->
            while (rows.moveToNext()) payments += Repayment(LocalDate.parse(rows.getString(0)),
                rows.getLong(1), rows.getLong(2), rows.getInt(3) == 1, rows.getLong(4),
                if (rows.isNull(5)) null else rows.getLong(5))
        }
        Loan(request.id, request.amount, requireNotNull(request.terms), requireNotNull(request.started), payments)
    }

internal fun SQLiteDatabase.recordPayment(id: Long, loan: Long, paid: Repayment) {
    execSQL("INSERT INTO payments(request,loan,day,interest,principal,automatic) VALUES(?,?,?,?,?,?)",
        arrayOf(id, loan, paid.date.toString(), paid.interest, paid.principal, if (paid.automatic) 1 else 0))
}
