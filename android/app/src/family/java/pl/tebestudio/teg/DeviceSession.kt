package pl.tebestudio.teg

import android.content.Context
import android.os.SystemClock
import android.util.Base64
import org.json.JSONObject
import pl.tebestudio.teg.PairingLab.Session

/** Calls are serialized by the device controller. No parent secret is sent by QR. */
internal class DeviceSession(context: Context) {
    private val prefs = context.getSharedPreferences("device-" + PairingLab.PROJECT, Context.MODE_PRIVATE)
    private val alias = "teg-device-" + PairingLab.PROJECT
    private var current: Session? = null
    private var renewed = 0L
    val isChild get() = prefs.contains("child")
    val child get() = requireNotNull(prefs.getString("child", null))
    val registered get() = prefs.contains("session")
    val links get() = prefs.getStringSet("links", emptySet()).orEmpty().toSet()

    fun replaceLinks(ids: Set<String>) {
        check(!isChild && prefs.edit().putStringSet("links",ids).commit())
    }

    fun track(id: String, enabled: Boolean) {
        check(!isChild)
        check(prefs.edit().putStringSet("links",if (enabled) links + id else links - id).commit())
    }

    fun pending(): ChildInvitation? {
        val raw = prefs.getString("pending",null) ?: return null
        val plain = codec(false).open(Base64.decode(raw,Base64.NO_WRAP))
        return requireNotNull(ChildInvitation.parse(String(plain,Charsets.UTF_8),PairingLab.PROJECT))
    }

    fun pending(invite: ChildInvitation?) {
        check(!isChild)
        val encoded = invite?.let {
            Base64.encodeToString(codec(true).seal(it.payload().toByteArray()),Base64.NO_WRAP)
        }
        check(prefs.edit().putString("pending",encoded).commit())
    }

    private fun codec(create: Boolean) = ArchiveCodec(deviceKey(alias, create), alias)

    fun save(session: Session, profile: String? = null): Session {
        check(!isChild || profile != null)
        check(profile == null || !registered || isChild)
        val plain = JSONObject().put("uid",session.uid).put("refresh",session.refresh)
            .put("profile",profile.orEmpty()).toString()
        val sealed = codec(true).seal(plain.toByteArray())
        val editor = prefs.edit().putString("session",Base64.encodeToString(sealed,Base64.NO_WRAP))
        if (profile != null) editor.putString("child",profile)
        check(editor.commit())
        renewed = SystemClock.elapsedRealtime()
        current = session
        return session
    }

    fun active(): Session {
        current?.let { if (SystemClock.elapsedRealtime() - renewed < 50 * 60_000L) return it }
        val raw = Base64.decode(requireNotNull(prefs.getString("session",null)),Base64.NO_WRAP)
        val data = JSONObject(String(codec(false).open(raw), Charsets.UTF_8))
        val profile = if (isChild) child else null
        check(profile.orEmpty() == data.getString("profile"))
        return save(PairingLab.renew(data.getString("uid"), data.getString("refresh")),profile)
    }
}
