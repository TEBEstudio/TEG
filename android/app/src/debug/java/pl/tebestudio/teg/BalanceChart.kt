package pl.tebestudio.teg

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import java.time.LocalDate

internal data class DailyBalance(val day: LocalDate, val amount: Long)

// Group by effective date so a transfer between siblings cannot introduce a transient family peak.
internal fun dailyBalances(opening: Long, entries: List<Posting>): List<DailyBalance> {
    val net = sortedMapOf<LocalDate,Long>()
    for (entry in entries) {
        if (entry.minor == 0L) continue
        val day = requireNotNull(entry.day)
        net[day] = Math.addExact(net[day] ?: 0L,entry.minor)
    }
    var balance = opening
    return net.map { (day,delta) ->
        balance = Math.addExact(balance,delta)
        DailyBalance(day,balance)
    }
}

@Composable
internal fun BalanceChart(report: Report) {
    val samples = remember(report) { dailyBalances(report.opening,report.entries) }
    if (samples.isEmpty()) return
    val low = minOf(report.opening,samples.minOf { it.amount })
    val high = maxOf(report.opening,samples.maxOf { it.amount })
    val description = stringResource(R.string.b_chart_desc,money(report.opening),money(report.closing),
        money(low),money(high))
    val color = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    val start = report.range.from.toEpochDay()
    val days = (report.range.through.toEpochDay() - start + 1).toFloat()
    var expanded by rememberSaveable { mutableStateOf(false) }
    var limit by rememberSaveable { mutableIntStateOf(14) }
    Text(stringResource(R.string.b_balance_chart),Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleMedium)
    Text(description,style = MaterialTheme.typography.bodyMedium)
    Canvas(Modifier.fillMaxWidth().height(116.dp).padding(horizontal = 5.dp,vertical = 8.dp)) {
        fun height(value: Long) = if (low == high) size.height / 2 else
            size.height * ((high - value).toDouble() / (high - low)).toFloat()
        for (i in 0..2) {
            val y = i * size.height / 2
            drawLine(grid,Offset(0f,y),Offset(size.width,y),1.dp.toPx())
        }
        var previous = height(report.opening)
        val path = Path().apply {
            moveTo(0f,previous)
            for (sample in samples) {
                val x = size.width * ((sample.day.toEpochDay() - start + 1) / days)
                lineTo(x,previous)
                previous = height(sample.amount)
                lineTo(x,previous)
            }
            lineTo(size.width,previous)
        }
        drawPath(path,color,style = Stroke(width = 3.dp.toPx()))
        drawCircle(color,4.dp.toPx(),Offset(0f,height(report.opening)))
        drawCircle(color,4.dp.toPx(),Offset(size.width,previous))
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
        Text(report.range.from.displayDate(),Modifier.weight(1f),style = MaterialTheme.typography.labelMedium)
        if (days > 1f) Text(report.range.through.displayDate(),Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End,style = MaterialTheme.typography.labelMedium)
    }
    TextButton(onClick = { expanded = !expanded; limit = 14 }) {
        Text(stringResource(if (expanded) R.string.b_less else R.string.b_chart_details))
    }
    if (expanded) {
        Text(stringResource(R.string.b_table_note),style = MaterialTheme.typography.labelLarge)
        for (row in samples.take(limit)) Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
            Text(row.day.displayDate(),Modifier.weight(1f))
            Text(money(row.amount),Modifier.weight(1f),style = MaterialTheme.typography.titleMedium)
        }
        if (limit < samples.size) TextButton(onClick = { limit += 14 }) { Text(stringResource(R.string.b_more)) }
    }
}
