package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase
import java.time.Instant
import java.time.LocalDate

internal fun SQLiteDatabase.addWork() {
    execSQL("""CREATE TABLE task_rules(task TEXT PRIMARY KEY, title TEXT NOT NULL, points INTEGER NOT NULL,
        description TEXT NOT NULL, quota INTEGER, period TEXT NOT NULL, shared INTEGER NOT NULL,
        exclusiveWork INTEGER NOT NULL, minutes INTEGER)""")
    execSQL("""CREATE TABLE task_rates(child INTEGER, task TEXT, points INTEGER NOT NULL,
        PRIMARY KEY(child,task))""")
    execSQL("INSERT INTO task_rates SELECT child,task,reward FROM catalog")
    execSQL("""CREATE TABLE work_runs(id INTEGER PRIMARY KEY, child INTEGER NOT NULL, task TEXT NOT NULL,
        title TEXT NOT NULL, description TEXT NOT NULL, rate INTEGER NOT NULL, day TEXT, free INTEGER NOT NULL,
        exclusiveWork INTEGER NOT NULL, maxMillis INTEGER, state TEXT NOT NULL, spent INTEGER NOT NULL,
        since INTEGER, awarded INTEGER NOT NULL)""")
    execSQL("CREATE INDEX work_by_task ON work_runs(task,day,state)")
    execSQL("CREATE UNIQUE INDEX one_active ON work_runs(child) WHERE state='ACTIVE'")
    // v15 had at most one run of each task per child. Keep the original event ids and
    // leave missing timestamps null. The migration never emits another reward.
    rawQuery("""SELECT e.id,e.child,e.source,e.effective,e.recorded,e.points,c.title,c.reward
        FROM events e LEFT JOIN catalog c ON c.child=e.child AND c.task=substr(e.source,1,instr(e.source,'/')-1)
        WHERE e.source LIKE 'PLANTS/%' OR e.source LIKE 'TABLE/%' ORDER BY e.id""", null).use { rows ->
        val ids = mutableMapOf<Pair<Long,DemoTask>,Long>()
        while (rows.moveToNext()) {
            val id = rows.getLong(0)
            val child = rows.getLong(1)
            val (key, step) = rows.getString(2).substringBefore('#').split('/')
            val task = DemoTask.valueOf(key)
            val at = if (rows.isNull(4)) null else rows.getLong(4)
            val first = ids.getOrPut(child to task) { id }
            if (first == id) {
                val rate = if (rows.isNull(7)) task.points else rows.getLong(7)
                execSQL("""INSERT INTO work_runs VALUES(?,?,?,?,?,?,?,0,0,NULL,?,0,?,?)""",
                    arrayOf(id,child,key,rows.getString(6).orEmpty(),"",rate,rows.getString(3),
                        step,if (step == "ACTIVE") at else null,rows.getLong(5)))
            } else updateRun(first, TaskState.valueOf(step), at, rows.getLong(5))
        }
    }
}

internal fun SQLiteDatabase.updateRun(id: Long, state: TaskState, at: Long?, points: Long) {
    execSQL("""UPDATE work_runs SET spent=spent+CASE WHEN since IS NULL OR ? IS NULL THEN 0
        ELSE max(0,?-since) END, since=?,state=?,awarded=? WHERE id=?""",
        arrayOf(at, at, if (state == TaskState.ACTIVE) at else null, state.name, points, id))
}

internal fun SQLiteDatabase.expireWork(now: Instant) {
    val time = now.toEpochMilli()
    val expired = buildList {
        rawQuery("""SELECT id,child,task FROM work_runs WHERE state='ACTIVE' AND maxMillis IS NOT NULL
            AND spent+CAST(? AS INTEGER)-since>=maxMillis""", arrayOf(time.toString())).use {
            while (it.moveToNext()) add(Triple(it.getLong(0),it.getLong(1),it.getString(2)))
        }
    }
    for ((id, child, key) in expired) {
        execSQL("""INSERT INTO events(child,source,points,minor,effective,recorded)
            VALUES(?,?,0,0,?,?)""", arrayOf(child,"$key/EXPIRED#run:$id",businessDay(now)?.toString(),time))
        execSQL("UPDATE work_runs SET state='EXPIRED',spent=maxMillis,since=NULL,closedAt=? WHERE id=?",arrayOf(time,id))
    }
}

internal fun SQLiteDatabase.workBoard(child: Long, day: LocalDate?, steps: Map<Long,List<WorkStep>>): WorkBoard {
    val rules = mutableMapOf<DemoTask, WorkRule>()
    val overrides = mutableMapOf<DemoTask, Long>()
    val runs = mutableListOf<WorkRun>()
    val blocked = mutableSetOf<DemoTask>()
    val full = mutableSetOf<DemoTask>()
    val usage = mutableMapOf<DemoTask, Int>()
    val args = arrayOf(child.toString())
    val photos = photoRefs(child)
    rawQuery("SELECT task,title,points,description,quota,period,shared,exclusiveWork,minutes,photoMode,photoLimit FROM task_rules ORDER BY rowid", null).use {
        while (it.moveToNext()) rules[DemoTask.valueOf(it.getString(0))] = WorkRule(it.getString(1), it.getLong(2),
            it.getString(3), if (it.isNull(4)) null else it.getInt(4), Window.valueOf(it.getString(5)),
            it.getInt(6) == 1, it.getInt(7) == 1, if (it.isNull(8)) null else it.getInt(8),
            PhotoMode.valueOf(it.getString(9)), it.getInt(10))
    }
    rawQuery("SELECT task,points FROM task_rates WHERE child=?",args).use {
        while (it.moveToNext()) overrides[DemoTask.valueOf(it.getString(0))] = it.getLong(1)
    }
    rawQuery("""SELECT id,child,task,title,description,rate,day,free,exclusiveWork,maxMillis,state,spent,since,awarded,photoMode,photoLimit
        FROM work_runs WHERE child=? OR state IN ('ACTIVE','SUBMITTED','RETURNED')
        OR (state='APPROVED' AND day>=?) ORDER BY id""",
        arrayOf(child.toString(),day?.minusDays(31)?.toString().orEmpty())).use {
        while (it.moveToNext()) {
            val task = DemoTask.valueOf(it.getString(2))
            val rule = rules[task]
            val own = it.getLong(1) == child
            val start = it.getString(6)?.let(LocalDate::parse)
            val free = it.getInt(7) == 1
            val state = TaskState.valueOf(it.getString(10))
            if (state.open && (it.getInt(8) == 1 || rule?.exclusive == true)) blocked += task
            if (rule?.limit != null && !free && (own || rule.shared) && (state.open || state == TaskState.APPROVED) &&
                day != null && start != null && rule.window.start(start) == rule.window.start(day)) {
                val count = (usage[task] ?: 0) + 1
                usage[task] = count
                if (count >= rule.limit) full += task
            }
            if (own) {
                val id = it.getLong(0)
                runs += WorkRun(id,task,it.getString(3),it.getString(4),it.getLong(5),start,free,
                    if (it.isNull(9)) null else it.getLong(9),state,it.getLong(11),
                    if (it.isNull(12)) null else it.getLong(12),it.getLong(13),steps[id].orEmpty(),
                    PhotoMode.valueOf(it.getString(14)),it.getInt(15),photos[id].orEmpty())
            }
        }
    }
    val proposals = proposals(child)
    for (p in proposals) if (p.state == ProposalState.AGREED) {
        rules[p.task] = WorkRule(p.title, p.offered, p.description)
    }
    return WorkBoard(rules, overrides, runs, blocked, full, proposals, retentionDays())
}
