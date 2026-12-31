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

@Composable
fun Reversal.Preview(s: DemoAccounts) {
    Text(stringResource(R.string.correction_source, original.id, stringResource(original.kind.label())))
    Text(stringResource(R.string.correction_effect, money(minor), points))
    if (allocation > 0) Text(stringResource(R.string.restore_goal, money(allocation)))
    loan?.let { Text(stringResource(R.string.loan_change, money(-it.principal), money(-it.interest))) }
    original.recipient?.let { Text(stringResource(R.string.reverse_transfer, it.displayName(), money(minor))) }
    if (!fits(s)) Text(stringResource(R.string.correction_wait), color = MaterialTheme.colorScheme.error)
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun CorrectionEditor(s: DemoAccounts, source: Request, store: DemoStore, update: SaveAccount) {
    val left = s.remaining(source)
    if (left <= 0L) return
    var editing by rememberSaveable(s.revision) { mutableStateOf(false) }
    if (!editing) {
        TextButton(onClick = { editing = true }) { Text(stringResource(R.string.make_correction, source.id)) }
        return
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            var input by rememberSaveable { mutableStateOf("") }
            var reason by rememberSaveable { mutableStateOf("") }
            Text(stringResource(R.string.correctable, money(left)), style = MaterialTheme.typography.titleMedium)
            source.quote?.let { Text(stringResource(R.string.whole_packets, money(it.rate.minor))) }
            NumericField(input, R.string.cash_amount, true, "correct_amount") { input = it }
            OutlinedTextField(reason, { reason = it }, label = { Text(stringResource(R.string.correction_reason)) },
                modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("correct_reason"))
            val amount = parseMoney(input) ?: 0L
            val effect = s.reversal(source.id, amount)
            if (effect != null) effect.Preview(s)
            else if (input.isNotEmpty()) Text(stringResource(R.string.correction_invalid),
                color = MaterialTheme.colorScheme.error)
            Text(stringResource(R.string.correction_hint))
            Button(enabled = effect != null && validText(reason, 1000), onClick = {
                update { store.correct(DemoProfile.PARENT, s, source.id, amount, reason) }
            }) { Text(stringResource(R.string.submit_correction)) }
            TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
        }
    }
}
