@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package pl.tebestudio.teg

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private fun Topic.title() = when (this) {
    Topic.TASK -> R.string.tasks
    Topic.BANK -> R.string.finance
    Topic.GROWTH -> R.string.growth
    Topic.REPORT -> R.string.reports
}

private fun Notice.message(): Int = when {
    topic == Topic.REPORT -> R.string.notice_summary
    source == "growth/earned" -> R.string.notice_achievement
    topic == Topic.GROWTH -> R.string.notice_reward
    source.startsWith("proposal/") -> R.string.notice_proposal
    source == "interest/post" -> R.string.interest
    source.startsWith("goal/") -> R.string.goals
    else -> when (source.substringAfter('/')) {
        "POSTED","RECEIVED" -> R.string.booked
        "AWAITING_HANDOVER" -> R.string.handover_pending
        "SUBMITTED" -> R.string.submitted
        "APPROVED" -> R.string.approved
        "RETURNED" -> R.string.returned
        "REJECTED" -> R.string.rejected
        "CANCELLED" -> R.string.cancelled
        "EXPIRED" -> R.string.expired
        "PENDING" -> R.string.notice_new
        else -> R.string.notice_update
    }
}

@Composable
internal fun InboxPanel(actor: DemoProfile, store: DemoStore, demo: Boolean, zone: String,
                        onUnread: (Int) -> Unit, openMonth: (Long,String) -> Unit) {
    var inbox by remember(actor) { mutableStateOf(store.inbox(actor)) }
    var unread by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val fmt = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.of(zone))
    fun mark(keys: Set<String>, read: Boolean) {
        try {
            store.markRead(actor,keys,read)
            inbox = store.inbox(actor)
        } catch (_: android.database.sqlite.SQLiteException) { failed = true }
    }
    val pending = inbox.items.filterNot { it.read }
    LaunchedEffect(pending.size) { onUnread(pending.size) }
    Text(stringResource(R.string.notice_count,pending.size), style = MaterialTheme.typography.titleMedium)
    OutlinedButton(onClick = { editing = !editing }) { Text(stringResource(R.string.notice_settings)) }
    if (editing) NoticeEditor(actor,store,demo,inbox.prefs) { inbox = store.inbox(actor) }
    if (failed) Text(stringResource(R.string.save_error), color = MaterialTheme.colorScheme.error)
    FilterChip(unread, { unread = !unread }, label = { Text(stringResource(R.string.notice_filter)) })
    if (pending.isNotEmpty()) TextButton(onClick = { mark(pending.map { it.key }.toSet(),true) }) {
        Text(stringResource(R.string.notice_all))
    }
    val visible = if (unread) pending else inbox.items
    if (visible.isEmpty()) Text(stringResource(if (unread) R.string.notice_empty_filter else R.string.notice_none))
    var limit by remember(unread) { mutableIntStateOf(30) }
    for (item in visible.take(limit)) key(item.key) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp),verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val kind = Kind.values().find { it.name == item.source.substringBefore('/') }
                val category = stringResource(kind?.label() ?: item.topic.title())
                Text(category + " · " + stringResource(item.message()), style = MaterialTheme.typography.titleMedium)
                val suffix = if (item.reference.isEmpty()) "" else " · " + item.reference
                Text(stringResource(R.string.notice_member,item.child) + " · " +
                    fmt.format(Instant.ofEpochMilli(item.at)) + suffix)
                TextButton(onClick = { mark(setOf(item.key),!item.read) }) {
                    Text(stringResource(if (item.read) R.string.notice_unread else R.string.notice_read))
                }
                if (item.topic == Topic.REPORT) OutlinedButton(onClick = {
                    mark(setOf(item.key),true)
                    openMonth(item.child,item.reference)
                }) { Text(stringResource(R.string.notice_open)) }
            }
        }
    }
    if (visible.size > limit) TextButton(onClick = { limit += 30 }) { Text(stringResource(R.string.notice_more)) }
}

@Composable
private fun NoticeEditor(actor: DemoProfile, store: DemoStore, demo: Boolean, prefs: Preferences, refresh: () -> Unit) {
    val context = LocalContext.current
    var topics by remember { mutableStateOf(prefs.topics) }
    var system by remember { mutableStateOf(prefs.system) }
    var from by remember { mutableStateOf(prefs.quietFrom?.toString().orEmpty()) }
    var until by remember { mutableStateOf(prefs.quietTo?.toString().orEmpty()) }
    var interval by remember { mutableStateOf(prefs.everyHours?.toString().orEmpty()) }
    var message by remember { mutableIntStateOf(0) }
    var allowed by remember { mutableStateOf(context.canNotify()) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        allowed = it && context.canNotify()
        system = allowed
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp),verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.notice_hint))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (topic in Topic.values()) {
                    if (actor == DemoProfile.PARENT && topic == Topic.GROWTH) continue
                    FilterChip(topic in topics, {
                        topics = if (topic in topics) topics - topic else topics + topic
                        message = 0
                    }, label = { Text(stringResource(topic.title())) })
                }
            }
            if (!demo) {
                FilterChip(system, {
                    message = 0
                    if (!system && !context.canNotify() && Build.VERSION.SDK_INT >= 33)
                        permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else { system = !system; allowed = context.canNotify() }
                }, label = { Text(stringResource(R.string.notice_system)) })
                if (!allowed || !system) Text(stringResource(R.string.notice_off))
            }
            OutlinedTextField(from, { from = it; message = 0 }, singleLine = true,
                label = { Text(stringResource(R.string.notice_from)) })
            OutlinedTextField(until, { until = it; message = 0 }, singleLine = true,
                label = { Text(stringResource(R.string.notice_to)) })
            if (!demo && actor == DemoProfile.PARENT)
                NumericField(interval,R.string.notice_repeat,tag = "reminder_hours") { interval = it; message = 0 }
            val value = runCatching {
                val format = DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(java.time.format.ResolverStyle.STRICT)
                Preferences(topics,system,from.takeIf { it.isNotBlank() }?.let { LocalTime.parse(it,format) },
                    until.takeIf { it.isNotBlank() }?.let { LocalTime.parse(it,format) },
                    interval.takeIf { it.isNotBlank() }?.toInt()).also { require(it.valid) }
            }.getOrNull()
            if (value == null) Text(stringResource(R.string.notice_invalid),color = MaterialTheme.colorScheme.error)
            Button(enabled = value != null && value != prefs, onClick = {
                try {
                    store.updatePreferences(actor,requireNotNull(value))
                    if (!demo) context.scheduleAlerts(store)
                    refresh()
                    message = R.string.notice_saved
                } catch (_: Exception) { message = R.string.save_error }
            }) { Text(stringResource(R.string.save)) }
            if (message != 0) Text(stringResource(message))
        }
    }
}
