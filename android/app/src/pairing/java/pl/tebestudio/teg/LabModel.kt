package pl.tebestudio.teg

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.*
import kotlinx.coroutines.*

internal enum class LabRole { OWNER, CHILD }

// No session or invitation survives process death or local logout in this test build.
internal class LabModel : ViewModel() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var session: PairingLab.Session? = null
    var role by mutableStateOf<LabRole?>(null)
        private set
    var account by mutableStateOf<PairingLab.Account?>(null)
        private set
    var invitation by mutableStateOf<ChildInvitation?>(null)
        private set
    var validUntil: java.time.Instant = java.time.Instant.EPOCH
        private set
    var name by mutableStateOf("")
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableIntStateOf(0)
        private set
    var connected by mutableStateOf(false)
        private set

    override fun onCleared() { scope.cancel() }

    fun select(value: LabRole?) {
        if (busy) return
        session = null
        invitation = null
        account = null
        message = 0
        connected = false
        name = ""
        role = value
    }

    private fun perform(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        message = 0
        scope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: PairingLab.Denied) {
                if (role == LabRole.CHILD) {
                    connected = false
                    invitation = null
                    session = null
                    message = R.string.lab_denied
                } else message = R.string.lab_err_owner
            } catch (_: java.io.IOException) {
                message = R.string.lab_failed
            } catch (_: org.json.JSONException) {
                message = R.string.lab_failed
            } finally { busy = false }
        }
    }

    private suspend fun reload(user: PairingLab.Session) {
        val state = withContext(Dispatchers.IO) { PairingLab.account(user) }
        session = user
        account = state
        val current = invitation ?: return
        if (state.slots.any { it.number == current.slot && it.code == current.code }) {
            invitation = null
            message = R.string.lab_paired
        }
    }

    fun login(password: String) = perform {
        reload(withContext(Dispatchers.IO) { PairingLab.owner(password) })
    }

    fun refresh() = perform { reload(requireNotNull(session)) }

    fun issue() = perform {
        val state = requireNotNull(account)
        val slot = (1..5).firstOrNull { n -> state.slots.none { it.number == n } } ?: return@perform
        val code = ChildInvitation.issue(PairingLab.PROJECT,PairingLab.CHILD,slot)
        val user = requireNotNull(session)
        val until = java.time.Instant.now().plusSeconds(5 * 60L)
        withContext(Dispatchers.IO) { PairingLab.invite(user,state,code,until) }
        validUntil = until
        invitation = code
    }

    fun cancel() = perform {
        val code = requireNotNull(invitation)
        val user = requireNotNull(session)
        withContext(Dispatchers.IO) { PairingLab.cancel(user,code) }
        invitation = null
        message = R.string.lab_cancelled
    }

    fun remove(slot: PairingLab.Slot) = perform {
        val user = requireNotNull(session)
        withContext(Dispatchers.IO) { PairingLab.revoke(user,slot) }
        reload(user)
        message = R.string.lab_removed
    }

    fun join(input: String, childName: String) = perform {
        val code = InvitationQr.parse(input.trim())
        if (code == null) {
            message = R.string.lab_invalid
            return@perform
        }
        val user = withContext(Dispatchers.IO) { PairingLab.anonymous() }
        name = childName.trim()
        session = user
        invitation = code
        val submittedName = name
        withContext(Dispatchers.IO) { PairingLab.claim(user,code,submittedName) }
        verifyNow()
    }

    private suspend fun verifyNow() {
        val code = requireNotNull(invitation)
        val user = requireNotNull(session)
        val submittedName = name
        connected = false
        withContext(Dispatchers.IO) { PairingLab.verify(user,code,submittedName) }
        connected = true
        message = R.string.lab_connected
    }

    fun verify() = perform { verifyNow() }
}
