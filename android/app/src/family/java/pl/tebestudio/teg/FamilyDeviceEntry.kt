package pl.tebestudio.teg

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun FamilyEntry() = PracticeTheme {
    val activity = LocalContext.current as ComponentActivity
    val model = remember(activity) { ViewModelProvider(activity)[DeviceModel::class.java] }
    // Do not leave an invitation or a child's balances visible in recent apps.
    DisposableEffect(activity) {
        val secure = android.view.WindowManager.LayoutParams.FLAG_SECURE
        activity.window.addFlags(secure)
        onDispose { activity.window.clearFlags(secure) }
    }
    LaunchedEffect(model) {
        activity.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                model.refresh()
                delay(if (model.invite != null) 8000L else 18000L)
            }
        }
    }
    when {
        model.childMode || !model.started -> DeviceHome(model)
        else -> {
            BackHandler(enabled = model.store.family() == null) { model.started = false }
            CompositionLocalProvider(
                DeviceRevision provides model.revision,
                DeviceActions provides { child -> DevicePanel(model,child) }
            ) { LocalWorkspace(model.store) }
        }
    }
}

@Composable
private fun DeviceHome(model: DeviceModel) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.device_warning),style = MaterialTheme.typography.bodyMedium)
        if (model.error != 0) Text(stringResource(model.error),color = MaterialTheme.colorScheme.error)
        if (!model.childMode) {
            Button(onClick = { model.started = true },enabled = !model.busy,modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.device_parent))
            }
        }
        val view = model.view
        if (view == null && (!model.childMode || model.error == R.string.device_denied)) {
            Text(stringResource(R.string.device_join), style = MaterialTheme.typography.titleLarge)
            ScanInvitation(!model.busy, { ChildInvitation.parse(it,PairingLab.PROJECT) != null }, model::join)
        }
        if (model.childMode) OutlinedButton(onClick = model::refresh,enabled = !model.busy) {
            Text(stringResource(R.string.device_refresh))
        }
        if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (model.childMode && view != null) ChildScreen(model,view)
    }
}

@Composable
private fun DevicePanel(model: DeviceModel, child: Child): Boolean {
    if (!child.active) return true
    val id = model.linked.singleOrNull { it.localId() == child.id }
    val qr = model.invite
    var expanded by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    OutlinedButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.device_panel)) }
    if (id != null) Text(stringResource(R.string.device_linked),style = MaterialTheme.typography.bodySmall)
    if (expanded || (id != null && qr?.child == id)) {
        Text(stringResource(R.string.device_warning))
        if (model.error != 0) Text(stringResource(model.error),color = MaterialTheme.colorScheme.error)
        val slots = model.accounts[id]?.slots
        if (qr != null && qr.child == id) {
            var seconds by remember(qr) { mutableLongStateOf(0L) }
            LaunchedEffect(qr) {
                while (isActive) {
                    seconds = (model.expires - System.currentTimeMillis()) / 1000
                    if (seconds <= 0L) break
                    delay(1000)
                }
            }
            if (seconds > 0) {
                Text(stringResource(R.string.device_expiry,seconds))
                InvitationImage(qr)
            } else Text(stringResource(R.string.device_expired))
            Button(enabled = !model.busy,onClick = model::cancelCode) { Text(stringResource(R.string.device_cancel)) }
        } else if (qr == null && slots.orEmpty().size < 5) {
            if (!model.signedIn) OutlinedTextField(password,{ password = it.trim() },
                singleLine = true,visualTransformation = PasswordVisualTransformation(),
                label = { Text(stringResource(R.string.device_password)) })
            Button(enabled = !model.busy && (model.signedIn || password.isNotBlank()),onClick = {
                model.issue(child,password)
                password = ""
            }) { Text(stringResource(R.string.device_issue)) }
        }
        if (id != null) {
            for (slot in slots.orEmpty()) key(slot.uid) {
                var confirm by remember { mutableStateOf(false) }
                val label = stringResource(R.string.device_revoke,slot.number)
                OutlinedButton(onClick = { confirm = true },enabled = !model.busy) { Text(label) }
                if (confirm) AlertDialog(onDismissRequest = { confirm = false },
                    title = { Text(child.name) },confirmButton = {
                        Button(enabled = !model.busy,onClick = { confirm = false; model.revoke(id,slot) }) { Text(label) }
                    },dismissButton = {
                        TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) }
                    })
            }
            if (slots?.isEmpty() == true && qr?.child != id)
                TextButton(onClick = { model.unlink(id) },enabled = !model.busy) { Text(stringResource(R.string.device_stop)) }
            TextButton(onClick = model::refresh,enabled = !model.busy) { Text(stringResource(R.string.device_refresh)) }
        }
        if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
    return id == null && !model.busy
}

@Composable
private fun ChildScreen(model: DeviceModel, view: SharedView) {
    val body = view.body
    Text(body.getString("name"),style = MaterialTheme.typography.headlineMedium)
    CompositionLocalProvider(LocalCurrency provides body.getString("currency")) {
        Text(stringResource(R.string.balances,body.getLong("points"),money(body.getLong("minor"))),
            style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.device_status,money(body.getLong("available"))))
        ChildBank(model,view)
        val goals = body.getJSONArray("goals")
        if (goals.length() > 0) Text(stringResource(R.string.device_goals), style = MaterialTheme.typography.titleMedium)
        for (i in 0 until goals.length()) {
            val goal = goals.getJSONObject(i)
            Text(goal.getString("title") + " • " + stringResource(R.string.device_progress,
                money(goal.getLong("progress")),money(goal.getLong("target"))))
        }
    }
    when (view.status) {
        "PENDING" -> Text(stringResource(R.string.device_pending))
        "REFUSED" -> Text(stringResource(R.string.device_refused),color = MaterialTheme.colorScheme.error)
    }
    for (i in 0 until view.tasks.length()) {
        val task = view.tasks.getJSONObject(i)
        val id = task.getString("id")
        key(id,task.getString("state")) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp),verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(DemoTask.valueOf(id).title(task.getString("title")),style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(TaskState.valueOf(task.getString("state")).label()) + " • " +
                        stringResource(R.string.device_rate,task.getLong("rate")))
                    for (field in listOf("description","feedback")) {
                        val value = task.getString(field)
                        if (value.isNotBlank()) Text(value)
                    }
                    val actions = task.getJSONArray("actions")
                    for (n in 0 until actions.length()) {
                        val action = actions.getString(n)
                        var note by remember(action) { mutableStateOf("") }
                        if (action == "SUBMIT") OutlinedTextField(note,{ if (it.length <= 1000) note = it },
                            label = { Text(stringResource(R.string.device_note)) })
                        val label = when (action) {
                            "START" -> R.string.device_start
                            "SUBMIT" -> R.string.device_submit
                            else -> R.string.device_withdraw
                        }
                        OutlinedButton(enabled = !model.busy && view.status != "PENDING",
                            onClick = { model.send(id,action,note.trim()) }) { Text(stringResource(label)) }
                    }
                }
            }
        }
    }
}
