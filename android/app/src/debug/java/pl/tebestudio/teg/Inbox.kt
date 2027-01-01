package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

internal enum class Topic { TASK, BANK, GROWTH, REPORT }

internal data class Preferences(
    val topics: Set<Topic> = Topic.values().toSet(), val system: Boolean = false,
    val quietFrom: LocalTime? = null, val quietTo: LocalTime? = null, val everyHours: Int? = null
) {
    val valid get() = ((quietFrom == null && quietTo == null) ||
        (quietFrom != null && quietTo != null && quietFrom != quietTo)) &&
        (everyHours == null || everyHours in 1..720)
    fun quiet(time: LocalTime): Boolean {
        val start = quietFrom ?: return false
        val end = quietTo ?: return false
        return if (start < end) time >= start && time < end else time >= start || time < end
    }
}

internal data class Notice(val key: String, val child: Long, val at: Long, val topic: Topic,
    val source: String, val read: Boolean, val sent: Boolean, val reference: String)
internal data class Inbox(val prefs: Preferences, val items: List<Notice>)

internal fun SQLiteDatabase.addInbox() {
    execSQL("""CREATE TABLE notice_settings(member INTEGER PRIMARY KEY, topics TEXT NOT NULL,
        system INTEGER NOT NULL, quietFrom TEXT, quietTo TEXT, hours INTEGER, lastReminder INTEGER)""")
    execSQL("""CREATE TABLE notice_marks(member INTEGER NOT NULL, source TEXT NOT NULL, recorded INTEGER NOT NULL,
        seen INTEGER NOT NULL DEFAULT 0, sent INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(member,source))""")
    execSQL("CREATE INDEX notice_time ON events(recorded)")
}

private fun SQLiteDatabase.member(actor: DemoProfile): Long {
    if (actor == DemoProfile.PARENT) return 0
    val id = requireNotNull(actor.childId)
    require(rawQuery("SELECT 1 FROM children WHERE id=? AND active=1", arrayOf(id.toString())).use { it.moveToFirst() })
    return id
}

private fun SQLiteDatabase.preferences(id: Long) =
    rawQuery("SELECT topics,system,quietFrom,quietTo,hours FROM notice_settings WHERE member=?",
        arrayOf(id.toString())).use {
        if (!it.moveToFirst()) Preferences() else Preferences(
            it.getString(0).split(",").filter(String::isNotEmpty).map(Topic::valueOf).toSet(),
            it.getInt(1) == 1,it.getString(2)?.let(LocalTime::parse),it.getString(3)?.let(LocalTime::parse),
            if (it.isNull(4)) null else it.getInt(4))
    }

internal fun DemoStore.updatePreferences(actor: DemoProfile, prefs: Preferences) = transaction { db ->
    val id = db.member(actor)
    require(prefs.valid && (id == 0L || prefs.everyHours == null))
    db.execSQL("""INSERT OR REPLACE INTO notice_settings VALUES(?,?,?,?,?,?,?)""",
        arrayOf(id,prefs.topics.joinToString(",") { it.name }, if (prefs.system) 1 else 0,
            prefs.quietFrom?.toString(),prefs.quietTo?.toString(),prefs.everyHours,clock.millis()))
}

private fun SQLiteDatabase.inbox(member: Long, now: Long): Inbox {
    val cutoff = now - 90L * 86400000
    execSQL("DELETE FROM notice_marks WHERE recorded<=?",arrayOf(cutoff))
    val prefs = preferences(member)
    val rows = mutableListOf<Notice>()
    // History is derived from immutable event ids, with read and delivery marks per recipient.
    rawQuery("""SELECT x.key,x.child,x.stamp,x.source,x.ref,m.seen,m.sent FROM (
        SELECT 'e'||id AS key,child,recorded AS stamp,source,request AS ref FROM events WHERE recorded>?
        UNION ALL SELECT 'p'||e.id,p.child,e.recorded,'proposal/'||e.state,p.id
            FROM proposal_events e JOIN proposals p ON e.proposal=p.id
        UNION ALL SELECT 'b'||id,child,earned,'growth/earned',id FROM badges WHERE earned IS NOT NULL
        UNION ALL SELECT 'm'||child||'/'||month,child,recorded,'report/month',month FROM periods
        ) x JOIN children c ON c.id=x.child
        LEFT JOIN notice_marks m ON m.member=? AND m.source=x.key
        WHERE c.active=1 AND x.stamp>CAST(? AS INTEGER) AND x.stamp<=CAST(? AS INTEGER)
        AND (?='0' OR x.child=CAST(? AS INTEGER)) ORDER BY x.stamp DESC,x.key DESC""",
        arrayOf(cutoff.toString(),member.toString(),cutoff.toString(),now.toString(),member.toString(),member.toString())).use {
        while (it.moveToNext()) {
            val source = it.getString(3).substringBefore('#')
            val type = source.substringBefore('/')
            val state = source.substringAfter('/')
            val topic = when {
                type == "report" -> Topic.REPORT
                type == "growth" -> Topic.GROWTH
                type == "interest" || type == "goal" || Kind.values().any { kind -> kind.name == type } -> Topic.BANK
                type == "proposal" -> Topic.TASK
                state in listOf("SUBMITTED","APPROVED","REJECTED","RETURNED","CANCELLED","EXPIRED") -> Topic.TASK
                else -> continue
            }
            if (member == 0L && topic == Topic.GROWTH) continue
            if (member != 0L && state == "SUBMITTED") continue
            rows += Notice(it.getString(0),it.getLong(1),it.getLong(2),topic,source,
                it.getInt(5) == 1,it.getInt(6) == 1,it.getString(4).orEmpty())
        }
    }
    return Inbox(prefs,rows)
}

internal fun DemoStore.inbox(actor: DemoProfile) = transaction { db ->
    db.inbox(db.member(actor),clock.millis())
}

private fun SQLiteDatabase.mark(id: Long, item: Notice, read: Boolean, sent: Boolean) {
    execSQL("INSERT OR REPLACE INTO notice_marks VALUES(?,?,?,?,?)",
        arrayOf(id,item.key,item.at,if (read) 1 else 0,if (sent) 1 else 0))
}

internal fun DemoStore.markRead(actor: DemoProfile, keys: Set<String>, read: Boolean) = transaction { db ->
    val member = db.member(actor)
    val current = db.inbox(member,clock.millis())
    for (item in current.items.filter { it.key in keys }) db.mark(member,item,read,item.sent || read)
}

private fun SQLiteDatabase.needsAction(topics: Set<Topic>): Boolean {
    fun exists(query: String) = rawQuery(query,null).use { it.moveToFirst() }
    if (Topic.TASK in topics && (exists("""SELECT 1 FROM work_runs w JOIN children c ON w.child=c.id
        WHERE c.active=1 AND w.state='SUBMITTED' LIMIT 1""") ||
        exists("""SELECT 1 FROM proposals p JOIN children c ON p.child=c.id
        WHERE c.active=1 AND (SELECT state FROM proposal_events WHERE proposal=p.id ORDER BY id DESC LIMIT 1)='SUBMITTED' LIMIT 1"""))) return true
    return Topic.BANK in topics && exists("""SELECT 1 FROM requests r JOIN children c ON c.id=r.child
        WHERE c.active=1 AND ((r.stage='PENDING' AND (r.approvals & 1)=0 AND
        (r.kind!='LOAN' OR r.months IS NULL OR r.accepted=1)) OR r.stage='AWAITING_HANDOVER') LIMIT 1""")
}

// Recheck membership, current decisions and quiet hours under the same lock as delivery marks.
internal fun DemoStore.deliver(actor: DemoProfile, notify: (Boolean) -> Boolean): Boolean = transaction { db ->
    val now = clock.instant()
    val id = db.member(actor)
    val prefs = db.preferences(id)
    if (!prefs.system) return@transaction false
    val zone = db.calendar(now)?.zone ?: return@transaction false
    if (prefs.quiet(now.atZone(ZoneId.of(zone)).toLocalTime())) return@transaction false
    val fresh = db.inbox(id,now.toEpochMilli()).items.filter { !it.sent && !it.read && it.topic in prefs.topics }
    val remind = id == 0L && prefs.everyHours != null && db.needsAction(prefs.topics) &&
        db.rawQuery("SELECT lastReminder FROM notice_settings WHERE member=0",null).use {
            it.moveToFirst() && now.toEpochMilli() - it.getLong(0) >= prefs.everyHours * 3600000L
        }
    if ((!remind && fresh.isEmpty()) || !notify(remind)) return@transaction false
    for (item in fresh) db.mark(id,item,false,true)
    if (id == 0L && (remind || fresh.any { it.topic == Topic.TASK || it.topic == Topic.BANK }))
        db.execSQL("UPDATE notice_settings SET lastReminder=? WHERE member=0",arrayOf(now.toEpochMilli()))
    true
}
