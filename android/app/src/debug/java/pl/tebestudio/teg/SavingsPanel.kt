package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private fun percent(bps: Int) = NumberFormat.getPercentInstance().apply {
    maximumFractionDigits = 2
}.format(BigDecimal.valueOf(bps.toLong(), 4))

fun LocalDate.displayDate(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

@Composable
fun SavingsPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    val plan = s.savings ?: return
    val tomorrow = plan.today.plusDays(1)
    val todayRate = plan.effective(plan.today)
    var expanded by rememberSaveable { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.interest), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.current_apr, percent(todayRate), plan.today.displayDate()))
            if (plan.effective(tomorrow) != todayRate) {
                Text(stringResource(R.string.next_apr, percent(plan.effective(tomorrow)), tomorrow.displayDate()))
            }
            TextButton(onClick = { expanded = !expanded }) {
                Text(stringResource(if (expanded) R.string.close else R.string.interest_details))
            }
            if (!expanded) return@Column
            Text(stringResource(R.string.interest_help))
            if (actor == DemoProfile.PARENT && s.child.active && plan.blocked == null) {
                var individual by rememberSaveable { mutableStateOf(false) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (mode in listOf(false, true)) {
                        FilterChip(selected = individual == mode, onClick = { individual = mode },
                            label = { Text(stringResource(if (mode) R.string.child_apr else R.string.family_apr)) })
                    }
                }
                val next = if (individual) plan.rate(tomorrow, true) else plan.rate(tomorrow, false) ?: 0
                var input by rememberSaveable(individual, next) {
                    mutableStateOf(next?.let { BigDecimal.valueOf(it.toLong(), 2).toPlainString() }.orEmpty())
                }
                Text(stringResource(if (individual) R.string.individual_help else R.string.family_help))
                NumericField(input, R.string.apr_input, decimal = true) { input = it }
                val value = parsePercent(input)
                if (input.isNotEmpty() && value == null) Text(stringResource(R.string.invalid_apr),
                    color = MaterialTheme.colorScheme.error)
                Button(enabled = value != null && value != next, onClick = {
                    update { store.setInterest(actor, s, individual, value) }
                }) { Text(stringResource(R.string.save_from, tomorrow.displayDate())) }
                if (individual && next != null) OutlinedButton(onClick = {
                    update { store.setInterest(actor, s, true, null) }
                }) { Text(stringResource(R.string.inherit_apr, tomorrow.displayDate())) }
            }
            Text(stringResource(R.string.rate_history), style = MaterialTheme.typography.titleMedium)
            if (plan.changes.isEmpty()) Text(stringResource(R.string.no_changes))
            for (change in plan.changes.asReversed()) {
                Text(stringResource(R.string.rate_log, change.from.displayDate(),
                    stringResource(if (change.individual) R.string.child_apr else R.string.family_apr),
                    change.bps?.let(::percent) ?: stringResource(R.string.inherited)))
            }
            Text(stringResource(R.string.closed_months), style = MaterialTheme.typography.titleMedium)
            if (plan.periods.isEmpty()) Text(stringResource(R.string.no_periods))
            for (period in plan.periods.asReversed()) {
                Text(stringResource(R.string.month_log, period.month.toString(), money(period.closing), money(period.credited)))
            }
        }
    }
}
