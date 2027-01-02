package pl.tebestudio.teg

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL
import java.time.Instant

// Test transport only. No project, hostname or credential is taken from a scanned URI.
internal object PairingLab {
    const val PROJECT = "demo-teg-stage-c"
    const val CHILD = "lab-alfa"
    private const val PROFILE = "children/$CHILD"
    private const val ROOT = "projects/$PROJECT/databases/(default)/documents"
    private const val DB = "http://127.0.0.1:18080/v1/$ROOT"
    private const val AUTH = "http://127.0.0.1:19099/identitytoolkit.googleapis.com/v1/accounts:"
    private val id = Regex("[a-zA-Z0-9_-]{1,128}")

    class Session(val uid: String, val token: String)
    class Denied : IOException()
    class Slot(val number: Int, val uid: String, val code: String)
    class Account(val generation: Int, val slots: List<Slot>)

    private fun request(url: String, session: Session? = null, data: JSONObject? = null): JSONObject {
        val conn = URL(url).openConnection(Proxy.NO_PROXY) as HttpURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.useCaches = false
            conn.connectTimeout = 5000
            conn.readTimeout = 10000
            if (session != null) conn.setRequestProperty("Authorization","Bearer ${session.token}")
            if (data != null) {
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type","application/json")
                conn.outputStream.use { it.write(data.toString().toByteArray()) }
            }
            when (conn.responseCode) {
                200 -> return JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                400,401,403,404 -> throw Denied()
                else -> throw IOException()
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun auth(action: String, data: JSONObject): Session {
        val r = request("$AUTH$action?key=demo-key",data = data.put("returnSecureToken",true))
        val uid = r.getString("localId")
        if (!id.matches(uid)) throw Denied()
        return Session(uid,r.getString("idToken"))
    }

    fun owner(password: String) = auth("signInWithPassword",JSONObject()
        .put("email","owner@example.invalid").put("password",password))

    fun anonymous() = auth("signUp",JSONObject())

    private fun fields(vararg values: Pair<String,Any>): JSONObject = JSONObject().apply {
        for ((key,value) in values) put(key,when (value) {
            is Boolean -> JSONObject().put("booleanValue",value)
            is Int -> JSONObject().put("integerValue",value.toString())
            is Instant -> JSONObject().put("timestampValue",value.toString())
            is String -> JSONObject().put("stringValue",value)
            else -> error("Field type")
        })
    }

    private fun write(path: String, values: JSONObject, patch: Boolean = false): JSONObject =
        JSONObject().put("update",JSONObject().put("name","$ROOT/$path").put("fields",values)).apply {
            if (patch) put("updateMask",JSONObject().put("fieldPaths",values.names()))
        }

    private fun commit(session: Session, vararg writes: JSONObject) {
        val result = request("$DB:commit",session,JSONObject().put("writes",JSONArray(writes.toList())))
        if (result.getJSONArray("writeResults").length() != writes.size) throw IOException()
    }

    private fun JSONObject.text(key: String) = getJSONObject(key).getString("stringValue")

    fun account(session: Session): Account {
        val profile = request("$DB/$PROFILE",session).getJSONObject("fields")
        if (!profile.getJSONObject("active").getBoolean("booleanValue")) throw Denied()
        val generation = profile.optJSONObject("generation")?.getInt("integerValue") ?: 0
        val rows = request("$DB/$PROFILE/slots",session).optJSONArray("documents") ?: JSONArray()
        val slots = (0 until rows.length()).map {
            val row = rows.getJSONObject(it)
            val n = row.getString("name").substringAfterLast('/').toInt()
            val uid = row.getJSONObject("fields").text("uid")
            if (n !in 1..5 || !id.matches(uid)) throw Denied()
            Slot(n,uid,row.getJSONObject("fields").text("code"))
        }.sortedBy { it.number }
        return Account(generation,slots)
    }

    fun invite(session: Session, account: Account, invitation: ChildInvitation) {
        commit(session,write("invites/${invitation.code}", fields(
            "status" to "OPEN", "child" to CHILD, "slot" to invitation.slot.toString(),
            "generation" to account.generation)).put("updateTransforms", JSONArray().put(
                JSONObject().put("fieldPath","issuedAt").put("setToServerValue","REQUEST_TIME"))))
    }

    fun cancel(session: Session, invitation: ChildInvitation) {
        commit(session,write("invites/${invitation.code}",fields("status" to "REVOKED"),true))
    }

    fun claim(session: Session, invitation: ChildInvitation, name: String) {
        val uid = session.uid
        val code = invitation.code
        val n = invitation.slot.toString()
        commit(session,
            write("invites/$code",fields("status" to "USED","uid" to uid),true),
            write("devices/$uid",fields("child" to CHILD,"slot" to n,"code" to code,
                "name" to name,"active" to true)),
            write("$PROFILE/slots/$n",fields("uid" to uid,"code" to code)))
    }

    fun verify(session: Session, invitation: ChildInvitation, name: String) {
        val d = request("$DB/devices/${session.uid}",session).getJSONObject("fields")
        if (!d.getJSONObject("active").getBoolean("booleanValue") || d.text("child") != CHILD ||
            d.text("name") != name || d.text("code") != invitation.code ||
            d.text("slot") != invitation.slot.toString()) throw Denied()
    }

    fun revoke(session: Session, slot: Slot) {
        commit(session,write("devices/${slot.uid}",fields("active" to false),true),
            JSONObject().put("delete","$ROOT/$PROFILE/slots/${slot.number}"))
    }
}
