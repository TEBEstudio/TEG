package pl.tebestudio.teg

import org.json.JSONArray
import org.json.JSONObject
import pl.tebestudio.teg.PairingLab.Session
import pl.tebestudio.teg.PairingLab.commit
import pl.tebestudio.teg.PairingLab.document
import pl.tebestudio.teg.PairingLab.fields
import pl.tebestudio.teg.PairingLab.write
import java.security.MessageDigest
import java.util.UUID

internal fun JSONObject.field(key: String) = getJSONObject(key).getString("stringValue")
internal fun freshId() = UUID.randomUUID().toString().replace("-", "")
internal fun String.localId() = substringAfterLast('_').toLong()

internal class SharedView(val stamp: String, val body: JSONObject, val status: String = "") {
    val tasks get() = body.getJSONArray("tasks")
    fun update(id: String) = write("children/$id/view/current",
        fields("stamp" to stamp, "body" to body.toString()))
}

internal fun childView(session: Session, id: String): SharedView {
    val pending = document(session,"children/$id/commands/${session.uid}")
    val view = document(session,"children/$id/view/current") ?: throw PairingLab.Denied()
    return SharedView(view.field("stamp"),JSONObject(view.field("body")), pending?.field("status").orEmpty())
}

internal fun sendCommand(session: Session, id: String, stamp: String, task: String, action: String, note: String) {
    commit(session, write("children/$id/commands/${session.uid}", fields("status" to "PENDING",
        "stamp" to stamp, "nonce" to freshId(), "task" to task, "action" to action, "note" to note)))
}

internal fun sendRequest(session: Session, id: String, stamp: String, kind: Kind, units: Long, note: String) {
    require(kind in listOf(Kind.EXCHANGE,Kind.DEPOSIT,Kind.WITHDRAWAL) && units in 1..MAX_OPERATION)
    commit(session, write("children/$id/commands/${session.uid}", fields("status" to "PENDING",
        "stamp" to stamp, "nonce" to freshId(), "action" to kind.name, "units" to units.toInt(), "note" to note)))
}

private fun DemoAccounts.actions(task: DemoTask): List<String> {
    val run = work.open(task)
    val state = family.state(task)
    if (!child.active || savings?.blocked != null) return emptyList()
    return buildList {
        if (state == TaskState.ACTIVE && run?.canSubmit == true) add("SUBMIT")
        if ((!state.open || state == TaskState.RETURNED) && TaskState.ACTIVE !in family.states.values &&
            (run != null || (task !in work.full && task !in work.blocked &&
                work.rules[task]?.photos != PhotoMode.REQUIRED))) add("START")
        if (state.open) add("WITHDRAW")
    }
}

// Explicit allowlist. No roster, other child's data, family backup or credentials.
internal fun DemoAccounts.shared(currency: String): SharedView {
    require(child.active)
    val tasks = JSONArray()
    for (task in (work.rules.keys + DemoTask.values()).distinct().sortedBy { it.name }) {
        val run = work.open(task)
        val rule = work.rules[task]
        tasks.put(JSONObject().put("id",task.name).put("state",family.state(task).name)
            .put("title",run?.title ?: rule?.title ?: catalog[task]?.title.orEmpty())
            .put("description",run?.description ?: rule?.description.orEmpty())
            .put("feedback",run?.steps?.lastOrNull { it.byParent }?.note.orEmpty())
            .put("rate",run?.rate ?: rateFor(task)).put("actions",JSONArray(actions(task))))
    }
    val targets = JSONArray()
    goals.filterNot { it.archived }.forEach {
        targets.put(JSONObject().put("title",it.name).put("target",it.target).put("progress",it.progress(this)))
    }
    val body = JSONObject().put("name",child.name).put("currency",currency)
        .put("version",version).put("revision",revision).put("points",points).put("minor",minor)
        .put("available",available).put("tasks",tasks).put("goals",targets)
    body.put("availablePoints",availablePoints)
    policies.effective?.let { body.put("packetPoints",it.points).put("packetMinor",it.minor) }
    val bank = JSONArray()
    requests.asSequence().filter { it.kind in listOf(Kind.DEPOSIT,Kind.WITHDRAWAL,Kind.EXCHANGE) }
        .sortedByDescending { it.id }.take(30).forEach { request ->
            val item = JSONObject().put("kind",request.kind.name).put("stage",request.stage.name)
                .put("amount",request.amount)
            request.quote?.let {
                item.put("count",it.count).put("points",it.rate.points).put("minor",it.rate.minor)
            }
            bank.put(item)
        }
    body.put("requests",bank)
    val digest = MessageDigest.getInstance("SHA-256").digest(body.toString().toByteArray())
    val stamp = digest.take(16).joinToString("") { (it.toInt() and 255).toString(16).padStart(2,'0') }
    return SharedView(stamp,body)
}

internal class FamilySync(
    private val store: DemoStore,
    private val publish: (Session, Array<JSONObject>) -> Unit = { session, writes -> commit(session,*writes) }
) {
    fun snapshot(id: String) = store.read(id.localId()).shared(requireNotNull(store.family()).currency)

    // Keep the last receipt per device inside the same SQLite transaction as the event.
    // If the Firestore acknowledgement was lost, retry the acknowledgement only.
    private fun apply(id: String, uid: String, cmd: JSONObject): Boolean = store.transaction { db ->
        db.execSQL("CREATE TABLE IF NOT EXISTS device_receipts(uid TEXT PRIMARY KEY, nonce TEXT, result INTEGER)")
        val nonce = cmd.field("nonce")
        db.rawQuery("SELECT result FROM device_receipts WHERE uid=? AND nonce=?",arrayOf(uid,nonce)).use {
            if (it.moveToFirst()) return@transaction it.getInt(0) == 1
        }
        val state = store.read(id.localId())
        val actor = DemoProfile.child(state.child.id)
        val action = cmd.field("action")
        val note = cmd.field("note")
        val current = state.shared(requireNotNull(store.family()).currency).stamp == cmd.field("stamp")
        val applied = when {
            !current -> false
            cmd.has("units") -> {
                val units = cmd.getJSONObject("units").getLong("integerValue")
                val kind = Kind.valueOf(action)
                val result = when (kind) {
                    Kind.EXCHANGE -> store.exchange(actor,state,units)
                    Kind.DEPOSIT, Kind.WITHDRAWAL -> store.cash(actor,state,kind,units,note)
                    else -> state
                }
                result.requests.any { r -> r.kind == kind && r.stage == Stage.PENDING &&
                    state.requests.none { it.id == r.id } }
            }
            else -> {
                val task = DemoTask.valueOf(cmd.field("task"))
                val valid = (task in state.work.rules || task in DemoTask.values()) &&
                    action in state.actions(task) && (note.isEmpty() || (action == "SUBMIT" && validText(note,1000)))
                valid && store.act(actor,task,state,
                    if (action == "WITHDRAW") Review.CANCEL else Review.APPROVE,note).family.state(task) ==
                    when (action) {
                        "START" -> TaskState.ACTIVE
                        "SUBMIT" -> TaskState.SUBMITTED
                        else -> TaskState.CANCELLED
                    }
            }
        }
        db.execSQL("INSERT OR REPLACE INTO device_receipts VALUES(?,?,?)",
            arrayOf(uid,nonce,if (applied) 1 else 0))
        applied
    }

    fun sync(session: Session, id: String): PairingLab.Account {
        val account = PairingLab.account(session,id)
        val path = "children/$id"
        var stamp = document(session,"$path/view/current")?.field("stamp")
        for (slot in account.slots) {
            val queue = "$path/commands/${slot.uid}"
            val cmd = document(session,queue) ?: continue
            if (cmd.field("status") != "PENDING") continue
            val result = if (apply(id,slot.uid,cmd)) "APPLIED" else "REFUSED"
            val view = snapshot(id)
            publish(session,arrayOf(write(queue,fields("status" to result),true),view.update(id)))
            stamp = view.stamp
        }
        val latest = snapshot(id)
        if (latest.stamp != stamp) publish(session,arrayOf(latest.update(id)))
        return account
    }
}
