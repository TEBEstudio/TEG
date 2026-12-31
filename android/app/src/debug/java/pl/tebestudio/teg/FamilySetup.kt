package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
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
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(painterResource(R.drawable.brand), stringResource(R.string.app_name), Modifier.height(72.dp))
        Text(stringResource(if (demo) R.string.demo_family else R.string.local_family), style = MaterialTheme.typography.headlineSmall)
        TestVersion()
        Text(stringResource(R.string.local_notice))
        TextButton(onClick = switch) { Text(stringResource(if (demo) R.string.local_family else R.string.open_demo)) }
        if (!demo) {
            OutlinedTextField(name, { name = it }, singleLine = true, label = { Text(stringResource(R.string.family_name)) })
            OutlinedTextField(owner, { owner = it }, singleLine = true, label = { Text(stringResource(R.string.owner_name)) })
            Text(stringResource(R.string.family_currency), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (value in supportedCurrencies) FilterChip(code == value, { code = value }, label = { Text(value) })
            }
        }
        OutlinedTextField(zone, { zone = it }, singleLine = true, label = { Text(stringResource(R.string.zone)) },
            isError = zone !in ZoneId.getAvailableZoneIds())
        if (failed) Text(stringResource(R.string.save_error), color = MaterialTheme.colorScheme.error)
        Button(enabled = settings.valid, onClick = {
            try {
                if (repository.createFamily(DemoProfile.PARENT, settings)) onReady(requireNotNull(repository.family()))
                else failed = true
            } catch (_: SQLiteException) { failed = true }
        }) { Text(stringResource(R.string.confirm_zone)) }
    }
}
