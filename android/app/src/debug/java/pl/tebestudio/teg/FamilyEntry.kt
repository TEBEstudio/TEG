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

@Composable
fun FamilyEntry() {
    val context = LocalContext.current
    var demo by rememberSaveable { mutableStateOf(false) }
    key(demo) {
        val store = remember(context) {
            if (demo) DemoStore(context) else DemoStore(context, "local-family.db", demo = false)
        }
        DisposableEffect(store) { onDispose { store.close() } }
        var family by remember(store) { mutableStateOf(store.family()) }
        val settings = family
        if (settings == null) {
            FamilySetup(store, demo, { demo = !demo }) { family = it }
        } else CompositionLocalProvider(LocalCurrency provides settings.currency) {
            FamilyHome(store, settings, demo) { demo = !demo }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FamilyHome(store: DemoStore, settings: FamilySettings, demo: Boolean, switch: () -> Unit) {
    var children by remember(store) { mutableStateOf(store.children()) }
    var parent by rememberSaveable { mutableStateOf(!demo && children.isEmpty()) }
    var reviewer by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var failed by remember { mutableStateOf(false) }
    fun back() {
        if (selected != null) selected = null else { parent = false; reviewer = false }
        failed = false
    }
    BackHandler(parent || reviewer || selected != null) { back() }
    key(parent, reviewer, selected) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.brand), stringResource(R.string.app_name), Modifier.height(72.dp))
            Text(settings.name, style = MaterialTheme.typography.titleLarge)
            val calendar = remember(store, selected, parent) { requireNotNull(store.calendar()) }
            Text(stringResource(R.string.family_summary, settings.currency, calendar.zone))
            if (failed) AlertDialog(
                onDismissRequest = { failed = false },
                text = { Text(stringResource(R.string.save_error)) },
                confirmButton = { TextButton(onClick = { failed = false }) { Text(stringResource(R.string.close)) } }
            )
            val id = selected
            val roster = children
            fun save(child: Child) {
                try {
                    failed = !store.saveChild(DemoProfile.PARENT, roster, child)
                    children = store.children()
                } catch (_: SQLiteException) { failed = true }
            }
            if (id == null) {
                TestVersion()
                if (parent) {
                    Text(settings.owner, style = MaterialTheme.typography.titleMedium)
                    ZoneEditor(store)
                    if (!demo) BackupPanel(store)
                    TextButton(onClick = { back() }) { Text(stringResource(R.string.switch_profile)) }
                    Text(stringResource(R.string.manage_children), style = MaterialTheme.typography.titleLarge)
                    if (roster.size < 10) ChildEditor(save = ::save)
                    if (roster.isEmpty()) Text(stringResource(R.string.first_child))
                } else if (reviewer) {
                    TextButton(onClick = { back() }) { Text(stringResource(R.string.switch_profile)) }
                    Text(stringResource(R.string.second_adult))
                } else {
                    Button(onClick = { parent = true }) { Text(stringResource(R.string.parent)) }
                    TextButton(onClick = switch) { Text(stringResource(if (demo) R.string.local_family else R.string.open_demo)) }
                    if (store.reviewerEnabled()) Button(onClick = { reviewer = true }) { Text(stringResource(R.string.second_adult)) }
                }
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
            val actor = when {
                parent -> DemoProfile.PARENT
                reviewer -> DemoProfile.SECOND
                else -> DemoProfile.child(id)
            }
            var accounts by remember(store, id) { mutableStateOf(store.read(id)) }
            val snapshot = accounts
            TextButton(onClick = { back() }) { Text(stringResource(R.string.switch_profile)) }
            if (reviewer && !snapshot.policy.secondEnabled) return@Column
            Text(stringResource(actor.label()), style = MaterialTheme.typography.titleMedium)
            Text(snapshot.child.displayName(), style = MaterialTheme.typography.headlineSmall)
            fun update(write: () -> DemoAccounts) {
                try {
                    accounts = write()
                    failed = accounts == snapshot
                } catch (_: SQLiteException) { failed = true }
            }
            if (!snapshot.child.active) Text(stringResource(R.string.inactive))
            var panel by rememberSaveable { mutableIntStateOf(if (reviewer) 1 else 0) }
            var reportMonth by rememberSaveable { mutableStateOf<String?>(null) }
            var reportChild by rememberSaveable { mutableLongStateOf(id) }
            val block = snapshot.savings?.blocked
            if (block != null) Text(stringResource(if (block == InterestBlock.CLOCK)
                R.string.clock_block else R.string.limit_block), color = MaterialTheme.colorScheme.error)
            if (!reviewer && block == null) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(panel == 0, { panel = 0 }, label = { Text(stringResource(R.string.tasks)) })
                FilterChip(panel == 2, { panel = 2 }, label = { Text(stringResource(R.string.goals)) })
                FilterChip(panel == 1, { panel = 1 }, label = { Text(stringResource(R.string.finance)) })
                if (parent || snapshot.growth.enabled || snapshot.badges.enabled) FilterChip(panel == 3, { panel = 3 },
                    label = { Text(stringResource(R.string.growth)) })
                FilterChip(panel == 4, { reportMonth = null; reportChild = id; panel = 4 },
                    label = { Text(stringResource(R.string.reports)) })
                FilterChip(panel == 5, { panel = 5 }, label = { Text(stringResource(R.string.inbox)) })
            }
            Text(stringResource(R.string.balances, snapshot.points, money(snapshot.minor)))
            if (panel == 2 && block == null) GoalsPanel(actor, snapshot, store, ::update)
            if (panel == 3 && block == null) GrowthPanel(actor, snapshot, store, ::update)
            if (panel == 4 && block == null && !reviewer) key(reportChild,reportMonth) {
                ReportPanel(actor,reportChild,store,reportMonth)
            }
            if (panel == 5 && block == null && !reviewer) InboxPanel(actor,store,demo,calendar.zone) { who,month ->
                reportMonth = month
                reportChild = who
                panel = 4
            }
            if (panel == 0 && block == null) WorkPanel(actor, snapshot, store, settings.zone, ::update)
            if (panel != 1 && block == null) return@Column
            var showLoans by rememberSaveable { mutableStateOf(false) }
            if (block == null) {
                BackHandler(showLoans) { showLoans = false }
                OutlinedButton(onClick = { showLoans = !showLoans }) {
                    Text(stringResource(if (showLoans) R.string.back_finance else R.string.loans))
                }
                if (showLoans) {
                    LoanPanel(actor, snapshot, store, ::update)
                    return@Column
                }
                val count = snapshot.pending.count { it.isLoan }
                if (count > 0) Text(stringResource(R.string.pending_loans, count))
            }
            BankPanel(actor, snapshot, store, ::update)
            if (snapshot.history.isNotEmpty()) {
                Text(stringResource(R.string.history), style = MaterialTheme.typography.titleMedium)
                val byId = snapshot.requests.associateBy { it.id }
                for (event in snapshot.history.asReversed()) key(event.source, event.requestId, event.effective) {
                    HorizontalDivider()
                    event.effective?.let { Text(it.displayDate(), style = MaterialTheme.typography.labelMedium) }
                    event.original?.let { Text(stringResource(R.string.correction_ref, it)) }
                    if (event.peer != null) {
                        val peer = roster.single { it.id == event.peer }
                        Text(stringResource(if (event.minor < 0) R.string.transfer_sent else R.string.transfer_received,
                            event.original ?: requireNotNull(event.requestId), peer.displayName().trim()))
                        Text(money(event.minor), style = MaterialTheme.typography.titleMedium)
                    } else if (event.source.endsWith("/APPROVED")) {
                        val run = snapshot.work.runs.singleOrNull { it.id == event.runId }
                        val task = DemoTask.valueOf(event.source.substringBefore('/'))
                        Text(stringResource(R.string.history_row, task.title(run?.title.orEmpty()),
                            event.points, money(event.minor)))
                    } else {
                        val category = if (event.source.startsWith("growth/badge/")) "growth/badge" else event.source
                        val label = when (category) {
                            "growth/badge" -> R.string.badge_reward
                            "CORRECTION/POSTED" -> R.string.correction
                            "growth/bonus" -> R.string.bonus
                            "exchange/post", "EXCHANGE/POSTED" -> R.string.exchange_record
                            "DEPOSIT/POSTED" -> R.string.deposit
                            "interest/post" -> R.string.interest
                            "LOAN/POSTED" -> R.string.loan
                            "REPAYMENT/POSTED" -> R.string.repayment
                            "WITHDRAWAL/POSTED" -> R.string.withdrawal
                            else -> null
                        }
                        if (label != null) Text(stringResource(R.string.history_row, stringResource(label),
                            event.points, money(event.minor)))
                        if (event.reason.isNotEmpty()) Text(event.reason)
                    }
                    if (actor == DemoProfile.PARENT && snapshot.child.active && block == null) {
                        byId[event.requestId]?.let { CorrectionEditor(snapshot, it, store, ::update) }
                    }
                }
            }
        }
    }
}

private fun DemoProfile.label() = when (this) {
    DemoProfile.PARENT -> R.string.parent
    DemoProfile.SECOND -> R.string.second_adult
    else -> R.string.child
}
