package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency

val LocalCurrency = staticCompositionLocalOf { "PLN" }

@Composable
fun money(minor: Long): String {
    val code = LocalCurrency.current
    val formatter = remember(code, java.util.Locale.getDefault()) {
        NumberFormat.getCurrencyInstance().apply {
            currency = Currency.getInstance(code)
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }
    return formatter.format(BigDecimal.valueOf(minor, 2))
}

@Composable
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun NumericField(value: String, label: Int, decimal: Boolean = false,
                 tag: String? = if (label == R.string.apr_input) "savings_rate" else null,
                 change: (String) -> Unit) {
    val field = if (tag != null) Modifier.semantics { testTagsAsResourceId = true }
        .testTag(tag) else Modifier
    OutlinedTextField(value, change, modifier = field, singleLine = true, label = {
        Text(if (label in listOf(R.string.packet_money, R.string.cash_amount, R.string.target))
            stringResource(label, LocalCurrency.current) else stringResource(label))
    },
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number))
}

@Composable
private fun RateEditor(rate: Rate?, individual: Boolean, save: (Rate?) -> Unit) {
    var edit by rememberSaveable(rate) { mutableStateOf(false) }
    val title = stringResource(if (individual) R.string.child_rate else R.string.family_rate)
    if (!edit) {
        TextButton(onClick = { edit = true }) { Text(title) }
        return
    }
    Text(title, style = MaterialTheme.typography.titleMedium)
    var points by rememberSaveable { mutableStateOf(rate?.points?.toString().orEmpty()) }
    var amount by rememberSaveable { mutableStateOf(rate?.let { BigDecimal.valueOf(it.minor, 2).toPlainString() }.orEmpty()) }
    Text(stringResource(R.string.b_rate_hint),style = MaterialTheme.typography.bodyMedium)
    NumericField(points, R.string.packet_points, tag = "rate_points") { points = it }
    NumericField(amount, R.string.packet_money, true, "rate_value") { amount = it }
    val proposal = Rate(points.toLongOrNull() ?: 0, parseMoney(amount) ?: 0)
    if (!proposal.valid && points.isNotBlank() && amount.isNotBlank()) Text(stringResource(R.string.b_shortfall),color = MaterialTheme.colorScheme.error)
    Row {
        Button(onClick = { save(proposal); edit = false }, enabled = proposal.valid && proposal != rate) {
            Text(stringResource(R.string.save))
        }
        TextButton(onClick = { edit = false }) { Text(stringResource(R.string.cancel)) }
    }
    if (rate != null) TextButton(onClick = { save(null); edit = false }) {
        Text(stringResource(if (individual) R.string.inherit_rate else R.string.clear_rate))
    }
}

@Composable
private fun Quote.Summary() {
    Text(stringResource(R.string.packet_summary, count, rate.points, money(rate.minor)))
    Text(stringResource(R.string.exchange_total, points, money(minor)), style = MaterialTheme.typography.titleMedium)
}

typealias SaveAccount = (() -> DemoAccounts) -> Unit

@Composable
fun BankPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    val parent = actor == DemoProfile.PARENT
    Text(stringResource(R.string.allocated, money(s.allocated)))
    Text(stringResource(R.string.cash_balance, money(s.available), money(s.reserved)))
    SavingsPanel(actor, s, store, update)
    if (s.savings?.blocked != null) return
    if (s.child.active && parent) ApprovalSettings(s, store, update)
    if (s.child.active && actor != DemoProfile.SECOND) CashPanel(actor, s, store, update)
    if (s.child.active && actor != DemoProfile.SECOND) TransferPanel(actor, s, store, update)
    Text(stringResource(R.string.free_points, s.availablePoints))
    val policy = s.policies
    val rate = policy.effective
    Text(stringResource(R.string.exchange_record), style = MaterialTheme.typography.titleLarge)
    if (rate == null) Text(stringResource(R.string.rate_missing))
    else Text(stringResource(R.string.current_rate,
        stringResource(if (policy.individual != null) R.string.child_rate else R.string.family_rate),
        rate.points, money(rate.minor)))
    if (s.child.active && parent) {
        RateEditor(policy.family, false) { update { store.configure(actor, s, false, it) } }
        RateEditor(policy.individual, true) { update { store.configure(actor, s, true, it) } }
    } else if (actor.childId != null && s.child.active && rate != null) {
        var count by rememberSaveable(s.revision) { mutableStateOf("1") }
        NumericField(count, R.string.packet_count, tag = "rate_packages") { count = it }
        val quote = s.quote(count.toLongOrNull() ?: 0)
        if (quote != null) quote.Summary() else Text(stringResource(R.string.invalid_quote))
        Button(enabled = quote != null, onClick = { update { store.exchange(actor, s, requireNotNull(quote).count) } }) {
            Text(stringResource(R.string.exchange_submit))
        }
    }
    BankRequests(actor,s,store,update)
}

@Composable
internal fun BankRequests(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount,
                          target: Long? = null) {
    val bankRequests = remember(s.requests,target) {
        s.requests.asReversed().filter { !it.isLoan && (target == null || it.id == target) }
    }
    val open = bankRequests.filter { it.open }
    val closed = bankRequests.filterNot { it.open }
    var limit by rememberSaveable { mutableIntStateOf(8) }
    if (bankRequests.isNotEmpty()) Text(stringResource(R.string.requests), style = MaterialTheme.typography.titleLarge)
    for (request in open + closed.take(limit)) key(request.id) {
        if (request.id == closed.firstOrNull()?.id)
            Text(stringResource(R.string.b_bank_archive),style = MaterialTheme.typography.titleMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(request.kind.label()), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(when (request.stage) {
                    Stage.AWAITING_HANDOVER -> R.string.handover_pending
                    Stage.PENDING -> if (request.approvals != 0) R.string.second_pending else R.string.submitted
                    Stage.POSTED -> R.string.booked
                    Stage.REJECTED -> R.string.rejected
                    Stage.CANCELLED -> R.string.cancelled
                }))
                if (request.open && request.needsBoth) Text(stringResource(R.string.needs_both))
                request.goalId?.let { id -> Text(s.goals.single { it.id == id }.name) }
                if (request.kind == Kind.TRANSFER) request.recipient?.let {
                    Text(stringResource(R.string.transfer_sent, request.id, it.displayName()))
                }
                request.original?.let { id ->
                    if (request.open && actor.childId == null) s.reversal(request)?.Preview(s)
                    else Text(stringResource(R.string.correction_ref, id))
                }
                request.quote?.Summary() ?: Text(money(request.amount))
                if (request.note.isNotEmpty() && (request.original == null || actor.childId == null)) Text(request.note)
                for (decision in Decision.values()) {
                    val action = when (decision) {
                        Decision.APPROVE -> if (request.kind == Kind.DEPOSIT && request.approvals != 0) R.string.second_confirm else when (request.kind) {
                            Kind.RELEASE -> R.string.release_approve
                            Kind.DEPOSIT -> R.string.confirm_deposit
                            Kind.WITHDRAWAL -> R.string.approve_withdrawal
                            Kind.EXCHANGE -> R.string.accept_exchange
                            Kind.LOAN -> R.string.approve_loan
                            Kind.REPAYMENT -> R.string.approve_payment
                            Kind.TRANSFER -> R.string.approve_transfer
                            Kind.CORRECTION -> R.string.approve_correction
                        }
                        Decision.HAND_OVER -> R.string.confirm_handover
                        Decision.CANCEL -> R.string.cancel_request
                        Decision.REJECT -> R.string.reject_request
                    }
                    DecisionButton(actor,s,request,decision,action) {
                        update { store.decide(actor,s,request.id,decision) }
                    }
                }
            }
        }
    }
    if (limit < closed.size) OutlinedButton(onClick = { limit += 16 }) { Text(stringResource(R.string.b_more)) }
}

@Composable
fun Recipient.displayName() = stringResource(R.string.child_name, "", name.ifBlank { stringResource(R.string.child) }, id).trim()

@Composable
private fun TransferPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    if (actor == DemoProfile.PARENT) {
        FilterChip(selected = s.transfersEnabled,
            onClick = { update { store.enableTransfers(actor, s, !s.transfersEnabled) } },
            label = { Text(stringResource(R.string.allow_transfers)) })
        Text(stringResource(R.string.transfer_policy))
        return
    }
    if (!s.transfersEnabled) return
    var expanded by rememberSaveable(s.revision) { mutableStateOf(false) }
    OutlinedButton(onClick = { expanded = !expanded }) {
        Text(stringResource(if (expanded) R.string.close else R.string.transfer))
    }
    if (!expanded) return
    if (s.recipients.isEmpty()) {
        Text(stringResource(R.string.no_recipient))
        return
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            var selected by rememberSaveable { mutableStateOf<Long?>(null) }
            var amount by rememberSaveable { mutableStateOf("") }
            var note by rememberSaveable { mutableStateOf("") }
            Text(stringResource(R.string.choose_recipient), style = MaterialTheme.typography.titleMedium)
            for (to in s.recipients) key(to.id) {
                FilterChip(selected == to.id, { selected = to.id }, label = { Text(to.displayName()) })
            }
            NumericField(amount, R.string.cash_amount, true, "transfer_amount") { amount = it }
            OutlinedTextField(note, { note = it }, label = { Text(stringResource(R.string.transfer_note)) })
            val to = s.recipients.find { it.id == selected }
            val value = parseMoney(amount) ?: 0L
            val valid = to != null && s.canTransfer(actor, to, value, note)
            if (valid) Text(stringResource(R.string.transfer_review, money(value), requireNotNull(to).displayName(),
                money(s.available - value)))
            else if (to != null && amount.isNotEmpty()) Text(stringResource(R.string.transfer_error),
                color = MaterialTheme.colorScheme.error)
            Button(enabled = valid, onClick = {
                update { store.transfer(actor, s, requireNotNull(to), value, note) }
            }) { Text(stringResource(R.string.request_transfer)) }
        }
    }
}

fun Kind.label() = when (this) {
    Kind.CORRECTION -> R.string.correction
    Kind.TRANSFER -> R.string.transfer
    Kind.LOAN -> R.string.loan
    Kind.REPAYMENT -> R.string.repayment
    Kind.RELEASE -> R.string.release
    Kind.DEPOSIT -> R.string.deposit
    Kind.WITHDRAWAL -> R.string.withdrawal
    Kind.EXCHANGE -> R.string.exchange_record
}

@Composable
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
private fun CashPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    val parent = actor == DemoProfile.PARENT
    var withdraw by rememberSaveable { mutableStateOf(false) }
    val kind = if (withdraw) Kind.WITHDRAWAL else Kind.DEPOSIT
    Text(stringResource(R.string.cash), style = MaterialTheme.typography.titleLarge)
    if (!parent) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (choice in listOf(Kind.DEPOSIT, Kind.WITHDRAWAL)) {
            FilterChip(selected = kind == choice, onClick = { withdraw = choice == Kind.WITHDRAWAL },
                label = { Text(stringResource(choice.label())) })
        }
    }
    key(kind, s.revision) {
        var amount by rememberSaveable { mutableStateOf("") }
        var note by rememberSaveable { mutableStateOf("") }
        NumericField(amount, R.string.cash_amount, true, "cash_input") { amount = it }
        OutlinedTextField(note, { note = it }, modifier = Modifier.semantics { testTagsAsResourceId = true }
            .testTag("cash_note"), label = {
            Text(stringResource(if (withdraw) R.string.purpose else R.string.source))
        })
        val value = parseMoney(amount) ?: 0L
        val preview = s.cashRequest(actor,kind,value,note)
        val valid = preview != null
        var reviewing by remember(amount,note) { mutableStateOf(false) }
        fun submit() { update { store.cash(actor,s,kind,value,note) } }
        if (reviewing && preview != null) ReviewPayment(s,preview,preview.stage,{ reviewing = false }) {
            reviewing = false
            submit()
        }
        if (!valid && amount.isNotEmpty()) Text(stringResource(R.string.cash_error))
        Button(enabled = valid, onClick = { if (parent) reviewing = true else submit() }) {
            Text(stringResource(when {
                parent -> R.string.direct_deposit
                withdraw -> R.string.request_withdrawal
                else -> R.string.request_deposit
            }))
        }
    }
}
