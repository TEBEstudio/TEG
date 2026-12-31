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

internal fun SQLiteDatabase.loans(requests: List<Request>): List<Loan> =
    requests.filter { it.kind == Kind.LOAN && it.stage == Stage.POSTED }.map { request ->
        val payments = mutableListOf<Repayment>()
        rawQuery("""SELECT day,interest,principal,automatic FROM payments
            WHERE loan=? ORDER BY id""", arrayOf(request.id.toString())).use { rows ->
            while (rows.moveToNext()) payments += Repayment(LocalDate.parse(rows.getString(0)),
                rows.getLong(1), rows.getLong(2), rows.getInt(3) == 1)
        }
        Loan(request.id, request.amount, requireNotNull(request.terms), requireNotNull(request.started), payments)
    }

internal fun SQLiteDatabase.recordPayment(id: Long, loan: Long, paid: Repayment) {
    execSQL("INSERT INTO payments(request,loan,day,interest,principal,automatic) VALUES(?,?,?,?,?,?)",
        arrayOf(id, loan, paid.date.toString(), paid.interest, paid.principal, if (paid.automatic) 1 else 0))
}
