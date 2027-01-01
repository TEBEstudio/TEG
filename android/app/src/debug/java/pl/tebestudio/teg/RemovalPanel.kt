package pl.tebestudio.teg

import android.app.Activity
import android.app.KeyguardManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable
internal fun ProfileRemoval(store: DemoStore, child: Child, refresh: (Int) -> Unit) {
    val context = LocalContext.current
    val owner = DemoProfile.PARENT
    val backups = remember(store) { LocalBackups(context.applicationContext, store) }
    val scope = rememberCoroutineScope()
    var plan by remember { mutableStateOf<RemovalPreview?>(null) }
    var challenge by remember { mutableStateOf<RemovalPreview?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableIntStateOf(0) }
    val manager = context.getSystemService(KeyguardManager::class.java)
    val prompt = stringResource(R.string.remove_auth)
    val verify = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val approved = challenge
        challenge = null
        if (result.resultCode != Activity.RESULT_OK || approved == null || plan != approved) {
            plan = null
            message = R.string.remove_cancelled
        } else {
            busy = true
            scope.launch {
                try {
                    val cleaned = withContext(Dispatchers.IO) { backups.remove(owner, approved, authorized = true) }
                    message = if (cleaned) R.string.remove_done else R.string.remove_cleanup
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    message = R.string.remove_failed
                } finally {
                    plan = null
                    busy = false
                    refresh(message)
                }
            }
        }
    }

    if (message != 0) Text(stringResource(message),
        Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    TextButton(enabled = !busy && plan == null, onClick = {
        message = 0
        busy = true
        scope.launch {
            try {
                plan = withContext(Dispatchers.IO) { backups.preview(owner,child.id) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                message = R.string.remove_failed
            } finally { busy = false }
        }
    }) { Text(stringResource(R.string.remove_action,child.displayName().trim()), color = MaterialTheme.colorScheme.error) }
    val selected = plan ?: return
    val title = stringResource(R.string.remove_title,selected.child.displayName().trim())
    val secure = manager?.isDeviceSecure == true
    val idle = !busy && challenge == null
    AlertDialog(
        onDismissRequest = { if (idle) plan = null },
        title = { Text(title, maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.remove_details,selected.child.id,selected.points,
                    money(selected.minor),money(selected.debt),selected.pending))
                if (selected.ready) {
                    Text(stringResource(R.string.remove_effect,selected.photos,selected.copies.size))
                    Text(stringResource(if (secure) R.string.remove_auth else R.string.remove_no_lock))
                } else Text(stringResource(R.string.remove_blocked))
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            if (selected.ready && secure) Button(
                enabled = idle, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = {
                    try {
                        // API 29 supports the same system credential prompt without an app-owned PIN.
                        @Suppress("DEPRECATION")
                        val intent = requireNotNull(manager?.createConfirmDeviceCredentialIntent(title,prompt))
                        challenge = selected
                        verify.launch(intent)
                    } catch (_: RuntimeException) {
                        challenge = null
                        plan = null
                        message = R.string.remove_cancelled
                    }
                }) { Text(stringResource(R.string.remove_confirm)) }
        },
        dismissButton = { TextButton(enabled = idle, onClick = { plan = null }) {
            Text(stringResource(R.string.cancel))
        } }
    )
}
