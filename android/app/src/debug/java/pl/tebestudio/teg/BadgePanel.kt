@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.ui.ExperimentalComposeUiApi::class)

package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import java.math.BigDecimal

private val icons = listOf(R.string.badge_star, R.string.badge_cup, R.string.badge_medal, R.string.badge_heart)

private fun Criterion.label() = when (this) {
    Criterion.FIRST -> R.string.badge_first
    Criterion.COUNT -> R.string.badge_count
    Criterion.WORK_TIME -> R.string.badge_time
    Criterion.EARNED_POINTS -> R.string.badge_points
    Criterion.BALANCE -> R.string.badge_balance
    Criterion.GOAL -> R.string.badge_goal
    Criterion.PAID_OFF -> R.string.badge_paid
    Criterion.MANUAL -> R.string.badge_manual
}

private val measured = setOf(Criterion.WORK_TIME, Criterion.BALANCE, Criterion.COUNT, Criterion.EARNED_POINTS)

@Composable
fun BadgePanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount, target: Long? = null) {
    val owner = actor == DemoProfile.PARENT && s.child.active
    val enabled = s.badges.enabled
    if (owner && target == null) FilterChip(enabled, { update { store.enableBadges(actor, s, !enabled) } },
        label = { Text(stringResource(R.string.enable_badges)) })
    if (enabled && target == null) {
        Text(stringResource(R.string.badge_hint))
        if (owner) BadgeEditor(null) { rule -> update { store.defineBadge(actor, s, null, rule) } }
    }
    for (badge in s.badges.list.asReversed().filter { target == null || it.id == target }) key(badge.id) {
        if (enabled || owner && (badge.decision == RewardState.WAITING || badge.flagged)) {
            val rule = badge.rule
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.badge_title, stringResource(icons[rule.icon]),
                        rule.name.ifEmpty { stringResource(R.string.badge_first) }),
                        style = MaterialTheme.typography.titleLarge)
                    if (badge.earned == null) {
                        if (rule.name.isNotEmpty()) Text(stringResource(rule.criterion.label()))
                        if (rule.criterion in measured) {
                            val divisor = if (rule.criterion == Criterion.WORK_TIME) 60000L else 1L
                            val balance = rule.criterion == Criterion.BALANCE
                            Text(stringResource(R.string.badge_progress,
                                if (balance) money(s.minor) else (badge.progress / divisor).toString(),
                                if (balance) money(rule.threshold) else (rule.threshold / divisor).toString()))
                        }
                        if (rule.reward > 0) Text(stringResource(R.string.reward, rule.reward))
                        if (owner && rule.criterion == Criterion.MANUAL) Button(onClick = {
                            update { store.manualBadge(actor, s, badge.id) }
                        }) { Text(stringResource(R.string.badge_award)) }
                        if (owner) BadgeEditor(rule) { edited -> update { store.defineBadge(actor, s, badge.id, edited) } }
                    } else {
                        Text(stringResource(R.string.badge_won), color = MaterialTheme.colorScheme.primary)
                        when (badge.decision) {
                            RewardState.NONE -> Unit
                            RewardState.ACCEPTED -> Text(stringResource(R.string.badge_paid_reward, badge.reward))
                            RewardState.DECLINED -> Text(stringResource(R.string.badge_no_reward))
                            RewardState.WAITING -> {
                                Text(stringResource(R.string.badge_pending, badge.reward))
                                if (owner) {
                                    Button(enabled = badge.reward <= 1_000_000_000L - s.points, onClick = {
                                        update { store.badgeReward(actor, s, badge.id, true) }
                                    }) { Text(stringResource(R.string.badge_approve)) }
                                    OutlinedButton(onClick = { update { store.badgeReward(actor, s, badge.id, false) } }) {
                                        Text(stringResource(R.string.badge_decline))
                                    }
                                }
                            }
                        }
                        if (badge.flagged) Text(stringResource(R.string.badge_check))
                        if (s.child.active && (owner || !badge.flagged)) TextButton(onClick = {
                            update { store.flagBadge(actor, s, badge.id, !badge.flagged) }
                        }) { Text(stringResource(if (badge.flagged) R.string.badge_resolve else R.string.badge_report)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeEditor(old: BadgeRule?, save: (BadgeRule) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    if (!editing) {
        OutlinedButton(onClick = { editing = true }) {
            Text(stringResource(if (old == null) R.string.badge_create else R.string.badge_edit))
        }
        return
    }
    val first = stringResource(R.string.badge_first)
    var title by rememberSaveable { mutableStateOf(old?.name?.ifBlank { first }.orEmpty()) }
    var criterion by rememberSaveable { mutableStateOf(old?.criterion ?: Criterion.MANUAL) }
    var reward by rememberSaveable { mutableStateOf(old?.reward?.toString().orEmpty()) }
    var icon by rememberSaveable { mutableIntStateOf(old?.icon ?: 0) }
    var value by rememberSaveable(criterion) {
        mutableStateOf(when {
            old == null || old.criterion != criterion -> ""
            criterion == Criterion.BALANCE -> BigDecimal.valueOf(old.threshold, 2).toPlainString()
            criterion == Criterion.WORK_TIME -> (old.threshold / 60000).toString()
            else -> old.threshold.toString()
        })
    }
    OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.badge_name)) },
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("badge_name"))
    Text(stringResource(R.string.badge_icon))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in icons.indices) FilterChip(icon == i, { icon = i }, label = { Text(stringResource(icons[i])) })
    }
    Text(stringResource(R.string.badge_kind))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (c in Criterion.values()) FilterChip(criterion == c, { criterion = c },
            label = { Text(stringResource(c.label())) })
    }
    if (criterion in measured) NumericField(value,
        if (criterion == Criterion.BALANCE) R.string.cash_amount else R.string.badge_target,
        criterion == Criterion.BALANCE) { value = it }
    NumericField(reward, R.string.badge_amount, tag = "badge_amount") { reward = it }
    val threshold = when (criterion) {
        Criterion.BALANCE -> parseMoney(value, MAX_BALANCE)
        Criterion.WORK_TIME -> value.toIntOrNull()?.times(60000L)
        Criterion.COUNT, Criterion.EARNED_POINTS -> value.toLongOrNull()
        else -> 1L
    }
    val proposed = BadgeRule(title, criterion, threshold ?: 0, if (reward.isEmpty()) 0 else reward.toLongOrNull() ?: -1, icon)
    Button(enabled = proposed.valid && proposed != old, onClick = {
        save(proposed)
        editing = false
    }) { Text(stringResource(R.string.save)) }
    TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
}
