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
    var children by remember(store) { mutableStateOf(store.children()) }
    var parent by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var failed by remember { mutableStateOf(false) }
    fun back() {
        if (selected != null) selected = null else parent = false
        failed = false
    }
    BackHandler(parent || selected != null) { back() }
    key(parent, selected) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(painterResource(R.drawable.brand), stringResource(R.string.app_name), Modifier.height(72.dp))
        Text(stringResource(R.string.demo_family), style = MaterialTheme.typography.titleLarge)
        if (failed) Text(stringResource(R.string.save_error), color = MaterialTheme.colorScheme.error)
        val id = selected
        val roster = children
        fun save(child: Child) {
            try {
                failed = !store.saveChild(DemoProfile.PARENT, roster, child)
                children = store.children()
            } catch (_: SQLiteException) { failed = true }
        }
        if (id == null) {
            if (parent) {
                TextButton(onClick = { back() }) { Text(stringResource(R.string.switch_profile)) }
                Text(stringResource(R.string.manage_children), style = MaterialTheme.typography.titleLarge)
                if (roster.size < 10) ChildEditor(save = ::save)
            } else Button(onClick = { parent = true }) { Text(stringResource(R.string.parent)) }
            for (child in roster) key(child) {
                if (child.active || parent) Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Button(onClick = { selected = child.id }) { Text(child.displayName()) }
                        if (parent) {
                            ChildEditor(child, ::save)
                            TextButton(onClick = { save(child.copy(active = !child.active)) }) {
                                Text(stringResource(if (child.active) R.string.deactivate else R.string.reactivate))
                            }
                        }
                    }
                }
            }
            return@Column
        }
        val actor = if (parent) DemoProfile.PARENT else DemoProfile.child(id)
        var accounts by remember(store, id) { mutableStateOf(store.read(id)) }
        val snapshot = accounts
        TextButton(onClick = { back() }) { Text(stringResource(R.string.switch_profile)) }
        Text(stringResource(actor.label()), style = MaterialTheme.typography.titleMedium)
        Text(snapshot.child.displayName(), style = MaterialTheme.typography.headlineSmall)
        fun update(write: () -> DemoAccounts) {
            try {
                accounts = write()
                failed = accounts == snapshot
            } catch (_: SQLiteException) { failed = true }
        }
        if (!snapshot.child.active) Text(stringResource(R.string.inactive))
        if (snapshot.child.active) for (task in DemoTask.values()) {
            val state = snapshot.family.state(task)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    val title = snapshot.catalog[task]?.title ?: stringResource(if (task == DemoTask.PLANTS) R.string.plants else R.string.table_task)
                    val reward = snapshot.catalog[task]?.reward ?: task.points
                    Text(title)
                    Text(stringResource(R.string.reward, reward))
                    val (label, action) = when (state) {
                        TaskState.AVAILABLE -> R.string.available to R.string.start_task
                        TaskState.ACTIVE -> R.string.active to R.string.submit_task
                        TaskState.SUBMITTED -> R.string.submitted to R.string.approve
                        TaskState.RETURNED -> R.string.returned to R.string.resume_task
                        TaskState.REJECTED -> R.string.rejected to R.string.reject_task
                        TaskState.APPROVED -> R.string.approved to R.string.approve
                    }
                    Text(stringResource(label))
                    snapshot.notes[task]?.let { Text(it) }
                    if (actor == DemoProfile.PARENT && state == TaskState.AVAILABLE) {
                        CatalogEditor(title, reward) { item -> update { store.edit(actor, task, item, snapshot) } }
                    }
                    if (actor == DemoProfile.PARENT && state == TaskState.SUBMITTED) {
                        ReviewActions { review, reason -> update { store.act(actor, task, snapshot, review, reason) } }
                    }
                    if (snapshot.family.advance(actor, task) != snapshot.family) {
                        Button(onClick = { update { store.act(actor, task, snapshot) } }) { Text(stringResource(action)) }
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
        if (snapshot.child.active && snapshot.exchangeEvent(actor) != null) {
            Button(onClick = { update { store.act(actor, null, snapshot) } }) {
                Text(stringResource(if (!parent) R.string.request_exchange else R.string.accept_exchange))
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
    }
    }
}

private fun DemoProfile.label() = if (childId != null) R.string.child else R.string.parent

@Composable
private fun ReviewActions(save: (Review, String) -> Unit) {
    var reason by rememberSaveable { mutableStateOf("") }
    OutlinedTextField(reason, { reason = it }, label = { Text(stringResource(R.string.reason)) })
    for ((review, label) in listOf(Review.RETURN to R.string.return_task, Review.REJECT to R.string.reject_task)) {
        TextButton(onClick = { save(review, reason) }, enabled = validText(reason, 1000)) { Text(stringResource(label)) }
    }
}

@Composable
private fun CatalogEditor(title: String, reward: Long, save: (CatalogItem) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    if (!editing) {
        TextButton(onClick = { editing = true }) { Text(stringResource(R.string.edit_task)) }
        return
    }
    var name by rememberSaveable { mutableStateOf(title) }
    var points by rememberSaveable { mutableStateOf(reward.toString()) }
    OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.task_title)) })
    OutlinedTextField(points, { points = it }, label = { Text(stringResource(R.string.points_label)) })
    val value = points.toLongOrNull()
    Button(onClick = { save(CatalogItem(name, requireNotNull(value))); editing = false },
        enabled = validText(name, 100) && value != null && value in 0..1_000_000) {
        Text(stringResource(R.string.save))
    }
}
