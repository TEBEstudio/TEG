@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

internal fun ReviewType.label() = when(this) {
    ReviewType.TASK -> R.string.nav_work
    ReviewType.PROPOSAL -> R.string.nav_proposals
    ReviewType.BANK -> R.string.finance
    ReviewType.LOAN -> R.string.loans
    ReviewType.BADGE -> R.string.nav_badges
}

private fun ReviewStatus.label() = when(this) {
    ReviewStatus.READY -> R.string.nav_review
    ReviewStatus.WAITING -> R.string.nav_waiting
    ReviewStatus.HANDOVER -> R.string.handover_pending
}

@Composable
internal fun ProfileCards(accounts: List<DemoAccounts>, page: Page, select: (Long) -> Unit) {
    if (accounts.isEmpty()) Text(stringResource(R.string.first_child))
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 568.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (group in accounts.chunked(columns)) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (s in group) key(s.child.id) {
                    Card(onClick = { select(s.child.id) },modifier = Modifier.weight(1f)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(s.child.displayName(),style = MaterialTheme.typography.titleMedium)
                            if (!s.child.active) Text(stringResource(R.string.inactive))
                            Text(stringResource(R.string.balances,s.points,money(s.minor)),style = MaterialTheme.typography.titleLarge)
                            if (s.outstanding > 0) Text(stringResource(R.string.nav_loan_due,money(s.outstanding)))
                            Text(stringResource(R.string.nav_requests,s.pending.size))
                            Text(stringResource(R.string.work_queue,s.work.runs.count { it.state == TaskState.SUBMITTED }))
                            if (LocalAppearance.current.stats && page == Page.HOME)
                                Text(stringResource(R.string.nav_approved,s.work.runs.count { it.state == TaskState.APPROVED }))
                            Text(stringResource(if (page == Page.HOME) R.string.nav_open else page.label),
                                color = MaterialTheme.colorScheme.primary,style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                if (group.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun FamilyReviews(board: FamilyOverview, open: (ReviewItem) -> Unit) {
    var type by rememberSaveable { mutableStateOf<ReviewType?>(null) }
    var status by rememberSaveable { mutableStateOf<ReviewStatus?>(null) }
    var child by rememberSaveable { mutableStateOf<Long?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    Heading(stringResource(R.string.nav_queue))
    OutlinedTextField(query,{ query = it },singleLine = true,
        label = { Text(stringResource(R.string.nav_filter)) },modifier = Modifier.fillMaxWidth())
    Text(stringResource(R.string.nav_type),Modifier.semantics { heading() })
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(type == null,{ type = null },label = { Text(stringResource(R.string.nav_all)) })
        for (t in ReviewType.values()) FilterChip(type == t,{ type = t },
            label = { Text(stringResource(t.label())) })
    }
    Text(stringResource(R.string.nav_status),Modifier.semantics { heading() })
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(status == null,{ status = null },label = { Text(stringResource(R.string.nav_all)) })
        for (value in ReviewStatus.values()) FilterChip(status == value,{ status = value },
            label = { Text(stringResource(value.label())) })
    }
    Text(stringResource(R.string.nav_pick),Modifier.semantics { heading() })
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(child == null,{ child = null },label = { Text(stringResource(R.string.nav_all)) })
        for (p in board.profiles.filter { it.child.active })
            FilterChip(child == p.child.id,{ child = p.child.id },label = { Text(p.child.displayName()) })
    }
    val matches = board.matching(child,type,status,query)
    if (matches.isEmpty()) Text(stringResource(R.string.nav_queue_empty))
    for (item in matches) key(item.child.id,item.type,item.id) {
        Card(onClick = { open(item) },modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(item.child.displayName(),style = MaterialTheme.typography.titleMedium)
                val label = item.kind?.let { stringResource(it.label()) }
                    ?: item.task?.title(item.name) ?: item.name.ifEmpty { stringResource(item.type.label()) }
                Text(stringResource(R.string.nav_target,label,item.id))
                item.amount?.let { Text(stringResource(R.string.nav_show_amount,money(it))) }
                Text(stringResource(item.status.label()))
                Text(stringResource(R.string.nav_go),color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
internal fun ReviewDetails(s: DemoAccounts, type: ReviewType, id: Long, zone: String, store: DemoStore,
                           update: SaveAccount) {
    val actor = DemoProfile.PARENT
    if (FamilyOverview(listOf(s)).items.none { it.type == type && it.id == id }) {
        Text(stringResource(R.string.nav_item_done),Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        return
    }
    Heading(stringResource(R.string.nav_target,stringResource(type.label()),id))
    when (type) {
        ReviewType.TASK -> {
            val run = s.work.runs.single { it.id == id }
            WorkHistory(run,zone,actor,s,store,update)
            if (run.description.isNotBlank()) Text(run.description)
            Text(stringResource(R.string.reward,run.rate))
            if (run.free) Text(stringResource(R.string.work_unpaid))
            WorkActions(actor,run.task,run,s,store,update)
        }
        ReviewType.PROPOSAL -> ProposalPanel(actor,s,store,update,id)
        ReviewType.BANK -> BankRequests(actor,s,store,update,id)
        ReviewType.LOAN -> LoanPanel(actor,s,store,update,id)
        ReviewType.BADGE -> BadgePanel(actor,s,store,update,id)
    }
}

@Composable
internal fun ChildOverview(s: DemoAccounts, open: (Page) -> Unit) {
    Heading(stringResource(R.string.nav_daily))
    Card(Modifier.fillMaxWidth(),colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.balances,s.points,money(s.minor)),style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.cash_balance,money(s.available),money(s.reserved)))
            if (s.outstanding > 0) Text(stringResource(R.string.nav_loan_due,money(s.outstanding)))
            Text(stringResource(R.string.nav_requests,s.pending.size))
        }
    }
    val active = s.work.runs.singleOrNull { it.state == TaskState.ACTIVE }
    if (active == null) Text(stringResource(R.string.nav_new))
    else {
        Text(active.task.title(active.title),style = MaterialTheme.typography.titleMedium)
        ActiveTime(active)
        Button(onClick = { open(Page.TASKS) }) { Text(stringResource(R.string.active)) }
    }
    Text(stringResource(R.string.work_queue,s.work.runs.count { it.state == TaskState.SUBMITTED }))
    if (LocalAppearance.current.stats)
        Text(stringResource(R.string.nav_approved,s.work.runs.count { it.state == TaskState.APPROVED }))
    OutlinedButton(onClick = { open(Page.GOALS) }) { Text(stringResource(R.string.goals)) }
    Text(stringResource(R.string.nav_goal_count,s.goals.count { !it.archived }))
    OutlinedButton(onClick = { open(Page.REPORT) }) { Text(stringResource(R.string.reports)) }
}

@Composable
internal fun ActiveTime(run: WorkRun) {
    var time by remember(run.id) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(run.id) {
        while (true) { kotlinx.coroutines.delay(1000); time = System.currentTimeMillis() }
    }
    val seconds = minOf(run.elapsed(time),run.maxMillis ?: Long.MAX_VALUE) / 1000
    Text(stringResource(R.string.nav_active_time,seconds / 60,seconds % 60))
}
