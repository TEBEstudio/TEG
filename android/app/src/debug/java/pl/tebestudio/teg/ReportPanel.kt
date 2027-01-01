@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package pl.tebestudio.teg

import android.net.Uri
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
import kotlinx.coroutines.*
import java.time.LocalDate

@Composable
internal fun ReportPanel(actor: DemoProfile, child: Long?, store: DemoStore, month: String? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val today = remember(store) { requireNotNull(store.calendar()).day }
    var kind by rememberSaveable { mutableStateOf(RangeKind.MONTH) }
    var first by rememberSaveable { mutableStateOf(month?.let { "$it-01" } ?: today.toString()) }
    var last by rememberSaveable { mutableStateOf(today.toString()) }
    var group by rememberSaveable { mutableIntStateOf(if (child == null) 1 else 0) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var reports by remember { mutableStateOf(emptyList<Report>()) }
    val period = runCatching { kind.range(LocalDate.parse(first),
        if (kind == RangeKind.CUSTOM) LocalDate.parse(last) else today, today) }.getOrNull()
    fun generate() {
        if (busy || period == null) return
        val choice = group
        busy = true
        failed = false
        reports = emptyList()
        scope.launch {
            try {
                reports = withContext(Dispatchers.IO) {
                    when (choice) {
                        1 -> listOf(store.report(actor,null,period))
                        2 -> store.transaction { store.children().map { store.report(actor,it.id,period) } }
                        else -> listOf(store.report(actor,requireNotNull(child),period))
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                failed = true
            } finally { busy = false }
        }
    }
    if (group == 0 && child != null) Heading(remember(child) { store.children().single { it.id == child } }.displayName())
    LaunchedEffect(Unit) { generate() }
    if (actor == DemoProfile.PARENT) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(R.string.rep_select,R.string.rep_family,R.string.rep_compare).forEachIndexed { index, label ->
            if (index == 0 && child == null) return@forEachIndexed
            FilterChip(group == index, { group = index; reports = emptyList() }, enabled = !busy,
                label = { Text(stringResource(label)) })
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val labels = listOf(R.string.rep_day,R.string.rep_week,R.string.rep_month,R.string.rep_year,R.string.rep_custom)
        for (option in RangeKind.values()) FilterChip(kind == option, { kind = option; reports = emptyList() },
            enabled = !busy, label = { Text(stringResource(labels[option.ordinal])) })
    }
    OutlinedTextField(first, { first = it; reports = emptyList() }, enabled = !busy, singleLine = true,
        label = { Text(stringResource(R.string.rep_from)) })
    if (kind == RangeKind.CUSTOM) OutlinedTextField(last, { last = it; reports = emptyList() }, enabled = !busy,
        singleLine = true, label = { Text(stringResource(R.string.rep_to)) })
    if (period == null) Text(stringResource(R.string.rep_invalid),color = MaterialTheme.colorScheme.error)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = ::generate, enabled = !busy && period != null) { Text(stringResource(R.string.rep_refresh)) }
        OutlinedButton(onClick = {
            kind = RangeKind.MONTH
            first = today.minusMonths(1).withDayOfMonth(1).toString()
            reports = emptyList()
        }, enabled = !busy) { Text(stringResource(R.string.rep_previous)) }
    }
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (failed) Text(stringResource(R.string.rep_error), color = MaterialTheme.colorScheme.error)
    for (report in reports) key(report.generated,report.scope) {
        val rows = remember(report, context) { report.rows(context) }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                var limit by rememberSaveable { mutableIntStateOf(40) }
                for (row in rows.take(limit)) {
                    if (row.heading && row.label == stringResource(R.string.rep_head)) BalanceChart(report)
                    if (row.heading) Text(row.label,style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary)
                    else Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(row.label,Modifier.weight(1f))
                        Text(row.value,Modifier.weight(1f),style = MaterialTheme.typography.titleSmall)
                    }
                }
                if (rows.size > limit) TextButton(onClick = { limit += 40 }) {
                    Text(stringResource(R.string.b_more))
                }
                val counts = listOf(report.work.size,report.rejected,report.returns)
                val high = counts.maxOrNull() ?: 0
                if (high > 0) {
                    val labels = listOf(R.string.rep_approved,R.string.rep_rejected,R.string.rep_returns)
                    for ((i,n) in counts.withIndex()) {
                        Text(stringResource(labels[i]) + " · " + n)
                        LinearProgressIndicator(progress = { n.toFloat()/high },modifier = Modifier.fillMaxWidth())
                    }
                }
                Text(stringResource(R.string.rep_share))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExportButton(report,rows,false)
                    ExportButton(report,rows,true)
                }
            }
        }
    }
}

@Composable
private fun ExportButton(report: Report, rows: List<ReportRow>, pdf: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var result by remember { mutableIntStateOf(0) }
    var saving by remember { mutableStateOf(false) }
    val format = if (pdf) "PDF" else "CSV"
    val contract = remember { ActivityResultContracts.CreateDocument(if (pdf) "application/pdf" else "text/csv") }
    val picker = rememberLauncherForActivityResult(contract) { uri: Uri? ->
        if (uri != null) scope.launch {
            saving = true
            try {
                withContext(Dispatchers.IO) {
                    require(uri.scheme == "content")
                    requireNotNull(context.contentResolver.openOutputStream(uri,"wt")).use {
                        if (pdf) rows.writePdf(context,it) else rows.writeCsv(context,it)
                    }
                }
                result = R.string.rep_saved
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                result = R.string.rep_error
            } finally { saving = false }
        }
    }
    val name = "TEG-${report.range.from}-${report.range.through}-${report.revision}-${report.generated.toEpochMilli()}"
    OutlinedButton(enabled = !saving, onClick = {
        result = 0
        try { picker.launch(name + "." + format.lowercase()) }
        catch (_: android.content.ActivityNotFoundException) { result = R.string.rep_error }
    }) { Text(stringResource(R.string.rep_save, format)) }
    if (result != 0) Text(stringResource(result))
}
