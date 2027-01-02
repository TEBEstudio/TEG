package pl.tebestudio.teg

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date

@Composable
private fun FounderPassword(model: DeviceModel, action: Int, submit: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    OutlinedTextField(password,{ password = it.trim() },modifier = Modifier.fillMaxWidth(),
        singleLine = true,enabled = !model.busy,visualTransformation = PasswordVisualTransformation(),
        label = { Text(stringResource(R.string.device_password)) })
    Button(enabled = password.isNotEmpty() && !model.busy,onClick = {
        submit(password)
        password = ""
    }) { Text(stringResource(action)) }
}

@Composable
internal fun OnlineSetup(model: DeviceModel) {
    BackHandler { model.leaveSetup() }
    if (model.authenticated && !model.existing) {
        FamilySetup(model.store,online = model::openFamily,busy = model.busy,heading = R.string.cloud_create) {}
        return
    }
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.cloud_heading),style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.device_warning))
        if (model.authenticated) {
            Text(stringResource(R.string.cloud_found))
            Button(enabled = !model.busy,onClick = { model.openFamily(null) }) {
                Text(stringResource(R.string.cloud_open))
            }
        } else {
            Text(stringResource(R.string.cloud_explain))
            FounderPassword(model,R.string.cloud_check,model::identify)
        }
        if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (model.error != 0) Text(stringResource(model.error),color = MaterialTheme.colorScheme.error)
        TextButton(enabled = !model.busy,onClick = model::leaveSetup) { Text(stringResource(R.string.lab_back)) }
    }
}

@Composable
internal fun FamilyStatus(model: DeviceModel) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp),verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (model.error != 0) Text(stringResource(model.error),color = MaterialTheme.colorScheme.error)
            if (model.shared) {
                val time = if (model.lastSync > 0) DateFormat.getTimeInstance().format(Date(model.lastSync)) else "—"
                Text(stringResource(R.string.cloud_status,time),style = MaterialTheme.typography.bodyMedium)
                TextButton(enabled = !model.busy,onClick = model::refresh) { Text(stringResource(R.string.device_refresh)) }
            } else {
                Text(stringResource(R.string.cloud_migrate))
                if (model.signedIn) Button(enabled = !model.busy,onClick = { model.connectLocal("") }) {
                    Text(stringResource(R.string.cloud_connect))
                } else FounderPassword(model,R.string.cloud_connect,model::connectLocal)
            }
            if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
}
