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
    private val internet = BuildConfig.TEG_CLIENT.isNotEmpty()
    val PROJECT = if (internet) "teg-dev-qr-7f2c91" else "demo-teg-stage-c"
    private val key = BuildConfig.TEG_CLIENT.ifEmpty { "demo-key" }
    private val authRoot = if (internet) "https://" else "http://127.0.0.1:19099/"
    const val CHILD = "lab-alfa"
    private val ROOT = "projects/$PROJECT/databases/(default)/documents"
    private val DB = if (internet) "https://firestore.googleapis.com/v1/$ROOT" else "http://127.0.0.1:18080/v1/$ROOT"
    private val AUTH = "${authRoot}identitytoolkit.googleapis.com/v1/accounts:"
    private val id = Regex("[a-zA-Z0-9_-]{1,128}")

    class Session(val uid: String, val token: String, val refresh: String)
    class Denied(val status: Int = 403) : IOException()
    class Slot(val number: Int, val uid: String, val code: String)
    class Account(val generation: Int, val slots: List<Slot>)

    private fun request(url: String, session: Session? = null, data: JSONObject? = null, form: String? = null): JSONObject {
        val conn = URL(url).openConnection(Proxy.NO_PROXY) as HttpURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.useCaches = false
            conn.connectTimeout = 5000
            conn.readTimeout = 10000
            if (session != null) conn.setRequestProperty("Authorization","Bearer ${session.token}")
            if (data != null || form != null) {
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type",if (form == null) "application/json" else "application/x-www-form-urlencoded")
                conn.outputStream.use { it.write((form ?: data.toString()).toByteArray()) }
            }
            when (conn.responseCode) {
                200 -> return JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                400,401,403,404 -> throw Denied(conn.responseCode)
                else -> throw IOException()
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun auth(action: String, data: JSONObject): Session {
        val r = request("$AUTH$action?key=$key",data = data.put("returnSecureToken",true))
        val uid = r.getString("localId")
        if (!id.matches(uid)) throw Denied()
        return Session(uid,r.getString("idToken"),r.getString("refreshToken"))
    }

    fun owner(password: String) = auth("signInWithPassword",JSONObject()
        .put("email","owner@example.invalid").put("password",password))

    fun renew(uid: String, refresh: String): Session {
        val r = request("${authRoot}securetoken.googleapis.com/v1/token?key=$key",
            form = "grant_type=refresh_token&refresh_token=" + java.net.URLEncoder.encode(refresh,"UTF-8"))
        if (r.getString("user_id") != uid || !id.matches(uid)) throw Denied()
        return Session(uid,r.getString("id_token"),r.getString("refresh_token"))
    }

    fun anonymous() = auth("signUp",JSONObject())

    fun fields(vararg values: Pair<String,Any>): JSONObject = JSONObject().apply {
        for ((key,value) in values) put(key,when (value) {
            is Boolean -> JSONObject().put("booleanValue",value)
            is Int -> JSONObject().put("integerValue",value.toString())
            is Instant -> JSONObject().put("timestampValue",value.toString())
            is String -> JSONObject().put("stringValue",value)
            else -> error("Field type")
        })
    }

    fun write(path: String, values: JSONObject, patch: Boolean = false): JSONObject =
        JSONObject().put("update",JSONObject().put("name","$ROOT/$path").put("fields",values)).apply {
            if (patch) put("updateMask",JSONObject().put("fieldPaths",values.names()))
        }

    fun commit(session: Session, vararg writes: JSONObject) {
        val result = request("$DB:commit",session,JSONObject().put("writes",JSONArray(writes.toList())))
        if (result.getJSONArray("writeResults").length() != writes.size) throw IOException()
    }

    private fun JSONObject.text(key: String) = getJSONObject(key).getString("stringValue")

    fun document(session: Session, path: String): JSONObject? = try {
        request("$DB/$path",session).getJSONObject("fields")
    } catch (e: Denied) {
        if (e.status == 404) null else throw e
    }

    fun account(session: Session, child: String = CHILD): Account {
        require(id.matches(child))
        val profilePath = "children/$child"
        val profile = request("$DB/$profilePath",session).getJSONObject("fields")
        if (!profile.getJSONObject("active").getBoolean("booleanValue")) throw Denied()
        val generation = profile.optJSONObject("generation")?.getInt("integerValue") ?: 0
        val rows = request("$DB/$profilePath/slots",session).optJSONArray("documents") ?: JSONArray()
        val slots = (0 until rows.length()).map {
            val row = rows.getJSONObject(it)
            val n = row.getString("name").substringAfterLast('/').toInt()
            val uid = row.getJSONObject("fields").text("uid")
            if (n !in 1..5 || !id.matches(uid)) throw Denied()
            Slot(n,uid,row.getJSONObject("fields").text("code"))
        }.sortedBy { it.number }
        return Account(generation,slots)
    }

    fun invite(session: Session, account: Account, invitation: ChildInvitation, qrOnly: Boolean = false) {
        commit(session,write("invites/${invitation.code}", fields(
            "status" to "OPEN", "child" to invitation.child, "slot" to invitation.slot.toString(),
            "generation" to account.generation).apply { if (qrOnly) put("qrOnly",JSONObject().put("booleanValue",true)) }).put("updateTransforms", JSONArray().put(
                JSONObject().put("fieldPath","issuedAt").put("setToServerValue","REQUEST_TIME"))))
    }

    fun cancel(session: Session, invitation: ChildInvitation) {
        commit(session,write("invites/${invitation.code}",fields("status" to "REVOKED"),true))
    }

    fun claim(session: Session, invitation: ChildInvitation, name: String?) {
        val uid = session.uid
        val code = invitation.code
        val n = invitation.slot.toString()
        commit(session,
            write("invites/$code",fields("status" to "USED","uid" to uid),true),
            write("devices/$uid",fields("child" to invitation.child,"slot" to n,"code" to code,
                "active" to true).apply { if (name != null) put("name", JSONObject().put("stringValue",name)) }),
            write("children/${invitation.child}/slots/$n",fields("uid" to uid,"code" to code)))
    }

    fun verify(session: Session, invitation: ChildInvitation, name: String) {
        val d = request("$DB/devices/${session.uid}",session).getJSONObject("fields")
        if (!d.getJSONObject("active").getBoolean("booleanValue") || d.text("child") != invitation.child ||
            d.text("name") != name || d.text("code") != invitation.code ||
            d.text("slot") != invitation.slot.toString()) throw Denied()
    }

    fun revoke(session: Session, slot: Slot, child: String = CHILD) {
        require(id.matches(child))
        commit(session,write("devices/${slot.uid}",fields("active" to false),true),
            JSONObject().put("delete","$ROOT/children/$child/slots/${slot.number}"))
    }
}
