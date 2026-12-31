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
