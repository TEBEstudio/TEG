package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun ProposalPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount, target: Long? = null) {
    Text(stringResource(R.string.proposal_help))
    if (actor.childId != null) {
        val count = s.work.proposals.size
        var title by rememberSaveable(count) { mutableStateOf("") }
        var description by rememberSaveable(count) { mutableStateOf("") }
        var rate by rememberSaveable(count) { mutableStateOf("") }
        OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.task_title)) })
        OutlinedTextField(description, { description = it }, label = { Text(stringResource(R.string.work_desc)) })
        NumericField(rate, R.string.points_label) { rate = it }
        val points = rate.toLongOrNull() ?: -1
        Button(enabled = WorkRule(title, points, description).valid, onClick = {
            update { store.propose(actor, s, title, description, points) }
        }) { Text(stringResource(R.string.proposal_send)) }
    } else if (s.work.proposals.isEmpty()) Text(stringResource(R.string.work_empty))
    for (p in s.work.proposals.asReversed().filter { target == null || it.id == target }) key(p.revision) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(p.title, style = MaterialTheme.typography.titleMedium)
                if (p.description.isNotBlank()) Text(p.description)
                Text(stringResource(R.string.proposal_asked, p.requested))
                if (p.offered != p.requested) Text(stringResource(R.string.proposal_offer, p.offered))
                Text(stringResource(when (p.state) {
                    ProposalState.SUBMITTED -> R.string.submitted
                    ProposalState.COUNTER -> R.string.terms_pending
                    ProposalState.AGREED -> R.string.proposal_ready
                    ProposalState.WITHDRAWN -> R.string.cancelled
                    ProposalState.REJECTED -> R.string.rejected
                    ProposalState.COMPLETED -> R.string.proposal_done
                }))
                if (p.reason.isNotEmpty()) Text(p.reason)
                if (p.pending && actor == DemoProfile.PARENT) {
                    var rate by rememberSaveable { mutableStateOf(p.offered.toString()) }
                    var reason by rememberSaveable { mutableStateOf("") }
                    NumericField(rate, R.string.points_label) { rate = it }
                    val value = rate.toLongOrNull()
                    Button(enabled = value != null && value in 0..1_000_000 &&
                        (p.state == ProposalState.SUBMITTED || value != p.offered), onClick = {
                        update { store.reviewProposal(actor, s, p.id, requireNotNull(value)) }
                    }) { Text(stringResource(if (value == p.requested) R.string.proposal_yes else R.string.proposal_change)) }
                    OutlinedTextField(reason, { reason = it }, label = { Text(stringResource(R.string.reason)) })
                    OutlinedButton(enabled = validText(reason, 1000), onClick = {
                        update { store.reviewProposal(actor, s, p.id, null, reason) }
                    }) { Text(stringResource(R.string.proposal_no)) }
                } else if (p.pending && actor.childId != null) {
                    if (p.state == ProposalState.COUNTER) Button(onClick = {
                        update { store.answerProposal(actor, s, p.id, true) }
                    }) { Text(stringResource(R.string.proposal_confirm)) }
                    OutlinedButton(onClick = { update { store.answerProposal(actor, s, p.id, false) } }) {
                        Text(stringResource(R.string.proposal_withdraw))
                    }
                }
            }
        }
    }
}
