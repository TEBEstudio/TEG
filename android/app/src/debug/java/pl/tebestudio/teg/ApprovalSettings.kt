package pl.tebestudio.teg

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import java.math.BigDecimal

@Composable
fun ApprovalSettings(s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.approval_settings)) }
    if (!expanded) return
    val enabled = s.policy.secondEnabled
    FilterChip(enabled, { update { store.reviewer(DemoProfile.PARENT, s, !enabled) } },
        label = { Text(stringResource(R.string.allow_second)) })
    if (s.savings != null) DailyApproval(s, store, update)
    Text(stringResource(R.string.threshold_hint, LocalCurrency.current))
    for (kind in Kind.values()) key(kind) {
        val current = s.policy.thresholds[kind]
        var input by rememberSaveable(current) {
            mutableStateOf(current?.let { BigDecimal.valueOf(it, 2).toPlainString() }.orEmpty())
        }
        NumericField(input, kind.label(), true) { input = it }
        val value = if (input == "0") 0L else parseMoney(input)
        Row {
            OutlinedButton(enabled = value != null && value != current,
                onClick = { update { store.threshold(DemoProfile.PARENT, s, kind, value) } }) {
                Text(stringResource(R.string.save))
            }
            if (current != null) TextButton(onClick = { update { store.threshold(DemoProfile.PARENT, s, kind, null) } }) {
                Text(stringResource(R.string.disable_threshold))
            }
        }
    }
}

@Composable
private fun DailyApproval(s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    val current = s.policy.daily
    var expanded by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) {
        Text(stringResource(R.string.daily_limit, current?.let { money(it.minor) }
            ?: stringResource(R.string.daily_off)))
    }
    if (!expanded) return
    Text(stringResource(R.string.daily_help))
    var amount by rememberSaveable(current) {
        mutableStateOf(current?.let { BigDecimal.valueOf(it.minor, 2).toPlainString() }.orEmpty())
    }
    var selected by rememberSaveable(current) {
        mutableStateOf(current?.kinds?.map { it.name }.orEmpty())
    }
    NumericField(amount, R.string.cash_amount, true, "daily_limit") { amount = it }
    for (kind in Kind.values()) key(kind) {
        val active = kind.name in selected
        FilterChip(active, { selected = if (active) selected - kind.name else selected + kind.name },
            label = { Text(stringResource(kind.label())) })
    }
    val value = if (parsePercent(amount) == 0) 0L else parseMoney(amount, MAX_BALANCE)
    val proposal = value?.let { DailyLimit(it, selected.map(Kind::valueOf).toSet()) }
    Button(enabled = proposal != null && selected.isNotEmpty() && proposal != current, onClick = {
        update { store.dailyLimit(DemoProfile.PARENT, s, requireNotNull(proposal)) }
    }) { Text(stringResource(R.string.save)) }
    if (current != null) TextButton(onClick = { update { store.dailyLimit(DemoProfile.PARENT, s, null) } }) {
        Text(stringResource(R.string.disable_threshold))
    }
}
