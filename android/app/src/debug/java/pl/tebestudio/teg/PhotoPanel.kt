package pl.tebestudio.teg

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun PhotoMode.label() = when (this) {
    PhotoMode.OFF -> R.string.photo_off
    PhotoMode.OPTIONAL -> R.string.photo_optional
    PhotoMode.REQUIRED -> R.string.photo_required
}

@Composable
fun PhotoSettings(s: DemoAccounts, store: DemoStore, update: SaveAccount) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.photo_retention)) }
    if (!expanded) return
    var input by rememberSaveable(s.work.retentionDays) { mutableStateOf(s.work.retentionDays.toString()) }
    NumericField(input, R.string.photo_days, tag = "photo_days") { input = it }
    Text(stringResource(R.string.photo_warning))
    Text(stringResource(R.string.comment_retention))
    val value = input.toIntOrNull()
    Button(enabled = value != null && value > 0 && value != s.work.retentionDays, onClick = {
        update { store.photoRetention(DemoProfile.PARENT, s, requireNotNull(value)) }
    }) { Text(stringResource(R.string.save)) }
}

@Composable
fun PhotoPreview(actor: DemoProfile, s: DemoAccounts, store: DemoStore, ref: PhotoRef, index: Int) {
    if (!ref.available || !s.child.active) {
        Text(stringResource(R.string.photo_gone))
        return
    }
    var expanded by remember(ref.id) { mutableStateOf(false) }
    val label = stringResource(R.string.photo_view, index + 1)
    OutlinedButton(onClick = { expanded = true }) { Text(label) }
    if (expanded) {
        val bitmap by produceState<android.graphics.Bitmap?>(null, ref.id) {
            value = withContext(Dispatchers.IO) {
                try { store.photo(actor, s.child.id, ref.id)?.let { BitmapFactory.decodeByteArray(it, 0, it.size) } }
                catch (_: android.database.sqlite.SQLiteException) { null }
            }
        }
        AlertDialog(onDismissRequest = { expanded = false }, text = {
            bitmap?.let { Image(it.asImageBitmap(), label, Modifier.fillMaxWidth().heightIn(max = 440.dp)) }
                ?: Text(stringResource(R.string.photo_gone))
        }, confirmButton = {
            TextButton(onClick = { expanded = false }) { Text(stringResource(R.string.close)) }
        })
    }
}

@Composable
fun DraftPhotos(actor: DemoProfile, s: DemoAccounts, store: DemoStore, run: WorkRun, update: SaveAccount) {
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            error = false
            try {
                val result = withContext(Dispatchers.IO) {
                    require(uri.scheme == "content")
                    resolver.openInputStream(uri)?.use { store.attachPhoto(actor, s, run.task, it) }
                }
                if (result == null || result == s) error = true else update { result }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                error = true
            } finally { busy = false }
        }
    }
    Text(stringResource(R.string.photo_count, run.drafts.size, run.photoLimit))
    for ((i, ref) in run.drafts.withIndex()) key(ref.id) {
        PhotoPreview(actor, s, store, ref, i)
        TextButton(enabled = !busy, onClick = { update { store.discardPhoto(actor, s, ref.id) } }) {
            Text(stringResource(R.string.photo_remove))
        }
    }
    if (busy) AlertDialog(onDismissRequest = {}, confirmButton = {},
        text = { Text(stringResource(R.string.photo_busy)) })
    if (error) Text(stringResource(R.string.photo_failed), color = MaterialTheme.colorScheme.error)
    if (run.drafts.size < run.photoLimit) OutlinedButton(enabled = !busy, onClick = {
        try { picker.launch("image/*") } catch (_: android.content.ActivityNotFoundException) { error = true }
    }) { Text(stringResource(R.string.photo_add)) }
}
