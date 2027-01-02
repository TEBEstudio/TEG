package pl.tebestudio.teg

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import pl.tebestudio.teg.PairingLab.Session
import java.time.Instant

internal class DeviceModel(app: Application) : AndroidViewModel(app) {
    val store = DemoStore(app)
    private val device = DeviceSession(app)
    private val cloud = CloudFamily(app,store)
    private val sync = FamilySync(store) { session, writes ->
        if (cloud.connected) cloud.publish(session,device.links,*writes)
        else PairingLab.commit(session,*writes)
    }
    var shared by mutableStateOf(cloud.connected)
    var ready by mutableStateOf(!device.isChild && store.family() != null)
    var existing by mutableStateOf(false)
    private var bootstrap: Session? = null
    var authenticated by mutableStateOf(false)
    var lastSync by mutableLongStateOf(0L)
    var childMode by mutableStateOf(device.isChild)
    var started by mutableStateOf(ready)
    var busy by mutableStateOf(false)
    var error by mutableIntStateOf(0)
    var revision by mutableIntStateOf(0)
    var view by mutableStateOf<SharedView?>(null)
    var linked by mutableStateOf(device.links)
    var accounts by mutableStateOf<Map<String,PairingLab.Account>>(emptyMap())
    var invite by mutableStateOf<ChildInvitation?>(null)
    var expires by mutableLongStateOf(0L)
    var signedIn by mutableStateOf(device.registered)

    private fun work(block: () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { block() }
                error = 0
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (device.isChild) view = null
                error = when (e) {
                    is PairingLab.Denied -> R.string.device_denied
                    is DifferentFamily -> R.string.cloud_other
                    is FamilyConflict -> R.string.cloud_conflict
                    is FamilyCapacity -> R.string.cloud_limit
                    else -> R.string.device_error
                }
            } finally {
                childMode = device.isChild
                signedIn = device.registered
                linked = device.links
                shared = cloud.connected
                busy = false
            }
        }
    }

    fun leaveSetup() {
        if (busy) return
        bootstrap = null
        authenticated = false
        started = false
        error = 0
    }

    fun identify(password: String) = work {
        check(!device.isChild && !ready && store.family() == null)
        val session = PairingLab.owner(password)
        existing = cloud.existing(session) != null
        bootstrap = session
        authenticated = true
    }

    fun openFamily(settings: FamilySettings?) = work {
        check(authenticated && !device.isChild && store.family() == null && !ready)
        val session = requireNotNull(bootstrap)
        try {
            if (settings == null) {
                check(existing)
                cloud.restore(session,requireNotNull(cloud.existing(session)),device)
            } else {
                check(!existing && settings.valid)
                cloud.create(session,settings,device)
            }
        } catch (e: Exception) {
            authenticated = false
            throw e
        }
        device.save(session)
        bootstrap = null
        lastSync = System.currentTimeMillis()
        ready = true
    }

    fun connectLocal(password: String) = work {
        check(ready && !device.isChild && !cloud.connected)
        val session = if (password.isEmpty()) device.active() else PairingLab.owner(password)
        cloud.publish(session,device.links)
        device.save(session)
        lastSync = System.currentTimeMillis()
    }

    private fun refreshCode(session: Session) {
        val pending = device.pending()
        if (pending == null) {
            invite = null
            return
        }
        val doc = PairingLab.document(session,"invites/${pending.code}")
        if (doc == null || doc.field("status") != "OPEN") {
            device.pending(null)
            invite = null
        } else {
            expires = Instant.parse(doc.getJSONObject("issuedAt").getString("timestampValue")).toEpochMilli() + 300000L
            invite = pending
        }
    }

    fun refresh() {
        if (!device.registered || (!childMode && (!ready || (!shared && device.links.isEmpty())))) return
        work {
            val session = device.active()
            if (device.isChild) view = childView(session,device.child)
            else {
                if (cloud.connected) cloud.publish(session,device.links,device = device)
                refreshCode(session)
                var failed = false
                for (id in device.links) {
                    try {
                        accounts = accounts + (id to sync.sync(session,id))
                    } catch (_: Exception) { failed = true }
                }
                revision++
                if (failed) throw java.io.IOException()
                if (cloud.connected) lastSync = System.currentTimeMillis()
            }
        }
    }

    fun join(code: String) = work {
        check(store.family() == null && !started && view == null)
        val invitation = requireNotNull(ChildInvitation.parse(code,PairingLab.PROJECT))
        val session = device.save(PairingLab.anonymous(),invitation.child)
        PairingLab.claim(session,invitation,null)
        view = childView(session,invitation.child)
    }

    fun send(task: String, action: String, note: String) {
        val current = view ?: return
        if (!childMode || current.status == "PENDING") return
        work {
            val session = device.active()
            sendCommand(session,device.child,current.stamp,task,action,note)
            view = childView(session,device.child)
        }
    }

    fun request(kind: Kind, units: Long, note: String) {
        val current = view ?: return
        if (!childMode || current.status == "PENDING") return
        work {
            val session = device.active()
            sendRequest(session,device.child,current.stamp,kind,units,note)
            view = childView(session,device.child)
        }
    }

    fun issue(child: Child) = work {
        check(cloud.connected && !device.isChild && child.active && store.children().contains(child))
        val session = device.active()
        cloud.publish(session,device.links)
        val previous = device.links.singleOrNull { it.localId() == child.id }
        val id = previous ?: freshId() + "_" + child.id
        val path = "children/$id"
        if (previous == null) {
            PairingLab.commit(session,PairingLab.write(path,PairingLab.fields("name" to "TEST", "active" to true)))
            device.save(session)
            device.track(id,true)
            cloud.publish(session,device.links)
        }
        refreshCode(session)
        check(invite == null)
        val account = sync.sync(session,id)
        accounts = accounts + (id to account)
        val slot = (1..5).first { n -> account.slots.none { it.number == n } }
        val qr = ChildInvitation.issue(PairingLab.PROJECT,id,slot)
        device.pending(qr)
        PairingLab.invite(session,account,qr,true)
        refreshCode(session)
    }

    fun cancelCode() = work {
        val session = device.active()
        PairingLab.cancel(session,requireNotNull(device.pending()))
        refreshCode(session)
    }

    fun revoke(id: String, slot: PairingLab.Slot) = work {
        check(!device.isChild && id in device.links)
        val session = device.active()
        PairingLab.revoke(session,slot,id)
        accounts = accounts + (id to PairingLab.account(session,id))
    }

    fun unlink(id: String) = work {
        check(!device.isChild && id in device.links)
        val session = device.active()
        val path = "children/$id"
        val remote = requireNotNull(PairingLab.document(session,path))
        if (remote.getJSONObject("active").getBoolean("booleanValue")) {
            check(PairingLab.account(session,id).slots.isEmpty() && device.pending()?.child != id)
            PairingLab.commit(session,PairingLab.write(path,PairingLab.fields("active" to false),true))
        }
        device.track(id,false)
        if (cloud.connected) cloud.publish(session,device.links)
        accounts = accounts - id
    }

    override fun onCleared() {
        store.close()
    }
}
