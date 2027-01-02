package pl.tebestudio.teg

import android.content.Context
import android.util.JsonWriter
import org.json.JSONArray
import org.json.JSONObject
import pl.tebestudio.teg.PairingLab.Session
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.UUID

private const val PATH = "family/current"
internal class DifferentFamily : Exception()
internal class FamilyCapacity : Exception()
internal class FamilyConflict : Exception()

// The wire representation is a Firestore map of tables, each a list of named row maps.
// Only the local schema supplies identifiers. No SQL, credentials, photos or files on the wire.
internal class FamilyRows(private val store: DemoStore) {
    private val db get() = store.readableDatabase
    private fun map(fields: JSONObject) = JSONObject().put("mapValue",JSONObject().put("fields",fields))
    private fun array(values: JSONArray) = JSONObject().put("arrayValue",JSONObject().put("values",values))
    private fun JSONObject.members() = getJSONObject("mapValue").optJSONObject("fields") ?: JSONObject()
    private fun JSONObject.items() = getJSONObject("arrayValue").optJSONArray("values") ?: JSONArray()

    fun encode(bytes: ByteArray, links: Set<String>): JSONObject {
        val tables = JSONObject(String(bytes, Charsets.UTF_8)).getJSONObject("tables")
        val wire = JSONObject()
        for (table in db.archiveTables(db.version)) {
            val names = db.columns(table)
            val rows = tables.getJSONArray(table)
            val out = JSONArray()
            for (i in 0 until rows.length()) {
                val row = rows.getJSONArray(i)
                val fields = JSONObject()
                names.forEachIndexed { index, name ->
                    val value = row.get(index)
                    fields.put(name,when (value) {
                        JSONObject.NULL -> JSONObject().put("nullValue",JSONObject.NULL)
                        is String -> JSONObject().put("stringValue",value)
                        is Int, is Long -> JSONObject().put("integerValue",value.toString())
                        else -> error("Unsupported column")
                    })
                }
                out.put(map(fields))
            }
            wire.put(table,array(out))
        }
        val ids = JSONArray()
        links.sorted().forEach { ids.put(JSONObject().put("stringValue",it)) }
        return JSONObject().put("links",array(ids)).put("tables",map(wire))
    }

    fun decode(doc: JSONObject): Pair<ByteArray,Set<String>> {
        require(doc.getJSONObject("schema").getInt("integerValue") == db.version)
        val links = doc.getJSONObject("links").items()
        val ids = (0 until links.length()).map { links.getJSONObject(it).getString("stringValue") }
        require(ids.all { it.matches(Regex("[a-f0-9]{32}_[1-9][0-9]{0,18}")) } &&
            ids.distinctBy { it.localId() }.size == ids.size)
        val tables = doc.getJSONObject("tables").members()
        val bytes = ByteArrayOutputStream()
        JsonWriter(bytes.writer(Charsets.UTF_8)).use { json ->
            json.beginObject().name("format").value(1L).name("schema").value(db.version.toLong())
                .name("photosIncluded").value(false).name("tables").beginObject()
            for (table in db.archiveTables(db.version)) {
                val names = db.columns(table)
                val rows = tables.getJSONObject(table).items()
                json.name(table).beginArray()
                for (i in 0 until rows.length()) {
                    val row = rows.getJSONObject(i).members()
                    json.beginArray()
                    for (name in names) {
                        val v = row.getJSONObject(name)
                        when {
                            v.has("nullValue") -> json.nullValue()
                            v.has("integerValue") -> json.value(v.getLong("integerValue"))
                            else -> json.value(v.getString("stringValue"))
                        }
                    }
                    json.endArray()
                }
                json.endArray()
            }
            json.endObject().endObject()
        }
        return bytes.toByteArray() to ids.toSet()
    }
}

private fun fingerprint(data: ByteArray, links: Set<String>): String {
    val digest = MessageDigest.getInstance("SHA-256")
    digest.update(data)
    return digest.digest(links.sorted().joinToString(",").toByteArray()).joinToString("") {
        (it.toInt() and 255).toString(16).padStart(2,'0')
    }
}

internal class CloudFamily(private val context: Context, private val store: DemoStore) {
    private val prefs = context.getSharedPreferences("family-" + PairingLab.PROJECT,Context.MODE_PRIVATE)
    val connected get() = prefs.contains("digest")
    private val family get() = store.readableDatabase.archivePolicy().family.replace("-","")

    private fun confirmed(id: String, digest: String, revision: Int) {
        check(prefs.edit().putString("family",id).putString("digest",digest)
            .putInt("revision",revision).remove("pending").commit())
    }

    fun existing(session: Session) = PairingLab.document(session,PATH)

    fun restore(session: Session, doc: JSONObject, device: DeviceSession) {
        check(!device.isChild && store.family() == null && doc.field("uid") == session.uid)
        val id = doc.field("id")
        val uuid = UUID.fromString(id.replace(Regex("(.{8})(.{4})(.{4})(.{4})(.{12})"),"$1-$2-$3-$4-$5"))
        val (bytes,links) = FamilyRows(store).decode(doc)
        val hash = fingerprint(bytes,links)
        check(doc.field("digest") == hash)
        store.transaction {
            store.restoreData(DemoProfile.PARENT,bytes,uuid.toString())
            require(links.all { id -> store.children().any { it.active && it.id == id.localId() } })
        }
        device.replaceLinks(links)
        confirmed(id,hash,doc.getJSONObject("revision").getInt("integerValue"))
    }

    // Stage a new family in memory. Only expose it locally after the server confirms the write.
    fun create(session: Session, settings: FamilySettings, device: DeviceSession) {
        check(!device.isChild && store.family() == null && !connected)
        if (existing(session) != null) throw DifferentFamily()
        DemoStore(context,null).use { draft ->
            check(draft.createFamily(DemoProfile.PARENT,settings))
            val bytes = draft.archiveData(DemoProfile.PARENT)
            val id = draft.readableDatabase.archivePolicy().family.replace("-","")
            val hash = fingerprint(bytes,emptySet())
            PairingLab.commit(session,update(session,id,bytes,emptySet(),hash,1))
            val remote = requireNotNull(existing(session))
            check(remote.field("id") == id && remote.field("digest") == hash)
            restore(session,remote,device)
        }
    }

    private fun update(session: Session, id: String, data: ByteArray, links: Set<String>,
                       digest: String, revision: Int): JSONObject {
        val fields = FamilyRows(store).encode(data,links)
        val metadata = PairingLab.fields("id" to id,"uid" to session.uid,"schema" to store.readableDatabase.version,
            "digest" to digest,"revision" to revision)
        for (key in metadata.keys()) fields.put(key,metadata.getJSONObject(key))
        val write = PairingLab.write(PATH,fields).put("currentDocument",JSONObject().put("exists",revision > 1))
            .put("updateTransforms",JSONArray().put(JSONObject().put("fieldPath","updated")
                .put("setToServerValue","REQUEST_TIME")))
        if (write.toString().toByteArray().size > 750000) throw FamilyCapacity()
        return write
    }

    // The local checkpoint advances only after acknowledgement. On a lost response compare
    // both the pending digest and the previous revision before accepting another write.
    fun publish(session: Session, links: Set<String>, vararg together: JSONObject, device: DeviceSession? = null) {
        val id = family
        if (connected && prefs.getString("family",null) != id) throw DifferentFamily()
        val data = store.archiveData(DemoProfile.PARENT)
        val hash = fingerprint(data,links)
        val prior = prefs.getString("digest",null)
        val pending = prefs.getString("pending",null)
        val last = prefs.getInt("revision",0)
        val remote = PairingLab.document(session,PATH + "?mask.fieldPaths=id&mask.fieldPaths=digest&mask.fieldPaths=revision")
        if (remote != null && remote.field("id") != id) throw DifferentFamily()
        val version = remote?.getJSONObject("revision")?.getInt("integerValue") ?: 0
        val seen = remote?.field("digest")
        if (seen == hash && version == last && prior == hash && pending == null && together.isEmpty()) return
        if (device != null && together.isEmpty() && version > last && seen != hash && prior == hash && pending == null) {
            val doc = requireNotNull(existing(session))
            if (doc.field("uid") != session.uid || doc.field("id") != id) throw DifferentFamily()
            val (bytes,newLinks) = FamilyRows(store).decode(doc)
            val remoteHash = fingerprint(bytes,newLinks)
            val remoteRevision = doc.getJSONObject("revision").getInt("integerValue")
            require(doc.field("digest") == remoteHash && remoteRevision >= version)
            try {
                store.transaction { db ->
                    store.installRecords(DemoProfile.PARENT,bytes,db.archivePolicy().family,data)
                    require(newLinks.all { link -> store.children().any { it.active && it.id == link.localId() } })
                }
            } catch (_: IllegalArgumentException) { throw FamilyConflict() }
            device.replaceLinks(newLinks)
            confirmed(id,remoteHash,remoteRevision)
            return
        }
        if (seen == hash) {
            confirmed(id,hash,version)
            if (together.isNotEmpty()) PairingLab.commit(session,*together)
            return
        }
        if (!(version == last && seen == prior || version == last + 1 && pending != null && pending == seen))
            throw FamilyConflict()
        val write = update(session,id,data,links,hash,version+1)
        check(prefs.edit().putString("pending",hash).commit())
        PairingLab.commit(session,write,*together)
        confirmed(id,hash,version+1)
    }
}
