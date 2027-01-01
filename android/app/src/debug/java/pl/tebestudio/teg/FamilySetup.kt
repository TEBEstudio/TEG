package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import android.database.sqlite.SQLiteException
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import java.time.ZoneId

@Composable
fun ZoneEditor(repository: FamilyRepository) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var calendar by remember(repository) { mutableStateOf(requireNotNull(repository.calendar())) }
    var failed by remember { mutableStateOf(false) }
    val snapshot = calendar
    snapshot.pending?.let {
        Text(stringResource(R.string.zone_pending, it.zone, it.from.displayDate()))
    }
    TextButton(onClick = { expanded = !expanded }) {
        Text(stringResource(if (expanded) R.string.close else R.string.edit_zone))
    }
    if (!expanded) return
    val planned = snapshot.pending?.zone ?: snapshot.zone
    var zone by rememberSaveable(planned) { mutableStateOf(planned) }
    val valid = zone in ZoneId.getAvailableZoneIds()
    OutlinedTextField(zone, { zone = it }, singleLine = true, isError = !valid,
        label = { Text(stringResource(R.string.zone)) })
    if (!valid) Text(stringResource(R.string.zone_hint))
    if (failed) Text(stringResource(R.string.zone_error), color = MaterialTheme.colorScheme.error)
    fun change(value: String) {
        try {
            failed = !repository.scheduleZone(DemoProfile.PARENT, snapshot, value)
            calendar = requireNotNull(repository.calendar())
            expanded = failed
        } catch (_: SQLiteException) { failed = true }
    }
    Button(enabled = valid && zone != planned, onClick = { change(zone) }) {
        Text(stringResource(R.string.save_from, snapshot.nextMonth.displayDate()))
    }
    if (snapshot.pending != null) OutlinedButton(onClick = { change(snapshot.zone) }) {
        Text(stringResource(R.string.cancel_zone))
    }
}

@Composable
fun TestVersion() {
    Text(stringResource(R.string.test_build, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilySetup(repository: FamilyRepository, demo: Boolean, switch: () -> Unit, onReady: (FamilySettings) -> Unit) {
    BackHandler(demo, switch)
    var name by rememberSaveable { mutableStateOf("") }
    var owner by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("PLN") }
    var zone by rememberSaveable { mutableStateOf(ZoneId.systemDefault().id) }
    var failed by remember { mutableStateOf(false) }
    val settings = if (demo) FamilySettings(stringResource(R.string.demo_family), stringResource(R.string.parent), "PLN", zone)
        else FamilySettings(name, owner, code, zone)
    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding(),contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 540.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.brand), stringResource(R.string.app_name), Modifier.height(72.dp).align(Alignment.CenterHorizontally))
            Text(stringResource(if (demo) R.string.demo_family else R.string.local_family), style = MaterialTheme.typography.headlineSmall)
            TestVersion()
            Text(stringResource(R.string.local_notice))
            TextButton(onClick = switch) { Text(stringResource(if (demo) R.string.local_family else R.string.open_demo)) }
            if (!demo) {
                for (family in listOf(true,false)) {
                    val value = if (family) name else owner
                    val invalid = value.isNotEmpty() && !validText(value,100)
                    OutlinedTextField(value,{ if (family) name = it else owner = it },Modifier.fillMaxWidth(),
                        singleLine = true,isError = invalid,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        label = { Text(stringResource(if (family) R.string.family_name else R.string.owner_name)) })
                    if (invalid) Text(stringResource(R.string.b_name_error),color = MaterialTheme.colorScheme.error)
                }
                Text(stringResource(R.string.family_currency), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (value in supportedCurrencies) FilterChip(code == value, { code = value }, label = { Text(value) })
                }
            }
            val zones = remember { ZoneId.getAvailableZoneIds() }
            OutlinedTextField(zone, { zone = it }, Modifier.fillMaxWidth(),singleLine = true,
                label = { Text(stringResource(R.string.zone)) },isError = zone !in zones)
            if (zone !in zones) {
                Text(stringResource(R.string.zone_hint),color = MaterialTheme.colorScheme.error)
                val choices = remember(zone) {
                    if (zone.trim().length < 2) emptyList()
                    else zones.filter { it.contains(zone.trim(),true) }.sorted().take(4)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (choice in choices) FilterChip(false,{ zone = choice },label = { Text(choice) })
                }
            }
            val device = ZoneId.systemDefault().id
            if (zone != device && device in zones) TextButton(onClick = { zone = device }) {
                Text(stringResource(R.string.b_device_zone))
            }
            if (failed) Text(stringResource(R.string.b_setup_error), color = MaterialTheme.colorScheme.error)
            Button(modifier = Modifier.fillMaxWidth(),enabled = settings.valid, onClick = {
                try {
                    if (repository.createFamily(DemoProfile.PARENT, settings)) onReady(requireNotNull(repository.family()))
                    else failed = true
                } catch (_: SQLiteException) { failed = true }
            }) { Text(stringResource(R.string.confirm_zone)) }
        }
    }
}
