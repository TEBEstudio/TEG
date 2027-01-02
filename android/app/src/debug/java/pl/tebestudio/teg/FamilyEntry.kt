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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.*

internal val DeviceActions = staticCompositionLocalOf<@Composable (Child) -> Boolean> { { true } }
internal val FamilyConnection = staticCompositionLocalOf<@Composable () -> Unit> { {} }
internal val DeviceRevision = compositionLocalOf { 0 }

@Composable
internal fun LocalFamilyEntry() = PracticeTheme {
    val context = LocalContext.current
    val store = remember(context) { DemoStore(context) }
    DisposableEffect(store) { onDispose { store.close() } }
    LocalWorkspace(store)
}

@Composable
internal fun LocalWorkspace(store: DemoStore) {
    var family by remember(store) { mutableStateOf(store.family()) }
    val settings = family
    if (settings == null) {
        FamilySetup(store) { family = it }
    } else CompositionLocalProvider(LocalCurrency provides settings.currency) {
        FamilyHome(store, settings)
    }
}


@Composable
private fun FamilyHome(store: DemoStore, settings: FamilySettings) {
    var roster by remember(store,DeviceRevision.current) { mutableStateOf(store.children()) }
    var owner by rememberSaveable { mutableStateOf(roster.isEmpty()) }
    var reviewer by rememberSaveable { mutableStateOf(false) }
    var login by rememberSaveable { mutableStateOf<Long?>(null) }
    val actor = when {
        owner -> DemoProfile.PARENT
        reviewer && store.reviewerEnabled() -> DemoProfile.SECOND
        roster.any { it.active && it.id == login } -> DemoProfile.child(requireNotNull(login))
        else -> null
    }
    fun exit() { login = null; owner = false; reviewer = false; roster = store.children() }
    key(actor) {
        if (actor == null) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.widthIn(max = 540.dp).fillMaxWidth(),verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Image(painterResource(R.drawable.brand),stringResource(R.string.app_name),Modifier.height(72.dp))
                    Heading(settings.name)
                    TestVersion()
                    Text(stringResource(R.string.nav_profile_help))
                    Button(onClick = { owner = true },modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.parent)) }
                    if (store.reviewerEnabled()) OutlinedButton(onClick = { reviewer = true }) { Text(stringResource(R.string.second_adult)) }
                    for (child in roster.filter { it.active }) OutlinedButton(onClick = { login = child.id },
                        modifier = Modifier.fillMaxWidth()) { Text(child.displayName()) }
                }
            }
        } else Workspace(store,settings,actor,roster,{ roster = store.children() },::exit)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Workspace(store: DemoStore, settings: FamilySettings, actor: DemoProfile,
                      roster: List<Child>, refresh: () -> Unit, exit: () -> Unit) {
    val synced = DeviceRevision.current
    val parent = actor == DemoProfile.PARENT
    val reviewer = actor == DemoProfile.SECOND
    var page by rememberSaveable { mutableStateOf(when {
        reviewer -> Page.BANK
        parent && roster.isEmpty() -> Page.FAMILY
        else -> Page.HOME
    }) }
    var selected by rememberSaveable { mutableStateOf(actor.childId) }
    var reviewType by rememberSaveable { mutableStateOf(ReviewType.TASK) }
    var target by rememberSaveable { mutableLongStateOf(0) }
    val filters = rememberSaveableStateHolder()
    var month by rememberSaveable { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }
    var refreshCount by remember { mutableIntStateOf(0) }
    val id = actor.childId ?: selected
    val calendar = remember(store,page,refreshCount) { requireNotNull(store.calendar()) }
    val bell = remember(store,page,refreshCount,roster,synced) { mutableIntStateOf(
        if (reviewer) 0 else store.inbox(actor).items.count { !it.read }) }
    // A tab can be tapped before the profile selection has recomposed the screen.
    fun open(value: Page, who: Long? = actor.childId ?: selected) {
        if (reviewer && value != Page.BANK && value != Page.LOANS) return
        selected = actor.childId ?: if (value in listOf(Page.HOME,Page.FAMILY,Page.QUEUE)) null else who
        month = null
        failed = false
        page = value
    }
    fun back() {
        when {
            page == Page.REVIEW -> open(Page.QUEUE)
            page == Page.LOANS || page == Page.GOALS -> open(Page.BANK)
            reviewer -> if (id == null) exit() else open(Page.BANK,null)
            page == Page.HOME -> exit()
            else -> open(Page.HOME)
        }
    }
    BackHandler { back() }
    val showBack = page != Page.HOME && (!reviewer || id != null)
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        PracticeHeader(actor,bell.intValue,if (showBack) ::back else null,{ open(Page.INBOX) },exit)
        val scroll = key(page,id,month) { rememberScrollState() }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.widthIn(max = if (parent && id == null) 960.dp else 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (failed) AlertDialog(
                    onDismissRequest = { failed = false },
                    text = { Text(stringResource(if (page == Page.FAMILY) R.string.b_profile_error else R.string.save_error)) },
                    confirmButton = { TextButton(onClick = { failed = false }) { Text(stringResource(R.string.close)) } })
                val role = when (actor) {
                    DemoProfile.PARENT -> settings.owner
                    DemoProfile.SECOND -> stringResource(R.string.second_adult)
                    else -> stringResource(R.string.child)
                }
                Text(stringResource(R.string.nav_role,settings.name,role),style = MaterialTheme.typography.labelLarge)
                if (parent && (page == Page.FAMILY || page == Page.HOME)) FamilyConnection.current()
                if (parent) key(roster.map { it.id }) { BackupPanel(store,page == Page.MORE) }
                // A review changes target. The queue must keep the same saveable state keys on return.
                key(page,id,month) {
                    when {
                        page == Page.FAMILY && parent -> FamilyProfiles(store,roster,refresh, { child ->
                            try {
                                failed = !store.saveChild(actor,roster,child)
                                refresh()
                            } catch (_: SQLiteException) { failed = true }
                        },{ open(Page.TASKS,it) })
                        page == Page.MORE -> {
                            TestVersion()
                            Text(stringResource(R.string.family_summary,settings.currency,calendar.zone))
                            if (parent) ZoneEditor(store)
                            if (roster.isNotEmpty()) OutlinedButton(onClick = { open(Page.REPORT) }) {
                                Text(stringResource(R.string.reports))
                            }
                            PracticeOptions(parent)
                        }
                        page == Page.INBOX && !reviewer -> InboxPanel(actor,store,calendar.zone,
                            onUnread = { bell.intValue = it }) { who,period ->
                            open(Page.REPORT,who)
                            month = period
                        }
                        page == Page.REPORT && !reviewer -> ReportPanel(actor,id,store,month)
                        parent && (page == Page.HOME || page == Page.QUEUE || id == null) -> {
                            val board = remember(roster,refreshCount,synced) { store.overview(actor) }
                            if (page == Page.QUEUE) filters.SaveableStateProvider("queue") {
                                FamilyReviews(board) {
                                    target = it.id
                                    reviewType = it.type
                                    open(Page.REVIEW,it.child.id)
                                }
                            } else {
                                if (page == Page.HOME) {
                                    Welcome(settings.owner,true)
                                    QueueSummary(board,{ open(Page.QUEUE) }) {
                                        target = it.id
                                        reviewType = it.type
                                        open(Page.REVIEW,it.child.id)
                                    }
                                    if (roster.isEmpty()) Button(onClick = { open(Page.FAMILY) }) {
                                        Text(stringResource(R.string.b_first))
                                    }
                                    if (roster.isNotEmpty()) OutlinedButton(onClick = { open(Page.REPORT) }) {
                                        Text(stringResource(R.string.nav_report))
                                    }
                                    Heading(stringResource(R.string.nav_accounts))
                                } else Heading(stringResource(R.string.nav_pick))
                                ProfileCards(board.profiles,page) { open(if (page == Page.HOME) Page.TASKS else page,it) }
                            }
                        }
                        reviewer && id == null -> {
                            Heading(stringResource(R.string.nav_pick))
                            for (child in roster.filter { it.active }) Button(onClick = { open(Page.BANK,child.id) }) {
                                Text(child.displayName())
                            }
                        }
                        id != null -> {
                            var account by remember(store,id,synced) { mutableStateOf(store.read(id)) }
                            val state = account
                            fun update(write: () -> DemoAccounts) {
                                try {
                                    account = write()
                                    failed = account == state
                                    refreshCount++
                                } catch (_: SQLiteException) { failed = true }
                            }
                            if (page != Page.HOME || state.savings?.blocked != null) Heading(state.child.displayName())
                            if (parent && page != Page.REVIEW) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (destination in listOf(Page.GOALS,Page.GROWTH,Page.REPORT))
                                        FilterChip(page == destination,{ open(destination) },
                                            label = { Text(stringResource(destination.label)) })
                                    TextButton(onClick = { open(Page.FAMILY) }) { Text(stringResource(R.string.manage_children)) }
                                }
                            }
                            if (page == Page.BANK && !reviewer) {
                                Heading(stringResource(R.string.b_account))
                                AccountTiles(state)
                            } else if (page != Page.HOME)
                                Text(stringResource(R.string.balances,state.points,money(state.minor)),style = MaterialTheme.typography.titleMedium)
                            if (!state.child.active) Text(stringResource(R.string.inactive))
                            val block = state.savings?.blocked
                            if (block != null) {
                                Text(stringResource(if (block == InterestBlock.CLOCK) R.string.clock_block else R.string.limit_block),
                                    color = MaterialTheme.colorScheme.error)
                            }
                            if (block == null || page == Page.BANK) when (page) {
                                Page.HOME -> ChildOverview(state) { open(it) }
                                Page.REVIEW -> if (parent) ReviewDetails(state,reviewType,target,calendar.zone,store,::update)
                                Page.TASKS -> WorkPanel(actor,state,store,calendar.zone,::update)
                                Page.GOALS -> GoalsPanel(actor,state,store,::update)
                                Page.GROWTH -> if (parent || state.growth.enabled || state.badges.enabled)
                                    GrowthPanel(actor,state,store,::update) else Text(stringResource(R.string.nav_grow_off))
                                Page.LOANS -> {
                                    OutlinedButton(onClick = { open(Page.BANK) }) { Text(stringResource(R.string.back_finance)) }
                                    LoanPanel(actor,state,store,::update)
                                }
                                Page.BANK -> {
                                    if (block == null) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { open(Page.LOANS) }) { Text(stringResource(R.string.loans)) }
                                            if (!parent && !reviewer) OutlinedButton(onClick = { open(Page.GOALS) }) {
                                                Text(stringResource(R.string.goals))
                                            }
                                        }
                                        val count = state.pending.count { it.isLoan }
                                        if (count > 0) Text(stringResource(R.string.pending_loans,count))
                                    }
                                    BankPanel(actor,state,store,::update)
                                    LedgerHistory(state,actor,roster,store,::update)
                                }
                                else -> Unit
                            }
                        }
                    }
                }
            }
        }
        if (!reviewer) PracticeTabs(parent,page) { open(it) }
    }
}

@Composable
private fun FamilyProfiles(store: DemoStore, roster: List<Child>, refresh: () -> Unit, save: (Child) -> Unit, select: (Long) -> Unit) {
    var message by remember { mutableIntStateOf(0) }
    Heading(stringResource(R.string.manage_children))
    if (message != 0) Text(stringResource(message),
        Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    if (roster.size < 10) ChildEditor(save = save)
    if (roster.isEmpty()) Text(stringResource(R.string.first_child))
    for (child in roster) key(child) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Button(onClick = { select(child.id) }) { Text(child.displayName()) }
                ChildEditor(child,save)
                val mayDisable = DeviceActions.current(child)
                var confirm by remember { mutableStateOf(false) }
                if (confirm) AlertDialog(
                    onDismissRequest = { confirm = false },
                    title = { Text(stringResource(R.string.b_disable,child.displayName().trim())) },
                    text = { Text(stringResource(R.string.b_disable_info)) },
                    confirmButton = { Button(onClick = { confirm = false; save(child.copy(active = false)) }) {
                        Text(stringResource(R.string.deactivate))
                    } },
                    dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } })
                TextButton(enabled = mayDisable, onClick = { if (child.active) confirm = true else save(child.copy(active = true)) }) {
                    Text(stringResource(if (child.active) R.string.deactivate else R.string.reactivate))
                }
                if (!child.active) ProfileRemoval(store,child) {
                    message = it
                    refresh()
                }
            }
        }
    }
}

@Composable
private fun LedgerHistory(snapshot: DemoAccounts, actor: DemoProfile, roster: List<Child>, store: DemoStore, update: SaveAccount) {
    val block = snapshot.savings?.blocked
    if (snapshot.history.isNotEmpty()) {
        Text(stringResource(R.string.history), style = MaterialTheme.typography.titleMedium)
        var query by rememberSaveable { mutableStateOf("") }
        OutlinedTextField(query,{ query = it },singleLine = true,modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.nav_find_history)) })
        val term = query.trim()
        var shown = 0
        var limit by rememberSaveable(term,snapshot.revision) { mutableIntStateOf(25) }
        val runs = remember(snapshot.work.runs) { snapshot.work.runs.associateBy { it.id } }
        val byId = remember(snapshot.requests) { snapshot.requests.associateBy { it.id } }
        for (event in snapshot.history.asReversed()) {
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
            val task = if (event.source.endsWith("/APPROVED"))
                DemoTask.valueOf(event.source.substringBefore('/')).title(runs[event.runId]?.title.orEmpty()) else null
            val peer = event.peer?.let { who -> roster.single { it.id == who }.displayName().trim() }
            val amount = money(event.minor)
            val date = event.effective?.displayDate()
            val title = label?.let { stringResource(it) }
            if (term.isNotEmpty() && listOfNotNull(event.reason,amount,date,title,peer,task,
                    event.requestId?.toString(),event.original?.toString(),event.points.toString())
                    .none { it.contains(term,true) }) continue
            if (++shown > limit) break
            key(event.source, event.requestId, event.effective) {
                HorizontalDivider()
                date?.let { Text(it, style = MaterialTheme.typography.labelMedium) }
                event.original?.let { Text(stringResource(R.string.correction_ref, it)) }
                if (peer != null) {
                    Text(stringResource(if (event.minor < 0) R.string.transfer_sent else R.string.transfer_received,
                        event.original ?: requireNotNull(event.requestId), peer))
                    Text(amount, style = MaterialTheme.typography.titleMedium)
                } else {
                    (task ?: title)?.let { Text(stringResource(R.string.history_row,it,event.points,amount)) }
                    if (task == null && event.reason.isNotEmpty()) Text(event.reason)
                }
                if (actor == DemoProfile.PARENT && snapshot.child.active && block == null) {
                    byId[event.requestId]?.let { CorrectionEditor(snapshot, it, store, update) }
                }
            }
        }
        if (shown == 0) Text(stringResource(R.string.nav_unavailable))
        if (shown > limit) OutlinedButton(onClick = { limit += 25 }) { Text(stringResource(R.string.b_more)) }
    }
}
