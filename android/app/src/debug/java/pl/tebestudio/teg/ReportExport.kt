package pl.tebestudio.teg

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.OutputStream
import java.math.BigDecimal

internal data class ReportRow(val label: String, val value: String, val heading: Boolean = false)

internal fun Report.rows(context: Context): List<ReportRow> = buildList {
    fun text(res: Int) = context.getString(res)
    fun field(res: Int, value: Any) { add(ReportRow(text(res),value.toString())) }
    fun cash(value: Long) = BigDecimal.valueOf(value,2).toPlainString() + " " + currency
    fun seconds(ms: Long?) = ms?.let { BigDecimal.valueOf(it,3).stripTrailingZeros().toPlainString() } ?: "—"
    fun section(res: Int) { add(ReportRow(text(res),"",true)) }
    val member = scope.first()
    field(R.string.rep_scope, if (family) text(R.string.rep_family) else "#${member.id} ${member.name}")
    field(R.string.rep_range, "${range.from} – ${range.through}")
    field(R.string.rep_version, "1 · $revision")
    field(R.string.rep_time, generated)
    if (partial) section(R.string.rep_partial)
    if (entries.isEmpty()) section(R.string.rep_empty)
    section(R.string.rep_head)
    field(R.string.rep_start,cash(opening))
    field(R.string.rep_in,cash(amount("DEPOSIT/POSTED")))
    field(R.string.rep_out,cash(-amount("WITHDRAWAL/POSTED")))
    field(R.string.rep_exchange,cash(amount("EXCHANGE/POSTED")))
    field(R.string.rep_interest,cash(amount("interest/post")))
    if (!family) {
        field(R.string.rep_sent,cash(transfersOut))
        field(R.string.rep_got,cash(transfersIn))
    }
    field(R.string.rep_loans,cash(amount("LOAN/POSTED")))
    field(R.string.rep_paid,cash(principalPaid))
    field(R.string.rep_fees,cash(interestPaid))
    field(R.string.rep_end,cash(closing))
    field(R.string.rep_goals,cash(goals))
    field(R.string.rep_debt,cash(principal))
    field(R.string.rep_due,cash(interestDue))
    for ((label, adjustments) in listOf(R.string.rep_fix to corrections, R.string.rep_after to laterCorrections)) {
        if (adjustments.isNotEmpty()) section(label)
        for (p in adjustments) add(ReportRow("${p.day} · #${p.request} → #${p.original}",
            cash(p.minor) + " · ${text(R.string.rep_unit)} ${p.points}"))
    }
    section(R.string.rep_unit)
    field(R.string.rep_points,earned)
    field(R.string.rep_pt_balance,points)
    section(R.string.rep_chart)
    field(R.string.rep_approved,work.size)
    field(R.string.rep_rejected,rejected)
    field(R.string.rep_returns,returns)
    field(R.string.rep_revised,revised)
    field(R.string.rep_pending,pending)
    val timed = work.mapNotNull { it.millis }
    field(R.string.rep_timed,"${timed.size} / ${work.size}")
    field(R.string.rep_total,seconds(timed.takeIf { it.isNotEmpty() }?.sum()))
    field(R.string.rep_average,seconds(average))
    for ((task, runs) in work.groupBy { it.task }) {
        val samples = runs.mapNotNull { it.millis }
        val name = runs.last().title.ifBlank { text(if (task == DemoTask.PLANTS) R.string.plants else R.string.table_task) }
        add(ReportRow(name, seconds(if (samples.isEmpty()) null else samples.sum() / samples.size)))
    }
    if (work.isNotEmpty()) section(R.string.rep_detail)
    for (run in work.sortedBy { it.day }) {
        val name = run.title.ifBlank { text(if (run.task == DemoTask.PLANTS) R.string.plants else R.string.table_task) }
        add(ReportRow("${run.day} · $name",seconds(run.millis)))
    }
}

private fun csvField(raw: String): String {
    val safe = if (raw.trimStart { it.isWhitespace() || it == '\uFEFF' }.firstOrNull() in
        listOf('=', '+', '-', '@') && !raw.matches(Regex("-[0-9]+[.][0-9]{2} [A-Z]{3}"))) "'$raw" else raw
    return "\"" + safe.replace("\"", "\"\"") + "\""
}

internal fun List<ReportRow>.writeCsv(context: Context, target: OutputStream) {
    val writer = target.bufferedWriter(Charsets.UTF_8)
    fun line(a: String, b: String) { writer.write(csvField(a) + "," + csvField(b) + "\r\n") }
    line(context.getString(R.string.rep_metric),context.getString(R.string.rep_value))
    for (row in this) line(row.label,row.value)
    writer.flush()
}

internal fun List<ReportRow>.writePdf(context: Context, target: OutputStream) {
    val doc = PdfDocument()
    try {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        var page: PdfDocument.Page? = null
        var number = 0
        var y = 0f
        fun nextPage() {
            page?.let { doc.finishPage(it) }
            val p = doc.startPage(PdfDocument.PageInfo.Builder(595,842,++number).create())
            page = p
            paint.textSize = 17f
            paint.isFakeBoldText = true
            paint.color = Color.rgb(0,89,82)
            p.canvas.drawText(context.getString(R.string.rep_head),36f,46f,paint)
            p.canvas.drawText(number.toString(),535f,46f,paint)
            y = 77f
        }
        try {
            for (row in this) {
                val value = row.value.replace('\n',' ')
                var label = row.label.replace('\n',' ')
                var first = true
                do {
                    if (page == null || y > 805f) nextPage()
                    paint.isFakeBoldText = row.heading
                    paint.color = if (row.heading) Color.rgb(0,89,82) else Color.rgb(25,38,53)
                    paint.textSize = if (row.heading) 12f else 10f
                    val count = paint.breakText(label,true,if (row.heading) 520f else 278f,null)
                    val canvas = requireNotNull(page).canvas
                    canvas.drawText(label.take(count),36f,y,paint)
                    if (first) {
                        paint.textAlign = Paint.Align.RIGHT
                        canvas.drawText(value,558f,y,paint)
                        paint.textAlign = Paint.Align.LEFT
                    }
                    label = label.drop(maxOf(count,1))
                    first = false
                    y += if (row.heading) 24f else 19f
                } while (label.isNotEmpty())
            }
        } finally { page?.let { doc.finishPage(it) } }
        doc.writeTo(target)
    } finally { doc.close() }
}
