package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
internal fun ChildBank(model: DeviceModel, view: SharedView) {
    val body = view.body
    var selected by remember(view.stamp) { mutableStateOf<Kind?>(null) }
    var history by remember { mutableStateOf(false) }
    val rate = if (body.has("packetPoints")) Rate(body.getLong("packetPoints"),body.getLong("packetMinor")) else null
    val enabled = !model.busy && view.status != "PENDING"
    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (kind in listOf(Kind.DEPOSIT,Kind.WITHDRAWAL)) OutlinedButton(
            enabled = enabled,modifier = Modifier.weight(1f),onClick = { selected = kind }
        ) { Text(stringResource(kind.label())) }
    }
    if (rate != null) OutlinedButton(enabled = enabled,onClick = { selected = Kind.EXCHANGE }) {
        Text(stringResource(R.string.exchange_record))
    }
    selected?.let { kind ->
        var amount by remember(kind) { mutableStateOf(if (kind == Kind.EXCHANGE) "1" else "") }
        var note by remember(kind) { mutableStateOf("") }
        val count = amount.toLongOrNull() ?: 0L
        val quote = rate?.quote(count,body.getLong("availablePoints"),body.getLong("minor"))
        val units = if (kind == Kind.EXCHANGE) count else parseMoney(amount) ?: 0L
        val valid = when (kind) {
            Kind.EXCHANGE -> quote != null
            Kind.WITHDRAWAL -> units in 1..body.getLong("available")
            Kind.DEPOSIT -> units in 1..(MAX_BALANCE - body.getLong("minor")) && validText(note,1000)
            else -> false
        }
        AlertDialog(onDismissRequest = { selected = null },
            title = { Text(stringResource(kind.label())) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (kind == Kind.EXCHANGE && rate != null) {
                        Text(stringResource(R.string.packet_summary,count,rate.points,money(rate.minor)))
                        NumericField(amount,R.string.packet_count) { amount = it }
                        if (quote != null) Text(stringResource(R.string.exchange_total,quote.points,money(quote.minor)))
                    } else {
                        NumericField(amount,R.string.cash_amount,true) { amount = it }
                        OutlinedTextField(note,{ if (it.length <= 1000) note = it },label = {
                            Text(stringResource(if (kind == Kind.DEPOSIT) R.string.source else R.string.purpose))
                        })
                    }
                }
            },
            confirmButton = {
                Button(enabled = enabled && valid,onClick = {
                    model.request(kind,units,note.trim())
                    selected = null
                }) {
                    Text(stringResource(when (kind) {
                        Kind.EXCHANGE -> R.string.exchange_submit
                        Kind.DEPOSIT -> R.string.request_deposit
                        else -> R.string.request_withdrawal
                    }))
                }
            },dismissButton = {
                TextButton(onClick = { selected = null }) { Text(stringResource(R.string.cancel)) }
            })
    }
    val requests = body.optJSONArray("requests") ?: return
    if (requests.length() > 0) TextButton(onClick = { history = !history }) {
        Text(stringResource(R.string.requests))
    }
    if (history) for (i in 0 until requests.length()) {
        val item = requests.getJSONObject(i)
        val status = when (Stage.valueOf(item.getString("stage"))) {
            Stage.POSTED -> R.string.booked
            Stage.PENDING -> R.string.submitted
            Stage.REJECTED -> R.string.rejected
            Stage.CANCELLED -> R.string.cancelled
            Stage.AWAITING_HANDOVER -> R.string.handover_pending
        }
        Text(stringResource(Kind.valueOf(item.getString("kind")).label()) + " • " +
            money(item.getLong("amount")) + " • " + stringResource(status))
        if (item.has("count")) Text(stringResource(R.string.packet_summary,item.getLong("count"),
            item.getLong("points"),money(item.getLong("minor"))))
    }
}
