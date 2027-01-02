package pl.tebestudio.teg

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.Assume.assumeTrue
import java.io.File

class DeviceFlowTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun denied(block: () -> Unit) {
        try {
            block()
            fail("Access should be denied")
        } catch (e: PairingLab.Denied) { assertEquals(403,e.status) }
    }

    private fun family(): DemoStore = DemoStore(context,null).apply {
        check(createFamily(DemoProfile.PARENT,FamilySettings("Test","Parent","PLN","Europe/Warsaw")))
        for (name in listOf("First","HiddenSibling"))
            check(saveChild(DemoProfile.PARENT,children(),Child(0,name,null,null,true)))
    }

    @Test fun projectedStateExcludesSibling() {
        family().use {
            val first = it.read(1).shared("PLN")
            assertFalse(first.body.toString().contains("HiddenSibling"))
            assertEquals(first.stamp,it.read(1).shared("PLN").stamp)
            assertNotEquals(first.stamp,it.read(2).shared("PLN").stamp)
        }
    }

    // Only the synthetic test project, on a fresh isolated AVD. No password in the runner arguments.
    @Test fun sparkRoundTrip() {
        val secret = File(context.filesDir,"test-owner")
        assumeTrue(PairingLab.PROJECT == "teg-dev-qr-7f2c91" && secret.isFile)
        val password = secret.readText().trim()
        check(secret.delete())
        val owner = PairingLab.owner(password)
        val id = freshId() + "_1"
        val path = "children/$id"
        val store = family()
        val sync = FamilySync(store)
        PairingLab.commit(owner,PairingLab.write(path,PairingLab.fields("name" to "TEST","active" to true)))
        val account = sync.sync(owner,id)
        val one = PairingLab.anonymous()
        val two = PairingLab.anonymous()
        val canceled = ChildInvitation.issue(PairingLab.PROJECT,id,1)
        PairingLab.invite(owner,account,canceled,true)
        PairingLab.cancel(owner,canceled)
        denied { PairingLab.claim(one,canceled,null) }
        val qr = ChildInvitation.issue(PairingLab.PROJECT,id,1)
        PairingLab.invite(owner,account,qr,true)
        val image = InvitationQr.encode(qr)
        val width = image.width * 4
        val scan = ByteArray(width*width) { if (image[(it%width)/4,it/width/4]) 0 else -1 }
        val code = requireNotNull(InvitationQr.decode(scan,width,width,width))
        val parsed = requireNotNull(ChildInvitation.parse(code,PairingLab.PROJECT))
        PairingLab.claim(one,parsed,null)
        denied { PairingLab.claim(two,parsed,null) }
        denied { childView(two,id) }
        val isolated = object : android.content.ContextWrapper(context) {
            override fun getSharedPreferences(name: String, mode: Int) =
                context.getSharedPreferences("flow-test-$name",mode)
        }
        DeviceSession(isolated).save(one,id)
        val restored = DeviceSession(isolated)
        assertTrue(restored.isChild)
        assertEquals(id,restored.child)
        val renewed = restored.active()
        assertEquals(one.uid,renewed.uid)
        val view = childView(renewed,id)
        assertEquals("First",view.body.getString("name"))
        sendCommand(renewed,id,view.stamp,"PLANTS","START","")
        val slot = sync.sync(owner,id).slots.single()
        val active = childView(one,id)
        assertEquals("APPLIED",active.status)
        assertNotEquals(view.stamp,active.stamp)
        sendCommand(one,id,active.stamp,"PLANTS","SUBMIT","Synthetic note")
        sync.sync(owner,id)
        val submitted = childView(one,id)
        assertEquals("APPLIED",submitted.status)
        assertEquals(0L,submitted.body.getLong("points"))
        assertEquals("SUBMITTED",submitted.tasks.getJSONObject(0).getString("state"))
        sync.sync(owner,id)
        assertEquals(submitted.stamp,childView(one,id).stamp)
        val parent = DemoProfile.PARENT
        val credited = store.act(parent,DemoTask.PLANTS,store.read(1))
        assertEquals(10L,credited.points)
        store.configure(parent,credited,true,Rate(2,100))
        sync.sync(owner,id)
        val offered = childView(one,id)
        assertEquals(2L,offered.body.getLong("packetPoints"))
        sendRequest(one,id,offered.stamp,Kind.EXCHANGE,3,"")
        sync.sync(owner,id)
        val pending = store.read(1)
        assertEquals(3L,pending.pending.single().quote?.count)
        assertEquals(4L,pending.availablePoints)
        val changed = store.configure(parent,pending,true,Rate(5,300))
        val paid = store.decide(parent,changed,pending.pending.single().id,Decision.APPROVE)
        assertEquals(300L,paid.minor)
        assertEquals(4L,paid.points)
        sync.sync(owner,id)
        val after = childView(one,id)
        assertEquals(5L,after.body.getLong("packetPoints"))
        assertEquals(2L,after.body.getJSONArray("requests").getJSONObject(0).getLong("points"))
        sendRequest(one,id,after.stamp,Kind.WITHDRAWAL,400,"")
        sync.sync(owner,id)
        val rejected = childView(one,id)
        assertEquals("REFUSED",rejected.status)
        sendRequest(one,id,rejected.stamp,Kind.DEPOSIT,100,"Synthetic")
        sync.sync(owner,id)
        assertEquals(300L,store.read(1).minor)
        assertEquals(Kind.DEPOSIT,store.read(1).pending.single().kind)
        sendRequest(one,id,childView(one,id).stamp,Kind.WITHDRAWAL,150,"")
        sync.sync(owner,id)
        assertEquals(150L,store.read(1).available)
        assertEquals(300L,store.read(1).minor)
        assertEquals(2,store.read(1).pending.size)
        PairingLab.revoke(owner,slot,id)
        store.close()
        denied { childView(one,id) }
        PairingLab.commit(owner,PairingLab.write(path,PairingLab.fields("active" to false),true))
    }
}
