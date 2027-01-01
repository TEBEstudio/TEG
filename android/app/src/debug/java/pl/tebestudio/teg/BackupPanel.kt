package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.text.DateFormat
import java.util.Date

@Composable
internal fun BackupPanel(store: DemoStore, visible: Boolean = true) {
    val context = LocalContext.current.applicationContext
    val backups = remember(store) { LocalBackups(context, store) }
    val owner = DemoProfile.PARENT
    val scope = rememberCoroutineScope()
    var expanded by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableIntStateOf(0) }
    var copies by remember { mutableStateOf(emptyList<BackupInfo>()) }
    var restored by remember { mutableStateOf(emptyList<RestoredChild>()) }
    var limit by remember { mutableIntStateOf(store.readableDatabase.archivePolicy().megabytes) }
    var input by rememberSaveable(limit) { mutableStateOf(limit.toString()) }
    suspend fun operate(manual: Boolean = false, copy: BackupInfo? = null, budget: Int? = null) {
        if (busy) return
        busy = true
        message = 0
        restored = emptyList()
        try {
            copies = withContext(Dispatchers.IO) { backups.list(owner) }
            when {
                copy != null -> {
                    restored = withContext(Dispatchers.IO) { backups.restore(owner, copy) }
                    message = R.string.backup_ok
                }
                budget != null -> {
                    withContext(Dispatchers.IO) { store.archiveLimit(owner, budget) }
                    limit = budget
                }
                else -> {
                    val result = withContext(Dispatchers.IO) { backups.save(owner, manual) }
                    copies = result.copies
                    if (result.created) message = R.string.backup_verified
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            message = R.string.backup_failed
        } finally { busy = false }
    }
    LaunchedEffect(store) { operate() }
    if (!visible) {
        if (message == R.string.backup_failed) Text(stringResource(message),color = MaterialTheme.colorScheme.error)
        return
    }
    TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.backup_panel)) }
    if (message == R.string.backup_failed)
        Text(stringResource(message), color = MaterialTheme.colorScheme.error)
    if (!expanded) return
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.backup_info))
            NumericField(input, R.string.backup_budget, tag = "backup_budget") { input = it }
            val value = input.toIntOrNull()
            Button(enabled = !busy && value != null && value > 0 && value != limit, onClick = {
                scope.launch { operate(budget = value) }
            }) { Text(stringResource(R.string.save)) }
            if (copies.sumOf { it.bytes } > limit * 1_000_000L)
                Text(stringResource(R.string.backup_over), color = MaterialTheme.colorScheme.error)
            Button(enabled = !busy, onClick = { scope.launch { operate(manual = true) } }) {
                Text(stringResource(R.string.backup_manual))
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (busy) Text(stringResource(R.string.backup_busy))
            if (!busy && copies.isEmpty()) Text(stringResource(R.string.backup_empty))
            if (message != 0 && message != R.string.backup_failed) Text(stringResource(message))
            for (child in restored) Text(stringResource(R.string.backup_balance, child.id,
                child.points, money(child.minor), child.pending))
            for (copy in copies) {
                val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(Date(copy.time))
                Text(stringResource(R.string.backup_entry, date, copy.bytes))
                OutlinedButton(enabled = !busy, onClick = { scope.launch { operate(copy = copy) } }) {
                    Text(stringResource(R.string.backup_try))
                }
            }
        }
    }
}
