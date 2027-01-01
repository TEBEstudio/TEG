@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun Welcome(name: String, parent: Boolean) {
    val pane = stringResource(if (parent) R.string.nav_dashboard else R.string.nav_daily)
    Text(stringResource(if (parent) R.string.b_greeting else R.string.b_welcome,name),
        Modifier.semantics { heading(); paneTitle = pane },style = MaterialTheme.typography.headlineSmall,fontWeight = FontWeight.Bold)
}

@Composable
private fun Next() {
    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight,null)
}

@Composable
private fun Entry(title: String, detail: String, open: () -> Unit) {
    Card(onClick = open,modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f),verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title,style = MaterialTheme.typography.titleMedium)
                Text(detail,color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Next()
        }
    }
}

@Composable
internal fun QueueSummary(board: FamilyOverview, queue: () -> Unit, review: (ReviewItem) -> Unit) {
    val ready = board.items.filter { it.status == ReviewStatus.READY }
    val colors = MaterialTheme.colorScheme
    Card(onClick = queue,modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.primary,contentColor = colors.onPrimary)) {
        Row(Modifier.padding(18.dp),horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f),verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.nav_queue),style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.nav_decisions,board.items.size))
                Text(stringResource(R.string.b_open_queue),style = MaterialTheme.typography.labelLarge)
            }
            Next()
        }
    }
    if (ready.isEmpty()) Text(stringResource(R.string.b_end))
    else {
        Text(stringResource(R.string.nav_role,stringResource(R.string.nav_review),ready.size.toString()),
            Modifier.semantics { heading() },style = MaterialTheme.typography.titleMedium)
        for (item in ready.take(2)) {
            val label = item.kind?.let { stringResource(it.label()) }
                ?: item.task?.title(item.name) ?: item.name.ifEmpty { stringResource(item.type.label()) }
            Entry(item.child.displayName().trim(),item.amount?.let {
                stringResource(R.string.nav_role,label,money(it))
            } ?: stringResource(R.string.nav_role,stringResource(item.type.label()),label)) { review(item) }
        }
    }
}

@Composable
internal fun AccountTiles(s: DemoAccounts) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stack = maxWidth < (320 * LocalDensity.current.fontScale).dp ||
            money(s.minor).length > 12 || s.points > 999999
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp),verticalArrangement = Arrangement.spacedBy(10.dp),
            maxItemsInEachRow = if (stack) 1 else 2) {
            for (cash in listOf(true,false)) {
                val bg = if (cash) colors.primary else colors.primaryContainer
                val ink = if (cash) colors.onPrimary else colors.onPrimaryContainer
                Surface(Modifier.weight(1f).semantics(mergeDescendants = true) {},
                    color = bg,contentColor = ink,shape = MaterialTheme.shapes.large) {
                    Column(Modifier.padding(14.dp),verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically,horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (cash) Icon(painterResource(R.drawable.nav_wallet),null,Modifier.size(20.dp))
                            else Icon(Icons.Filled.Star,null,Modifier.size(20.dp))
                            Text(stringResource(if (cash) R.string.b_money else R.string.rep_unit),
                                style = MaterialTheme.typography.labelLarge)
                        }
                        Text(if (cash) money(s.minor) else stringResource(R.string.b_points,s.points),
                            style = MaterialTheme.typography.titleLarge,fontWeight = FontWeight.Bold)
                        Text(if (cash) stringResource(R.string.b_free,money(s.available))
                            else stringResource(R.string.b_exchangeable,s.availablePoints),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
internal fun GoalMeter(goal: Goal, account: DemoAccounts) {
    val value = goal.progress(account)
    val pct = progressPercent(value,goal.target)
    val description = stringResource(R.string.b_goal,pct)
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.goal_progress,money(value),money(goal.target)),style = MaterialTheme.typography.titleMedium)
            Text(description,style = MaterialTheme.typography.labelLarge,color = MaterialTheme.colorScheme.primary)
        }
        LinearProgressIndicator(progress = { pct / 100f },modifier = Modifier.fillMaxWidth().height(8.dp)
            .clearAndSetSemantics {},trackColor = MaterialTheme.colorScheme.surfaceVariant)
        if (value >= goal.target) Text(stringResource(R.string.reached),color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
internal fun ChildOverview(s: DemoAccounts, open: (Page) -> Unit) {
    Welcome(s.child.name.ifBlank { stringResource(R.string.child) },false)
    AccountTiles(s)
    if (s.outstanding > 0) Text(stringResource(R.string.nav_loan_due,money(s.outstanding)))
    if (s.pending.isNotEmpty()) Entry(stringResource(R.string.nav_requests,s.pending.size),
        stringResource(R.string.b_withheld,money(s.reserved))) { open(Page.BANK) }
    val active = s.work.runs.singleOrNull { it.state == TaskState.ACTIVE }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(if (active == null) R.string.nav_new else R.string.active),
                style = MaterialTheme.typography.titleMedium)
            if (active != null) {
                Text(active.task.title(active.title),style = MaterialTheme.typography.titleLarge)
                ActiveTime(active)
            }
            Text(stringResource(R.string.work_queue,s.work.runs.count { it.state == TaskState.SUBMITTED }))
            if (LocalAppearance.current.stats)
                Text(stringResource(R.string.nav_approved,s.work.runs.count { it.state == TaskState.APPROVED }))
            Button(onClick = { open(Page.TASKS) },modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (active == null) R.string.b_tasks else R.string.b_resume))
            }
        }
    }
    val goals = s.goals.filterNot { it.archived }
    Card(onClick = { open(Page.GOALS) },modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.goals),Modifier.weight(1f),style = MaterialTheme.typography.titleLarge)
                Next()
            }
            if (goals.isEmpty()) Text(stringResource(R.string.b_empty_goals))
            else {
                Text(stringResource(R.string.nav_goal_count,goals.size))
                for (goal in goals.take(2)) {
                    Text(goal.name,style = MaterialTheme.typography.titleMedium)
                    GoalMeter(goal,s)
                }
            }
        }
    }
    OutlinedButton(onClick = { open(Page.REPORT) }) { Text(stringResource(R.string.reports)) }
}
