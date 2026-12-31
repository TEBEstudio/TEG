package pl.tebestudio.teg

import java.math.BigInteger
import java.time.LocalDate

enum class ArrearsPolicy { REMIND, MANUAL, AUTO }

data class LoanTerms(val months: Int, val bps: Int, val arrears: ArrearsPolicy) {
    fun valid(amount: Long) = amount in 1..MAX_OPERATION && months in 1..36 &&
        months.toLong() <= amount && bps in 0..10_000
}

data class Repayment(
    val date: LocalDate, val interest: Long, val principal: Long, val automatic: Boolean = false,
    val requestId: Long? = null, val adjusts: Long? = null
) {
    val total get() = Math.addExact(interest, principal)
}

data class LoanRow(val date: LocalDate, val principal: Long, val interest: Long)

data class Debt(
    val principal: Long, val interest: Long, val rows: List<LoanRow>, val today: LocalDate
) {
    val total get() = Math.addExact(principal, interest)
    val overdue get() = rows.any { it.date < today }
    val due get() = rows.filter { it.date <= today }.sumOf { it.principal + it.interest }
    fun split(amount: Long, automatic: Boolean = false): Repayment? {
        if (amount !in 1..MAX_OPERATION || amount > total) return null
        val paid = PeriodMath.payment(amount, principal, interest)
        return Repayment(today, paid.interest, paid.principal, automatic)
    }
}

data class Loan(
    val id: Long, val amount: Long, val terms: LoanTerms, val start: LocalDate,
    val payments: List<Repayment> = emptyList()
) {
    // Rebuild from immutable postings. Only payments change the interest base.
    fun debt(today: LocalDate): Debt {
        require(terms.valid(amount) && today >= start)
        val dates = PeriodMath.schedule(amount, terms.months, start)
        val parts = dates.map { it.principal }.toLongArray()
        val charges = LongArray(parts.size)
        // Keep the original allocation of each payment. A reversal restores only
        // those exact instalments, starting with the last amount applied.
        val applied = mutableMapOf<Long, MutableList<Pair<Int, Long>>>()
        var principal = amount
        var carry = BigInteger.ZERO
        var cursor = start

        fun accrue(until: LocalDate) {
            require(until >= cursor)
            while (cursor < until && principal > 0) {
                val index = dates.indices.firstOrNull { dates[it].due > cursor && parts[it] > 0 }
                    ?: parts.indexOfLast { it > 0 }
                val end = if (dates[index].due > cursor) minOf(until, dates[index].due) else until
                val exact = PeriodMath.loanAccrual(principal, terms.bps, cursor, end)
                val settled = PeriodMath.settle(exact, carry)
                carry = settled.carry
                charges[index] = Math.addExact(charges[index], settled.minor)
                cursor = end
            }
            cursor = until
        }

        for (paid in payments) {
            require(paid.date <= today && kotlin.math.abs(paid.total) in 1..MAX_OPERATION)
            accrue(paid.date)
            if (paid.adjusts != null && paid.adjusts != id) {
                val slices = applied.getValue(paid.adjusts)
                var restore = -paid.total
                var restoredPrincipal = 0L
                while (restore > 0) {
                    val (key, available) = slices.removeAt(slices.lastIndex)
                    val take = minOf(available, restore)
                    if (key >= 0) {
                        parts[key] += take
                        restoredPrincipal += take
                    } else charges[-1 - key] += take
                    if (take < available) slices += key to (available - take)
                    restore -= take
                }
                check(restoredPrincipal == -paid.principal)
                principal += restoredPrincipal
                continue
            }
            if (paid.adjusts == null) {
                val split = PeriodMath.payment(paid.total, principal, charges.sum())
                check(split.principal == paid.principal && split.interest == paid.interest)
            } else check(paid.principal in 1..principal && paid.interest == 0L)
            val slices = mutableListOf<Pair<Int, Long>>()
            paid.requestId?.let { applied[it] = slices }
            var fees = paid.interest
            for (i in charges.indices) {
                val take = minOf(fees, charges[i])
                if (take > 0) slices += (-1 - i) to take
                charges[i] -= take
                fees -= take
            }
            // Clear arrears oldest first. Prepayment removes the tail, preserving nearer parts.
            var capital = paid.principal
            fun consume(i: Int) {
                val take = minOf(capital, parts[i])
                if (take > 0) slices += i to take
                parts[i] -= take
                capital -= take
            }
            for (i in parts.indices) if (dates[i].due <= paid.date) consume(i)
            for (i in parts.indices.reversed()) if (dates[i].due > paid.date) consume(i)
            principal -= paid.principal
            if (principal == 0L) carry = BigInteger.ZERO
        }

        accrue(today)
        val currentPrincipal = principal
        val currentInterest = charges.sum()
        // A payment today must cover all accrued interest before any past-due principal.
        val dueIndex = parts.indices.lastOrNull { dates[it].due <= today && parts[it] > 0 }
        if (dueIndex != null) {
            for (i in dueIndex + 1..parts.lastIndex) {
                charges[dueIndex] += charges[i]
                charges[i] = 0
            }
        }
        // Project future interest assuming the past-due principal is settled today.
        val rows = buildList {
            for (i in parts.indices) {
                if (parts[i] == 0L && charges[i] == 0L) continue
                if (dates[i].due > today) accrue(dates[i].due)
                add(LoanRow(dates[i].due, parts[i], charges[i]))
                principal -= parts[i]
            }
        }
        return Debt(currentPrincipal, currentInterest, rows, today)
    }
}
