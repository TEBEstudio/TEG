package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId

@Composable
fun LoanPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount, target: Long? = null) {
    val today = s.savings?.today ?: return
    Text(stringResource(R.string.loans), style = MaterialTheme.typography.headlineSmall)
    if (target == null) Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.loan_summary, money(s.loanLimit), money(s.creditLeft)),
                style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.loan_usage, money(s.outstanding), money(s.reservedLoans)))
            Text(stringResource(R.string.loan_available, money(s.available)))
            if (s.loanLimit == 0L) Text(stringResource(R.string.loan_disabled))
            if (actor == DemoProfile.PARENT && s.child.active) {
                LimitEditor(s.loanLimit) { limit -> update { store.loanLimit(actor, s, limit) } }
            }
            if (actor.childId != null && s.creditLeft > 0 && s.child.active) {
                Application(actor, s) { amount, purpose -> update { store.borrow(actor, s, amount, purpose) } }
            }
        }
    }

    val pending = s.pending.filter { it.isLoan && (target == null || it.id == target) }
    if (pending.isNotEmpty()) Text(stringResource(R.string.requests), style = MaterialTheme.typography.titleLarge)
    for (request in pending.asReversed()) key(request.id) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (request.kind == Kind.LOAN) {
                    Text(stringResource(R.string.loan_label, request.id, money(request.amount)),
                        style = MaterialTheme.typography.titleMedium)
                    Text(request.note)
                    if (request.terms == null) Text(stringResource(R.string.no_terms))
                    else {
                        TermsSummary(request.terms)
                        Text(stringResource(if (request.accepted) R.string.terms_accepted else R.string.terms_pending))
                        Schedule(Loan(request.id, request.amount, request.terms, today).debt(today), true)
                        if (actor.childId != null && !request.accepted) {
                            Button(onClick = { update { store.acceptTerms(actor, s, request.id) } }) {
                                Text(stringResource(R.string.accept_terms))
                            }
                        }
                    }
                    if (request.amount > MAX_BALANCE - s.minor) Text(stringResource(R.string.loan_blocked))
                    if (actor == DemoProfile.PARENT && s.child.active) {
                        TermsEditor(request) { terms -> update { store.offer(actor, s, request.id, terms) } }
                    }
                } else {
                    Text(stringResource(R.string.repayment), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.loan_label, requireNotNull(request.loanId), money(request.amount)))
                    s.repaymentSplit(request)?.let {
                        Text(stringResource(R.string.payment_review))
                        Split(it.principal, it.interest)
                    }
                }
                if (request.approvals != 0) Text(stringResource(R.string.second_pending))
                else if (request.needsBoth) Text(stringResource(R.string.needs_both))
                for (decision in listOf(Decision.APPROVE, Decision.CANCEL, Decision.REJECT)) {
                    val next = s.decide(actor, request, decision) ?: continue
                    val label = when {
                        decision == Decision.REJECT -> R.string.reject_request
                        decision == Decision.CANCEL -> R.string.cancel_request
                        request.kind == Kind.REPAYMENT -> R.string.approve_payment
                        next == Stage.POSTED -> R.string.launch_loan
                        else -> R.string.approve_loan
                    }
                    OutlinedButton(onClick = { update { store.decide(actor, s, request.id, decision) } }) {
                        Text(stringResource(label))
                    }
                }
            }
        }
    }
    if (target != null) return
    for (loan in s.loans.asReversed()) key(loan.id) {
        val signed = s.requests.single { it.id == loan.id }
        val debt = loan.debt(today)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.loan_label, loan.id, money(loan.amount)),
                    style = MaterialTheme.typography.titleLarge)
                Text(signed.note)
                Text(stringResource(R.string.loan_dates, loan.start.displayDate()))
                TermsSummary(loan.terms)
                if (debt.total == 0L) Text(stringResource(R.string.paid_off))
                else {
                    Text(stringResource(R.string.debt_total, money(debt.total)), style = MaterialTheme.typography.titleMedium)
                    Split(debt.principal, debt.interest)
                    if (debt.overdue) Text(stringResource(if (loan.terms.arrears == ArrearsPolicy.REMIND)
                        R.string.late_reminder else R.string.late), color = MaterialTheme.colorScheme.error)
                    if (debt.due > 0L) Text(stringResource(R.string.balance_due, money(debt.due)))
                    if (signed.autoSuspended) Text(stringResource(R.string.paused_auto))
                    Schedule(debt, false)
                    val held = s.pendingPayments(loan.id)
                    if (held > 0) Text(stringResource(R.string.pending_repay, money(held)))
                    if (actor != DemoProfile.SECOND && s.child.active) {
                        PaymentForm(s, actor, loan.id, debt) { amount -> update { store.repay(actor, s, loan.id, amount) } }
                    }
                }
                if (loan.payments.isNotEmpty()) {
                    Text(stringResource(R.string.payment_history), style = MaterialTheme.typography.titleMedium)
                    for (payment in loan.payments.asReversed()) {
                        if (payment.adjusts != null) Text(stringResource(R.string.correction))
                        Text(stringResource(R.string.month_item, payment.date.displayDate(), money(payment.total)))
                        if (payment.automatic) Text(stringResource(R.string.automatic))
                        Split(payment.principal, payment.interest)
                    }
                }
            }
        }
    }
    val past = s.requests.filter { it.isLoan && it.stage in listOf(Stage.CANCELLED, Stage.REJECTED) }
    if (past.isNotEmpty()) Text(stringResource(R.string.closed_requests), style = MaterialTheme.typography.titleMedium)
    for (r in past.asReversed()) {
        Text(stringResource(r.kind.label()))
        Text(stringResource(R.string.loan_label, r.loanId ?: r.id, money(r.amount)))
        Text(stringResource(if (r.stage == Stage.REJECTED) R.string.rejected else R.string.cancelled))
    }
    if (s.requests.none { it.isLoan }) Text(stringResource(R.string.loans_empty))
}

@Composable
private fun Split(principal: Long, interest: Long) {
    Text(stringResource(R.string.split_payment, money(principal), money(interest)))
}

@Composable
private fun Schedule(debt: Debt, preview: Boolean) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) {
        Text(stringResource(when {
            expanded -> R.string.close
            preview -> R.string.preview_plan
            else -> R.string.schedule
        }))
    }
    if (!expanded) return
    if (preview) Text(stringResource(R.string.loan_preview_notice))
    for (row in debt.rows) {
        HorizontalDivider()
        Text(stringResource(R.string.month_item, row.date.displayDate(), money(row.principal + row.interest)),
            style = MaterialTheme.typography.titleMedium)
        Split(row.principal, row.interest)
    }
}

private fun ArrearsPolicy.label() = when (this) {
    ArrearsPolicy.REMIND -> R.string.remind_policy
    ArrearsPolicy.MANUAL -> R.string.manual_policy
    ArrearsPolicy.AUTO -> R.string.auto_policy
}

@Composable
private fun TermsSummary(terms: LoanTerms) {
    Text(stringResource(R.string.loan_conditions, terms.months, percent(terms.bps)))
    Text(stringResource(terms.arrears.label()))
    if (terms.arrears == ArrearsPolicy.AUTO) Text(stringResource(R.string.auto_consent))
}

private fun Long.decimal() = BigDecimal.valueOf(this, 2).toPlainString()

@Composable
private fun LimitEditor(current: Long, save: (Long) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    if (!editing) {
        TextButton(onClick = { editing = true }) { Text(stringResource(R.string.limit_title)) }
        return
    }
    var input by rememberSaveable(current) { mutableStateOf(current.decimal()) }
    NumericField(input, R.string.cash_amount, true, "loan_limit") { input = it }
    Text(stringResource(R.string.limit_hint))
    val limit = if (parsePercent(input) == 0) 0L else parseMoney(input, MAX_BALANCE)
    if (limit == null) Text(stringResource(R.string.loan_limit_error))
    Row {
        Button(enabled = limit != null && limit != current, onClick = {
            save(requireNotNull(limit))
            editing = false
        }) { Text(stringResource(R.string.save)) }
        TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun Application(actor: DemoProfile, s: DemoAccounts, submit: (Long, String) -> Unit) {
    var amount by rememberSaveable(s.revision) { mutableStateOf("") }
    var purpose by rememberSaveable(s.revision) { mutableStateOf("") }
    NumericField(amount, R.string.cash_amount, true, "loan_amount") { amount = it }
    OutlinedTextField(purpose, { purpose = it }, label = { Text(stringResource(R.string.loan_purpose)) },
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("loan_purpose"))
    val value = parseMoney(amount) ?: 0L
    val valid = s.canBorrow(actor, value, purpose)
    if (amount.isNotBlank() && !valid) Text(stringResource(R.string.loan_bad_input))
    Button(enabled = valid, onClick = { submit(value, purpose) }) { Text(stringResource(R.string.loan_apply)) }
}

@Composable
private fun TermsEditor(request: Request, send: (LoanTerms) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    val old = request.terms
    if (!editing) {
        TextButton(onClick = { editing = true }) {
            Text(stringResource(if (old == null) R.string.set_terms else R.string.change_terms))
        }
        return
    }
    var months by rememberSaveable { mutableStateOf(old?.months?.toString().orEmpty()) }
    var rate by rememberSaveable { mutableStateOf(old?.bps?.toLong()?.decimal().orEmpty()) }
    var reaction by rememberSaveable { mutableStateOf(old?.arrears ?: ArrearsPolicy.MANUAL) }
    NumericField(months, R.string.loan_months, tag = "loan_months") { months = it }
    NumericField(rate, R.string.apr_input, true, "loan_rate") { rate = it }
    Text(stringResource(R.string.arrears))
    for (mode in ArrearsPolicy.values()) {
        FilterChip(selected = reaction == mode, onClick = { reaction = mode },
            label = { Text(stringResource(mode.label())) })
    }
    if (reaction == ArrearsPolicy.AUTO) Text(stringResource(R.string.auto_consent))
    val proposal = LoanTerms(months.toIntOrNull() ?: 0, parsePercent(rate) ?: -1, reaction)
    if (!proposal.valid(request.amount)) Text(stringResource(R.string.loan_bad_terms))
    Button(enabled = proposal.valid(request.amount) && proposal != old, onClick = {
        send(proposal)
        editing = false
    }) { Text(stringResource(R.string.send_terms)) }
    TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
}

@Composable
private fun PaymentForm(s: DemoAccounts, actor: DemoProfile, id: Long, debt: Debt, submit: (Long) -> Unit) {
    var input by rememberSaveable(s.revision) { mutableStateOf("") }
    NumericField(input, R.string.cash_amount, true, "loan_repay") { input = it }
    val amount = parseMoney(input) ?: 0L
    val valid = s.canPay(actor, id, amount)
    if (valid) {
        val split = requireNotNull(debt.split(amount))
        Text(stringResource(R.string.payment_review))
        Split(split.principal, split.interest)
    } else if (input.isNotEmpty()) Text(stringResource(R.string.loan_pay_error))
    Text(stringResource(R.string.repayment_hint))
    Button(enabled = valid, onClick = { submit(amount) }) { Text(stringResource(R.string.payoff)) }
}
