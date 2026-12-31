package pl.tebestudio.teg

val Request.isLoan get() = kind == Kind.LOAN || kind == Kind.REPAYMENT

val DemoAccounts.reservedLoans: Long get() = pending.filter { it.kind == Kind.LOAN }.sumOf { it.amount }
val DemoAccounts.outstanding: Long get() = loans.sumOf { loan ->
    loan.amount - loan.payments.sumOf { it.principal }
}
val DemoAccounts.creditLeft: Long get() = (loanLimit - outstanding - reservedLoans).coerceAtLeast(0)

fun DemoAccounts.canBorrow(actor: DemoProfile, amount: Long, purpose: String): Boolean =
    savings != null && savings.blocked == null && accepts(actor) && actor.childId == child.id &&
        validText(purpose, 1000) && amount in 1..MAX_OPERATION &&
        PeriodMath.loanAllowed(loanLimit, outstanding, reservedLoans, amount)

fun DemoAccounts.debt(id: Long): Debt? {
    val plan = savings ?: return null
    if (plan.blocked != null) return null
    return loans.find { it.id == id }?.debt(plan.today)
}

fun DemoAccounts.pendingPayments(id: Long) =
    pending.filter { it.kind == Kind.REPAYMENT && it.loanId == id }.sumOf { it.amount }

fun DemoAccounts.canPay(actor: DemoProfile, id: Long, amount: Long): Boolean {
    if (!accepts(actor) || actor == DemoProfile.SECOND || amount !in 1..MAX_OPERATION || amount > available) return false
    val current = debt(id) ?: return false
    return amount <= current.total - pendingPayments(id)
}

fun DemoAccounts.repaymentSplit(request: Request): Repayment? {
    val id = request.loanId ?: return null
    if (request.kind != Kind.REPAYMENT || request !in pending || available < 0) return null
    return debt(id)?.split(request.amount)
}
