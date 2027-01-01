package pl.tebestudio.teg

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider

@Composable
fun FamilyEntry() {
    val activity = LocalContext.current as ComponentActivity
    val lab = remember(activity) { ViewModelProvider(activity)[LabModel::class.java] }
    val dark = isSystemInDarkTheme()
    LaunchedEffect(dark) {
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    BackHandler(lab.role != null) { lab.select(null) }
    val colors = if (dark) darkColorScheme(primary = Color(0xFF78D9B3),onPrimary = Color(0xFF11392F))
        else lightColorScheme(primary = Color(0xFF146B50),background = Color(0xFFF3F6F4))
    MaterialTheme(colorScheme = colors) {
        Surface(modifier = Modifier.fillMaxSize(),color = colors.background) {
            key(lab.role) {
                Column(Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    Column(Modifier.widthIn(max = 520.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(androidx.compose.ui.res.painterResource(R.drawable.brand),null,Modifier.width(64.dp))
                            Text(stringResource(R.string.lab_info),color = colors.primary,style = MaterialTheme.typography.labelLarge)
                        }
                        Text(stringResource(when (lab.role) {
                            LabRole.OWNER -> R.string.lab_owner
                            LabRole.CHILD -> R.string.lab_child
                            null -> R.string.lab_title
                        }),Modifier.semantics { heading() },style = MaterialTheme.typography.headlineMedium)
                        if (lab.busy) {
                            val pending = stringResource(R.string.lab_pending)
                            LinearProgressIndicator(Modifier.fillMaxWidth().semantics { contentDescription = pending })
                        }
                        val m = lab.message
                        if (m != 0) Text(stringResource(m),Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (m in listOf(R.string.lab_denied,R.string.lab_failed,R.string.lab_invalid,
                                    R.string.lab_err_owner)) colors.error else colors.primary)
                        when (lab.role) {
                            null -> {
                                Text(stringResource(R.string.lab_tip))
                                Action(R.string.lab_owner,true) { lab.select(LabRole.OWNER) }
                                Action(R.string.lab_child,true) { lab.select(LabRole.CHILD) }
                            }
                            LabRole.OWNER -> ParentScreen(lab)
                            LabRole.CHILD -> ChildScreen(lab)
                        }
                        if (lab.role != null) TextButton(enabled = !lab.busy,onClick = { lab.select(null) }) {
                            Text(stringResource(if (lab.account == null && lab.invitation == null)
                                R.string.lab_back else R.string.lab_exit))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Action(label: Int, enabled: Boolean, run: () -> Unit) {
    val focus = LocalFocusManager.current
    Button(enabled = enabled, onClick = { focus.clearFocus(); run() },
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(stringResource(label)) }
}

@Composable
private fun ParentScreen(lab: LabModel) {
    val state = lab.account
    if (state == null) {
        var password by remember { mutableStateOf("") }
        Text(stringResource(R.string.lab_use))
        OutlinedTextField(password,{ password = it.take(40) },Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.lab_pass)) },singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation(),enabled = !lab.busy)
        Action(R.string.lab_signin,!lab.busy && password.length >= 8) { lab.login(password); password = "" }
        return
    }
    Text(stringResource(R.string.lab_profile),style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.lab_count,state.slots.size))
    val code = lab.invitation
    if (code == null) {
        Action(R.string.lab_create,!lab.busy && state.slots.size < 5,lab::issue)
    } else {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val until = lab.validUntil
                var expired by remember(code) { mutableStateOf(!java.time.Instant.now().isBefore(until)) }
                LaunchedEffect(code) {
                    while (!expired) {
                        kotlinx.coroutines.delay(1000)
                        expired = !java.time.Instant.now().isBefore(until)
                    }
                }
                if (expired) Text(stringResource(R.string.qr_expired))
                else {
                    val time = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                        .withZone(java.time.ZoneId.systemDefault()).format(until)
                    Text(stringResource(R.string.qr_until, time), style = MaterialTheme.typography.titleMedium)
                    InvitationImage(code)
                    Text(stringResource(R.string.lab_copy))
                    SelectionContainer { Text(code.payload(),fontFamily = FontFamily.Monospace,style = MaterialTheme.typography.titleMedium) }
                }
                TextButton(enabled = !lab.busy,onClick = lab::cancel) { Text(stringResource(R.string.lab_cancel)) }
            }
        }
    }
    Action(R.string.lab_refresh,!lab.busy,lab::refresh)
    var selected by remember(state) { mutableStateOf<PairingLab.Slot?>(null) }
    for (device in state.slots) {
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text(stringResource(R.string.lab_slot,device.number),style = MaterialTheme.typography.titleMedium)
                OutlinedButton(enabled = !lab.busy,onClick = { selected = device }) {
                    Text(stringResource(R.string.lab_remove))
                }
            }
        }
    }
    selected?.let { slot ->
        AlertDialog(onDismissRequest = { selected = null },
            text = { Text(stringResource(R.string.lab_confirm,slot.number)) },
            dismissButton = { TextButton(onClick = { selected = null }) { Text(stringResource(R.string.lab_back)) } },
            confirmButton = { Button(onClick = { selected = null; lab.remove(slot) }) { Text(stringResource(R.string.lab_remove)) } })
    }
}

@Composable
private fun ChildScreen(lab: LabModel) {
    if (lab.invitation != null) {
        Text(stringResource(R.string.lab_session))
        Action(if (lab.connected) R.string.lab_verify else R.string.lab_retry,!lab.busy,lab::verify)
    } else {
        var child by remember { mutableStateOf("") }
        var input by remember { mutableStateOf("") }
        var scanned by remember { mutableStateOf(false) }
        Text(stringResource(R.string.lab_code_to_child))
        OutlinedTextField(child,{ child = it.take(100) },Modifier.fillMaxWidth(),singleLine = true,
            label = { Text(stringResource(R.string.lab_name)) },enabled = !lab.busy)
        ScanInvitation(!lab.busy) { input = it; scanned = true }
        if (scanned) Text(stringResource(R.string.qr_scanned),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(input,{ if (it.length <= 150) { input = it; scanned = false } },Modifier.fillMaxWidth(),minLines = 2,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii,autoCorrectEnabled = false),
            label = { Text(stringResource(R.string.lab_code)) },enabled = !lab.busy)
        Action(R.string.lab_join,!lab.busy && input.isNotBlank() && child.isNotBlank()) { scanned = false; lab.join(input,child) }
    }
}
