package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

// Derive the preview from the same authorized transition as the ledger. It cannot grant approval.
@Composable
internal fun DecisionButton(actor: DemoProfile, s: DemoAccounts, request: Request,
                            decision: Decision, label: Int, submit: () -> Unit) {
    val next = s.decide(actor,request,decision) ?: return
    var show by remember(s.revision,request,decision) { mutableStateOf(false) }
    OutlinedButton(onClick = {
        if (decision == Decision.APPROVE || decision == Decision.HAND_OVER) show = true
        else submit()
    }) { Text(stringResource(label)) }
    if (show) ReviewPayment(s,request,next,{ show = false }) {
        show = false
        submit()
    }
}

@Composable
internal fun ReviewPayment(s: DemoAccounts, request: Request, next: Stage, dismiss: () -> Unit, submit: () -> Unit) {
    val receipt = when {
        request.kind == Kind.DEPOSIT && (request.id == 0L || request.approvals == 0) -> R.string.b_ack_in
        request.kind == Kind.WITHDRAWAL && next == Stage.POSTED -> R.string.b_ack_out
        else -> null
    }
    var checked by remember(s.revision,request,next) { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }
    val reversal = if (request.kind == Kind.CORRECTION) s.reversal(request) else null
    val change = reversal?.minor ?: request.delta
    val points = reversal?.points ?: -(request.quote?.points ?: 0L)
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.b_check)) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.child.displayName(),style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.nav_role,stringResource(request.kind.label()),money(request.amount)),
                    style = MaterialTheme.typography.titleLarge)
                request.quote?.let {
                    Text(stringResource(R.string.packet_summary,it.count,it.rate.points,money(it.rate.minor)))
                }
                request.goalId?.let { id -> Text(s.goals.single { it.id == id }.name) }
                request.recipient?.let { Text(stringResource(R.string.b_payee,it.displayName())) }
                reversal?.Preview(s)
                if (request.note.isNotBlank()) Text(request.note)
                HorizontalDivider()
                when {
                    next == Stage.PENDING -> Text(stringResource(R.string.b_wait))
                    next == Stage.AWAITING_HANDOVER -> Text(stringResource(R.string.b_hold))
                    request.kind == Kind.RELEASE -> Text(stringResource(R.string.b_move))
                    else -> {
                        Text(stringResource(R.string.b_after,money(s.minor),money(s.minor + change)))
                        if (points != 0L) Text(stringResource(R.string.b_after_points,s.points,s.points + points))
                    }
                }
                if (receipt != null) Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .toggleable(checked,role = Role.Checkbox,onValueChange = { checked = it }),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked,onCheckedChange = null)
                    Text(stringResource(receipt))
                }
            }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.b_back)) } },
        confirmButton = {
            Button(enabled = !sent && (receipt == null || checked),onClick = {
                if (!sent) { sent = true; submit() }
            }) { Text(stringResource(R.string.b_apply)) }
        })
}
