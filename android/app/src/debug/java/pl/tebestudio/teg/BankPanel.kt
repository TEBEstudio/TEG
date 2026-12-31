package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency

fun money(minor: Long): String = NumberFormat.getCurrencyInstance().apply {
    currency = Currency.getInstance("PLN")
    minimumFractionDigits = 2
    maximumFractionDigits = 2
}.format(BigDecimal.valueOf(minor, 2))

@Composable
fun NumericField(value: String, label: Int, decimal: Boolean = false, change: (String) -> Unit) {
    OutlinedTextField(value, change, singleLine = true, label = { Text(stringResource(label)) },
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
    NumericField(points, R.string.packet_points) { points = it }
    NumericField(amount, R.string.packet_money, true) { amount = it }
    val proposal = Rate(points.toLongOrNull() ?: 0, parseMoney(amount) ?: 0)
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
    } else if (s.child.active && rate != null) {
        var count by rememberSaveable(s.revision) { mutableStateOf("1") }
        NumericField(count, R.string.packet_count) { count = it }
        val quote = s.quote(count.toLongOrNull() ?: 0)
        if (quote != null) quote.Summary() else Text(stringResource(R.string.invalid_quote))
        Button(enabled = quote != null, onClick = { update { store.exchange(actor, s, requireNotNull(quote).count) } }) {
            Text(stringResource(R.string.exchange_submit))
        }
    }
    if (s.requests.isNotEmpty()) Text(stringResource(R.string.requests), style = MaterialTheme.typography.titleLarge)
    for (request in s.requests.asReversed()) key(request.id) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(when (request.stage) {
                    Stage.PENDING -> R.string.submitted
                    Stage.POSTED -> R.string.booked
                    Stage.REJECTED -> R.string.rejected
                    Stage.CANCELLED -> R.string.cancelled
                }))
                request.quote?.Summary()
                for (decision in Decision.values()) {
                    if (s.decide(actor, request, decision) == null) continue
                    OutlinedButton(onClick = { update { store.decide(actor, s, request.id, decision) } }) {
                        Text(stringResource(when (decision) {
                            Decision.APPROVE -> R.string.accept_exchange
                            Decision.CANCEL -> R.string.cancel_request
                            Decision.REJECT -> R.string.reject_request
                        }))
                    }
                }
            }
        }
    }
}
