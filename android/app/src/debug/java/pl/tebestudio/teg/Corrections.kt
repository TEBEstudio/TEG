package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

internal fun SQLiteDatabase.addCorrections() {
    execSQL("ALTER TABLE requests ADD COLUMN original INTEGER")
    execSQL("CREATE INDEX correction_source ON requests(original,stage)")
}

data class LoanChange(val id: Long, val principal: Long, val interest: Long)

data class Reversal(val original: Request, val minor: Long, val points: Long, val allocation: Long,
                    val loan: LoanChange? = null) {
    fun fits(s: DemoAccounts) = minor in -s.available..(MAX_BALANCE - s.minor) &&
        points <= 1_000_000_000L - s.points &&
        (loan == null || (s.outstanding - loan.principal <= MAX_BALANCE &&
            (loan.principal <= 0L || s.debt(loan.id)?.let {
                loan.principal <= it.principal && it.total - loan.principal >= s.pendingPayments(loan.id)
            } == true))) &&
        (allocation == 0L || s.goals.any { it.id == original.goalId && !it.archived })
}

fun DemoAccounts.remaining(original: Request, except: Long? = null): Long {
    if (original.stage != Stage.POSTED || original.kind !in listOf(Kind.DEPOSIT, Kind.WITHDRAWAL,
            Kind.EXCHANGE, Kind.TRANSFER, Kind.LOAN, Kind.REPAYMENT)) return 0
    return original.amount - requests.filter { it.original == original.id && it.id != except &&
        (it.open || it.stage == Stage.POSTED) }.sumOf { it.amount }
}

fun DemoAccounts.reversal(id: Long, amount: Long, except: Long? = null): Reversal? {
    val source = requests.singleOrNull { it.id == id } ?: return null
    if (amount !in 1..remaining(source, except)) return null
    val points = if (source.kind == Kind.EXCHANGE) {
        val rate = source.quote?.rate ?: return null
        if (!rate.valid || amount % rate.minor != 0L) return null
        Math.multiplyExact(amount / rate.minor, rate.points)
    } else 0L
    val change = when (source.kind) {
        Kind.LOAN -> LoanChange(id, amount, 0)
        Kind.REPAYMENT -> {
            val contract = loans.singleOrNull { it.id == source.loanId } ?: return null
            val paid = contract.payments.single { it.requestId == id }
            val left = paid.principal + contract.payments.filter { it.adjusts == id }.sumOf { it.principal }
            val restore = minOf(left, amount)
            LoanChange(contract.id, -restore, restore - amount)
        }
        else -> null
    }
    return Reversal(source, if (source.delta > 0) -amount else amount, points,
        if (source.goalId == null) 0 else amount, change)
}

fun DemoAccounts.reversal(r: Request) = r.original?.let { reversal(it, r.amount, r.id) }
