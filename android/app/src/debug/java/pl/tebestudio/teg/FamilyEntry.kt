package pl.tebestudio.teg

import android.database.sqlite.SQLiteException
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency

@Composable
fun FamilyEntry() {
    val context = LocalContext.current
    val store = remember(context) { DemoStore(context) }
    DisposableEffect(store) { onDispose { store.close() } }
    var accounts by remember(store) { mutableStateOf(store.read()) }
    var profile by rememberSaveable { mutableStateOf<DemoProfile?>(null) }
    var failed by remember { mutableStateOf(false) }
    BackHandler(profile != null) { profile = null }
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(painterResource(R.drawable.brand), stringResource(R.string.app_name), Modifier.height(72.dp))
        Text(stringResource(R.string.demo_family), style = MaterialTheme.typography.titleLarge)
        val actor = profile
        if (actor == null) {
            for (p in DemoProfile.values()) {
                Button(onClick = { profile = p }) { Text(stringResource(p.label())) }
            }
            return@Column
        }
        Text(stringResource(actor.label()), style = MaterialTheme.typography.headlineSmall)
        val snapshot = accounts
        val apply: (DemoTask?) -> Unit = { task ->
            try {
                accounts = store.act(actor, task, snapshot)
                failed = false
            } catch (_: SQLiteException) { failed = true }
        }
        if (failed) Text(stringResource(R.string.save_error))
        for (task in DemoTask.values()) {
            val state = snapshot.family.state(task)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(if (task == DemoTask.PLANTS) R.string.plants else R.string.table_task))
                    Text(stringResource(R.string.reward, task.points))
                    val (label, action) = when (state) {
                        TaskState.AVAILABLE -> R.string.available to R.string.start_task
                        TaskState.ACTIVE -> R.string.active to R.string.submit_task
                        TaskState.SUBMITTED -> R.string.submitted to R.string.approve
                        TaskState.APPROVED -> R.string.approved to R.string.approve
                    }
                    Text(stringResource(label))
                    if (snapshot.family.advance(actor, task) != snapshot.family) {
                        Button(onClick = { apply(task) }) { Text(stringResource(action)) }
                    }
                }
            }
        }
        val currency = NumberFormat.getCurrencyInstance().apply { currency = Currency.getInstance("PLN") }
        Text(stringResource(R.string.balances, snapshot.points, currency.format(BigDecimal.valueOf(snapshot.minor, 2))))
        when (snapshot.exchange) {
            Exchange.REQUESTED -> Text(stringResource(R.string.pending_exchange))
            Exchange.POSTED -> Text(stringResource(R.string.posted_exchange))
            Exchange.NONE -> Unit
        }
        if (snapshot.exchangeEvent(actor) != null) {
            Button(onClick = { apply(null) }) {
                Text(stringResource(if (actor == DemoProfile.CHILD) R.string.request_exchange else R.string.accept_exchange))
            }
        }
        if (snapshot.history.isNotEmpty()) {
            Text(stringResource(R.string.history), style = MaterialTheme.typography.titleMedium)
            for (event in snapshot.history.asReversed()) {
                val label = when (event.source) {
                    "exchange/post" -> R.string.exchange_record
                    "PLANTS/APPROVED" -> R.string.plants
                    "TABLE/APPROVED" -> R.string.table_task
                    else -> continue
                }
                Text(stringResource(R.string.history_row, stringResource(label), event.points,
                    currency.format(BigDecimal.valueOf(event.minor, 2))))
            }
        }
        TextButton(onClick = { profile = null }) { Text(stringResource(R.string.switch_profile)) }
    }
}

private fun DemoProfile.label() = if (this == DemoProfile.CHILD) R.string.child else R.string.parent
