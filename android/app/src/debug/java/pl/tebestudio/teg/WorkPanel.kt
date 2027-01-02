@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.ui.ExperimentalComposeUiApi::class)

package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

internal fun TaskState.label() = when (this) {
    TaskState.ACTIVE -> R.string.active
    TaskState.AVAILABLE -> R.string.available
    TaskState.RETURNED -> R.string.returned
    TaskState.SUBMITTED -> R.string.submitted
    TaskState.REJECTED -> R.string.rejected
    TaskState.APPROVED -> R.string.approved
    TaskState.CANCELLED -> R.string.cancelled
    TaskState.EXPIRED -> R.string.expired
}

private fun Window.label() = when (this) {
    Window.DAY -> R.string.work_day
    Window.WEEK -> R.string.work_week
    Window.MONTH -> R.string.work_month
}

@Composable
fun DemoTask.title(value: String) = value.ifBlank {
    stringResource(if (this == DemoTask.PLANTS) R.string.plants else R.string.table_task)
}

@Composable
fun WorkPanel(actor: DemoProfile, s: DemoAccounts, store: DemoStore, zone: String, update: SaveAccount) {
    val owner = actor == DemoProfile.PARENT
    var section by rememberSaveable { mutableIntStateOf(0) }
    val pending = s.work.runs.count { it.state == TaskState.SUBMITTED }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(section == 0, { section = 0 }, label = { Text(stringResource(R.string.work_catalog)) })
        FilterChip(section == 1, { section = 1 }, label = { Text(stringResource(R.string.work_queue, pending)) })
        FilterChip(section == 2, { section = 2 }, label = { Text(stringResource(R.string.work_history)) })
        FilterChip(section == 3, { section = 3 }, label = {
            Text(stringResource(R.string.proposals, s.work.proposals.count { it.pending }))
        })
    }
    var query by rememberSaveable(section) { mutableStateOf("") }
    if (section != 3 || !s.child.active) OutlinedTextField(query,{ query = it },singleLine = true,
        label = { Text(stringResource(R.string.nav_find_task)) }, modifier = Modifier.fillMaxWidth().semantics { testTagsAsResourceId = true }.testTag("work_search"))
    val term = query.trim()
    var found = false
    if (section == 2 || !s.child.active) {
        if (s.work.runs.isEmpty()) Text(stringResource(R.string.work_empty))
        var limit by rememberSaveable(term,s.revision) { mutableIntStateOf(20) }
        var shown = 0
        for (run in s.work.runs.asReversed()) {
            if (run.task.title(run.title).contains(term,true) || run.description.contains(term,true) ||
                run.steps.any { it.note.contains(term,true) }) {
                found = true
                if (++shown > limit) break
                key(run.id) { WorkHistory(run, zone, actor, s, store, update) }
            }
        }
        if (shown > limit) OutlinedButton(onClick = { limit += 20 }) { Text(stringResource(R.string.b_more)) }
        if (!found && s.work.runs.isNotEmpty()) Text(stringResource(R.string.nav_unavailable))
        return
    }
    if (section == 3) {
        ProposalPanel(actor, s, store, update)
        return
    }
    if (section == 1 && pending == 0) Text(stringResource(R.string.work_empty))
    if (owner && section == 0) RuleEditor(null) { rule -> update { store.defineTask(actor, s, null, rule) } }
    val tasks = (s.work.rules.keys.reversed() + DemoTask.values()).distinct()
        .sortedByDescending { s.family.state(it).open }
    for (task in tasks) {
        val run = s.work.open(task)
        if (section == 0 || run?.state == TaskState.SUBMITTED) {
            val rule = s.work.rules[task] ?: WorkRule(task.title(s.catalog[task]?.title.orEmpty()), s.rateFor(task))
            val title = task.title(run?.title ?: rule.title)
            val description = run?.description ?: rule.description
            if (!title.contains(term,true) && !description.contains(term,true)) continue
            found = true
            key(task.name) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(title, style = MaterialTheme.typography.titleLarge)
                        if (description.isNotBlank()) Text(description)
                        Text(stringResource(R.string.reward, run?.rate ?: s.rateFor(task)))
                        val mode = run?.mode ?: rule.photos
                        if (mode != PhotoMode.OFF) Text(stringResource(mode.label()))
                        if (run == null) {
                            rule.limit?.let { Text(stringResource(R.string.quota_summary, it, stringResource(rule.window.label()),
                                stringResource(if (rule.shared) R.string.work_shared else R.string.work_personal))) }
                            if (rule.exclusive) Text(stringResource(R.string.work_exclusive))
                            Text(stringResource(R.string.work_duration, rule.minutes ?: MAX_WORK_MINUTES))
                            if (task in s.work.blocked) Text(stringResource(R.string.work_busy))
                            if (task in s.work.full) Text(stringResource(R.string.work_full))
                        } else {
                            Text(stringResource(run.state.label()), style = MaterialTheme.typography.titleMedium)
                            if (run.state == TaskState.ACTIVE) ActiveTime(run)
                            run.maxMillis?.let { Text(stringResource(R.string.work_duration, it / 60000)) }
                            if (run.free) Text(stringResource(R.string.work_unpaid))
                            run.steps.lastOrNull()?.note?.takeIf { it.isNotBlank() }?.let { Text(it) }
                        }
                        if (owner && section == 0 && s.work.proposals.none { it.task == task }) {
                            RuleEditor(rule) { edited -> update { store.defineTask(actor, s, task, edited) } }
                            if (task in s.work.rules) IndividualRate(s, task, store, update)
                        }
                        key(run?.id, run?.state, s.revision) {
                            if (run?.state == TaskState.SUBMITTED) {
                                run.photos.filter { it.submission == run.steps.last().event }.forEachIndexed { i, photo ->
                                    PhotoPreview(actor, s, store, photo, i)
                                }
                            }
                            WorkActions(actor, task, run, s, store, update)
                        }
                    }
                }
            }
        }
    }
    if (!found && term.isNotEmpty() && (section == 0 || pending > 0)) Text(stringResource(R.string.nav_unavailable))
    if (owner && section == 0) PhotoSettings(s, store, update)
}

@Composable
internal fun WorkActions(actor: DemoProfile, task: DemoTask, run: WorkRun?, s: DemoAccounts,
                        store: DemoStore, update: SaveAccount) {
    var note by rememberSaveable { mutableStateOf("") }
    if (actor == DemoProfile.PARENT) {
        if (run == null) return
        val reviewable = run.state == TaskState.SUBMITTED
        if (reviewable) {
            var reward by rememberSaveable { mutableStateOf(run.rate.toString()) }
            if (!run.free) NumericField(reward, R.string.points_label, tag = "work_award") { reward = it }
            val value = reward.toLongOrNull()
            Button(enabled = value != null && value in 0..1_000_000, onClick = {
                update { store.act(actor, task, s, award = value) }
            }) { Text(stringResource(R.string.approve)) }
        }
        OutlinedTextField(note, { note = it }, label = { Text(stringResource(R.string.reason)) })
        for ((review, label) in listOf(Review.RETURN to R.string.return_task, Review.REJECT to R.string.reject_task,
            Review.CANCEL to R.string.work_cancel)) {
            if (reviewable || review == Review.CANCEL) TextButton(enabled = validText(note, 1000),
                onClick = { update { store.act(actor, task, s, review, note) } }) { Text(stringResource(label)) }
        }
        return
    }
    if (run?.state == TaskState.ACTIVE) {
        if (run.mode != PhotoMode.OFF) DraftPhotos(actor, s, store, run, update)
        OutlinedTextField(note, { note = it }, label = { Text(stringResource(R.string.work_comment)) },
            modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("work_comment"))
        Button(enabled = run.canSubmit && (note.isBlank() || validText(note, 1000)),
            onClick = { update { store.act(actor, task, s, note = note) } }) { Text(stringResource(R.string.submit_task)) }
    } else if (run == null || run.state == TaskState.RETURNED) {
        val free = run == null && task in s.work.full
        val busy = TaskState.ACTIVE in s.family.states.values || (run == null && task in s.work.blocked)
        var agreed by rememberSaveable { mutableStateOf(false) }
        if (free) FilterChip(agreed, { agreed = !agreed }, label = { Text(stringResource(R.string.accept_unpaid)) })
        Button(enabled = !busy && (!free || agreed), onClick = { update { store.act(actor, task, s, unpaid = free) } }) {
            Text(stringResource(if (run == null) R.string.start_task else R.string.resume_task))
        }
    }
    if (run != null) OutlinedButton(onClick = { update { store.act(actor, task, s, Review.CANCEL) } }) {
        Text(stringResource(R.string.work_withdraw))
    }
}

@Composable
private fun RuleEditor(rule: WorkRule?, save: (WorkRule) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    if (!editing) {
        OutlinedButton(onClick = { editing = true }) {
            Text(stringResource(if (rule == null) R.string.new_task else R.string.edit_task))
        }
        return
    }
    var name by rememberSaveable { mutableStateOf(rule?.title.orEmpty()) }
    var desc by rememberSaveable { mutableStateOf(rule?.description.orEmpty()) }
    var points by rememberSaveable { mutableStateOf(rule?.points?.toString().orEmpty()) }
    var count by rememberSaveable { mutableStateOf(rule?.limit?.toString().orEmpty()) }
    var duration by rememberSaveable { mutableStateOf(rule?.minutes?.toString().orEmpty()) }
    var period by rememberSaveable { mutableStateOf(rule?.window ?: Window.DAY) }
    var shared by rememberSaveable { mutableStateOf(rule?.shared == true) }
    var exclusive by rememberSaveable { mutableStateOf(rule?.exclusive == true) }
    Text(stringResource(R.string.work_policy))
    OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.task_title)) },
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("work_title"))
    OutlinedTextField(desc, { desc = it }, label = { Text(stringResource(R.string.work_desc)) })
    NumericField(points, R.string.points_label, tag = "work_points") { points = it }
    NumericField(count, R.string.work_count, tag = "work_count") { count = it }
    if (count.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (p in Window.values()) FilterChip(period == p, { period = p }, label = { Text(stringResource(p.label())) })
        }
        FilterChip(shared, { shared = !shared }, label = { Text(stringResource(R.string.work_shared)) })
    }
    FilterChip(exclusive, { exclusive = !exclusive }, label = { Text(stringResource(R.string.work_exclusive)) })
    NumericField(duration, R.string.work_minutes) { duration = it }
    var mode by rememberSaveable { mutableStateOf(rule?.photos ?: PhotoMode.OFF) }
    var limit by rememberSaveable { mutableStateOf((rule?.photoLimit ?: 3).toString()) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (choice in PhotoMode.values()) FilterChip(mode == choice, { mode = choice },
            label = { Text(stringResource(choice.label())) })
    }
    if (mode != PhotoMode.OFF) NumericField(limit, R.string.photo_limit) { limit = it }
    val item = WorkRule(name, points.toLongOrNull() ?: -1, desc,
        if (count.isEmpty()) null else count.toIntOrNull() ?: -1, period, shared, exclusive,
        if (duration.isEmpty()) null else duration.toIntOrNull() ?: -1, mode,
        if (mode == PhotoMode.OFF) 3 else limit.toIntOrNull() ?: 0)
    if (!item.valid) Text(stringResource(R.string.work_invalid))
    Button(enabled = item.valid && item != rule, onClick = { save(item); editing = false }) {
        Text(stringResource(R.string.save_task))
    }
    TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
}

@Composable
private fun IndividualRate(s: DemoAccounts, task: DemoTask, store: DemoStore, update: SaveAccount) {
    val current = s.work.overrides[task]
    var expanded by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.work_rate)) }
    if (!expanded) return
    var input by rememberSaveable(current) { mutableStateOf(current?.toString().orEmpty()) }
    NumericField(input, R.string.points_label) { input = it }
    val value = input.toLongOrNull()
    Button(enabled = value != null && value in 0..1_000_000 && value != current, onClick = {
        update { store.taskRate(DemoProfile.PARENT, s, task, value) }
    }) { Text(stringResource(R.string.save)) }
    if (current != null) TextButton(onClick = { update { store.taskRate(DemoProfile.PARENT, s, task, null) } }) {
        Text(stringResource(R.string.work_default))
    }
}

@Composable
internal fun WorkHistory(run: WorkRun, zone: String, actor: DemoProfile, s: DemoAccounts,
                        store: DemoStore, update: SaveAccount) {
    val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.of(zone))
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(run.task.title(run.title), style = MaterialTheme.typography.titleMedium)
            val seconds = run.spent / 1000
            Text(stringResource(R.string.work_summary, run.id, seconds / 60, seconds % 60, run.awarded))
            for (step in run.steps) {
                val date = step.at?.let { formatter.format(Instant.ofEpochMilli(it)) }.orEmpty()
                Text(stringResource(R.string.work_step, date, stringResource(step.state.label())))
                if (step.note.isNotEmpty()) Text(stringResource(
                    if (step.byParent) R.string.parent_comment else R.string.child_comment, step.note))
                run.photos.filter { it.submission == step.event }.forEachIndexed { i, photo ->
                    PhotoPreview(actor, s, store, photo, i)
                }
            }
            if (actor.childId == s.child.id && !run.state.open && run.drafts.isNotEmpty()) {
                Text(stringResource(R.string.photo_count, run.drafts.size, run.photoLimit))
                run.drafts.forEachIndexed { i, photo ->
                    PhotoPreview(actor, s, store, photo, i)
                    TextButton(onClick = { update { store.discardPhoto(actor, s, photo.id) } }) {
                        Text(stringResource(R.string.photo_remove))
                    }
                }
            }
        }
    }
}
