package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun GoalsPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    Text(stringResource(R.string.cash_balance, money(s.available), money(s.reserved)))
    Text(stringResource(R.string.allocated, money(s.allocated)))
    if (s.child.active) {
        var creating by rememberSaveable { mutableStateOf(false) }
        if (!creating) OutlinedButton(onClick = { creating = true }) { Text(stringResource(R.string.add_goal)) }
        else {
            var name by rememberSaveable { mutableStateOf("") }
            var target by rememberSaveable { mutableStateOf("") }
            var separate by rememberSaveable { mutableStateOf(false) }
            OutlinedTextField(name, { name = it }, singleLine = true, label = { Text(stringResource(R.string.name)) },
                modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("goal_title"))
            NumericField(target, R.string.target, true, "goal_target") { target = it }
            FilterChip(separate, { separate = !separate }, label = { Text(stringResource(R.string.set_aside)) })
            Text(stringResource(if (separate) R.string.separate_hint else R.string.info_hint))
            val amount = parseMoney(target, MAX_BALANCE)
            if (name.isNotEmpty() && !validText(name,100))
                Text(stringResource(R.string.b_name_error),color = MaterialTheme.colorScheme.error)
            if (target.isNotEmpty() && amount == null)
                Text(stringResource(R.string.b_goal_invalid),color = MaterialTheme.colorScheme.error)
            Row {
                Button(enabled = validText(name, 100) && amount != null, onClick = {
                    update { store.createGoal(actor, s, name, requireNotNull(amount), separate) }
                    creating = false
                }) { Text(stringResource(R.string.save)) }
                TextButton(onClick = { creating = false }) { Text(stringResource(R.string.cancel)) }
            }
        }
    }
    if (s.goals.isNotEmpty()) Heading(stringResource(R.string.b_progress))
    for (goal in s.goals.sortedBy { it.archived }) key(goal.id) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(goal.name, style = MaterialTheme.typography.titleLarge)
                if (goal.archived) {
                    Text(stringResource(R.string.archived))
                    return@Column
                }
                GoalMeter(goal,s)
                if (!goal.separate) Text(stringResource(R.string.info_hint))
                else {
                    Text(stringResource(R.string.goal_free, money(goal.free(s)), money(goal.allocated - goal.free(s))))
                    if (s.child.active && actor.childId != null) {
                        var input by rememberSaveable(s.revision) { mutableStateOf("") }
                        Text(stringResource(R.string.b_goal_action),style = MaterialTheme.typography.bodyMedium)
                        NumericField(input, R.string.cash_amount, true, "goal_input") { input = it }
                        val amount = parseMoney(input) ?: 0L
                        if (input.isNotEmpty() && amount <= 0)
                            Text(stringResource(R.string.b_goal_invalid),color = MaterialTheme.colorScheme.error)
                        Button(enabled = amount in 1..s.available, onClick = {
                            update { store.allocate(actor, s, goal.id, amount) }
                        }) { Text(stringResource(R.string.allocate)) }
                        for (kind in listOf(Kind.RELEASE, Kind.WITHDRAWAL)) {
                            OutlinedButton(enabled = s.goalRequest(actor, goal.id, kind, amount) != null,
                                onClick = { update { store.fromGoal(actor, s, goal.id, kind, amount) } }) {
                                Text(stringResource(if (kind == Kind.RELEASE) R.string.release_request else R.string.buy))
                            }
                        }
                    }
                    if (s.pending.any { it.goalId == goal.id }) Text(stringResource(R.string.goal_pending))
                }
                if (s.child.active && goal.canArchive(s)) {
                    TextButton(onClick = { update { store.archive(actor, s, goal.id) } }) {
                        Text(stringResource(R.string.archive))
                    }
                }
            }
        }
    }
}
