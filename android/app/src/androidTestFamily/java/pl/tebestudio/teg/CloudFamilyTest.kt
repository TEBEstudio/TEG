package pl.tebestudio.teg

import android.content.ContextWrapper
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.Assume.assumeTrue
import java.io.File

class CloudFamilyTest {
    private val app = InstrumentationRegistry.getInstrumentation().targetContext
    private fun isolated(): ContextWrapper = object : ContextWrapper(app) {
        private val prefix = freshId()
        override fun getSharedPreferences(name: String, mode: Int) =
            app.getSharedPreferences(prefix + name,mode)
    }

    @Test fun createRestoreAndRefuseStaleWriter() {
        assumeTrue(PairingLab.PROJECT == "demo-teg-stage-c")
        val fixture = File(app.filesDir,"emulator-owner")
        val password = fixture.readText().trim()
        check(fixture.delete())
        val owner = PairingLab.owner(password)
        val context = isolated()
        val device = DeviceSession(context)
        val original = DemoStore(app,null)
        val cloud = CloudFamily(context,original)
        val settings = FamilySettings("Test / ą","Parent","PLN","Europe/Warsaw")
        assertNull(cloud.existing(owner))
        cloud.create(owner,settings,device)
        assertTrue(cloud.connected)
        assertEquals(settings,original.family())
        val parent = DemoProfile.PARENT
        assertTrue(original.saveChild(parent,emptyList(),Child(0,"A",null,null,true)))
        val actor = DemoProfile.child(1)
        val active = original.act(actor,DemoTask.TABLE,original.read(1))
        val submitted = original.act(actor,DemoTask.TABLE,active,note = "Łódź / 1")
        original.act(parent,DemoTask.TABLE,submitted)
        val links = setOf(freshId()+"_1")
        cloud.publish(owner,links)
        val saved = requireNotNull(cloud.existing(owner))
        assertEquals(2,saved.getJSONObject("revision").getInt("integerValue"))
        val second = DemoStore(app,null)
        val other = isolated()
        val reader = CloudFamily(other,second)
        try {
            reader.create(owner,settings,DeviceSession(other))
            fail("Second creation")
        } catch (_: DifferentFamily) { assertNull(second.family()) }
        val recovered = DeviceSession(other)
        reader.restore(owner,saved,recovered)
        assertEquals(links,recovered.links)
        assertEquals(5L,second.read(1).points)
        assertArrayEquals(original.archiveData(parent),second.archiveData(parent))
        original.createGoal(parent,original.read(1),"B",100,false)
        cloud.publish(owner,links)
        reader.publish(owner,recovered.links,device = recovered)
        assertEquals("B",second.read(1).goals.single().name)
        val newRun = original.act(actor,DemoTask.TABLE,original.read(1))
        assertEquals(TaskState.ACTIVE,newRun.family.state(DemoTask.TABLE))
        cloud.publish(owner,links)
        reader.publish(owner,recovered.links,device = recovered)
        assertArrayEquals(original.archiveData(parent),second.archiveData(parent))
        original.createGoal(parent,original.read(1),"D",300,false)
        cloud.publish(owner,links)
        second.createGoal(parent,second.read(1),"C",300,false)
        try {
            reader.publish(owner,links,device = recovered)
            fail("Stale owner write")
        } catch (_: FamilyConflict) { }
        val last = requireNotNull(reader.existing(owner))
        assertEquals(5,last.getJSONObject("revision").getInt("integerValue"))
        val child = PairingLab.anonymous()
        try {
            reader.existing(child)
            fail("Child read")
        } catch (e: PairingLab.Denied) { assertEquals(403,e.status) }
        original.close()
        second.close()
    }
}
