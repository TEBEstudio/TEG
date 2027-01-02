package pl.tebestudio.teg

import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.Assume.assumeTrue
import java.io.File

/** Opt in on a disposable Android emulator only. Run connect, reboot, then disconnect. */
class DeviceRestartTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun owner(): PairingLab.Session {
        assumeTrue(InstrumentationRegistry.getArguments().getString("disposable") == "TEGQR9" &&
            Build.HARDWARE in listOf("ranchu","goldfish") && PairingLab.PROJECT == "teg-dev-qr-7f2c91")
        val file = File(context.filesDir,"test-owner")
        val secret = file.readText().trim()
        check(file.delete())
        return PairingLab.owner(secret)
    }

    @Test fun connect() {
        val parent = owner()
        val device = DeviceSession(context)
        check(!device.registered && DemoStore(context).use { it.family() == null })
        val id = freshId() + "_1"
        val store = DemoStore(context,null)
        check(store.createFamily(DemoProfile.PARENT,FamilySettings("Test","Parent","PLN","Europe/Warsaw")))
        check(store.saveChild(DemoProfile.PARENT,emptyList(),Child(0,"RestartTest",null,null,true)))
        val sync = FamilySync(store)
        PairingLab.commit(parent,PairingLab.write("children/$id",PairingLab.fields("name" to "TEST","active" to true)))
        val qr = ChildInvitation.issue(PairingLab.PROJECT,id,1)
        PairingLab.invite(parent,sync.sync(parent,id),qr,true)
        val session = device.save(PairingLab.anonymous(),id)
        PairingLab.claim(session,qr,null)
        assertEquals("RestartTest",childView(session,id).body.getString("name"))
        store.close()
        InstrumentationRegistry.getInstrumentation().sendStatus(0,android.os.Bundle().apply { putString("stream","CONNECTED") })
    }

    @Test fun disconnect() {
        val parent = owner()
        val device = DeviceSession(context)
        check(device.isChild)
        val session = device.active()
        val id = device.child
        assertEquals("RestartTest",childView(session,id).body.getString("name"))
        val slot = PairingLab.account(parent,id).slots.single()
        assertEquals(session.uid,slot.uid)
        PairingLab.revoke(parent,slot,id)
        PairingLab.commit(parent,PairingLab.write("children/$id",PairingLab.fields("active" to false),true))
        InstrumentationRegistry.getInstrumentation().sendStatus(0,android.os.Bundle().apply { putString("stream","DISCONNECTED") })
    }
}
