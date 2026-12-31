package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun GrowthPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    val g = s.growth
    val owner = actor == DemoProfile.PARENT && s.child.active
    if (owner) FilterChip(g.enabled, { update { store.levels(actor, s, !g.enabled, g.levels) } },
        label = { Text(stringResource(R.string.enable_xp)) })
    if (g.enabled) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (g.current.title.isNotBlank()) Text(g.current.title, style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.xp_level, g.index + 1, g.xp), style = MaterialTheme.typography.headlineSmall)
                g.next?.let {
                    val progress = (g.xp - g.current.threshold).toFloat() / (it.threshold - g.current.threshold)
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    Text(stringResource(R.string.xp_left, it.threshold - g.xp))
                }
                Text(stringResource(R.string.xp_rule))
                if (actor.childId != null && g.notice) {
                    Text(stringResource(R.string.xp_change))
                    TextButton(onClick = { update { store.acknowledgeLevels(actor, s) } }) {
                        Text(stringResource(R.string.xp_seen))
                    }
                }
            }
        }
        if (owner) LevelsEditor(g.levels) { levels -> update { store.levels(actor, s, true, levels) } }
    }
    BadgePanel(actor, s, store, update)
    if (owner) BonusEditor(s, store, update)
}

@Composable
private fun LevelsEditor(current: List<Level>, save: (List<Level>) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    if (!editing) {
        OutlinedButton(onClick = { editing = true }) { Text(stringResource(R.string.configure_levels)) }
        return
    }
    var amounts by rememberSaveable { mutableStateOf(current.map { it.threshold.toString() }) }
    var names by rememberSaveable { mutableStateOf(current.map { it.title }) }
    Text(stringResource(R.string.level_rule))
    for (index in amounts.indices) key(index) {
        Text(stringResource(R.string.xp_step, index + 1), style = MaterialTheme.typography.titleMedium)
        NumericField(amounts[index], R.string.xp_threshold) { text ->
            amounts = amounts.toMutableList().apply { set(index, text) }
        }
        OutlinedTextField(names[index], { text -> names = names.toMutableList().apply { set(index,text) } },
            label = { Text(stringResource(R.string.xp_name)) })
    }
    val proposal = amounts.mapIndexed { i, amount -> Level(amount.toIntOrNull() ?: -1, names[i]) }
    if (!validLevels(proposal)) Text(stringResource(R.string.xp_invalid), color = MaterialTheme.colorScheme.error)
    TextButton(onClick = {
        amounts = defaultLevels.map { it.threshold.toString() }
        names = defaultLevels.map { it.title }
    }) { Text(stringResource(R.string.xp_defaults)) }
    Button(enabled = validLevels(proposal) && proposal != current, onClick = {
        save(proposal)
        editing = false
    }) { Text(stringResource(R.string.save)) }
    TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
}

@Composable
private fun BonusEditor(s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    var amount by rememberSaveable(s.revision) { mutableStateOf("") }
    var note by rememberSaveable(s.revision) { mutableStateOf("") }
    Text(stringResource(R.string.bonus), style = MaterialTheme.typography.titleLarge)
    NumericField(amount, R.string.points_label, tag = "bonus_amount") { amount = it }
    OutlinedTextField(note, { note = it }, label = { Text(stringResource(R.string.bonus_reason)) })
    val value = amount.toLongOrNull() ?: 0L
    val valid = value in 1..(1_000_000_000L - s.points) && validText(note, 1000)
    if (valid) Text(stringResource(R.string.bonus_preview, value, s.child.displayName()))
    Button(enabled = valid, onClick = { update { store.bonus(DemoProfile.PARENT, s, value, note) } }) {
        Text(stringResource(R.string.bonus_confirm))
    }
}
