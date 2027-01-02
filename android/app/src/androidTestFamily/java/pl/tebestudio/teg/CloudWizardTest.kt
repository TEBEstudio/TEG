package pl.tebestudio.teg

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo as Node
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class CloudWizardTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app = runner.targetContext
    private fun Node.nodes(): List<Node> = buildList {
        add(this@nodes)
        for (i in 0 until childCount) getChild(i)?.let { addAll(it.nodes()) }
    }

    private fun until(action: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + 18000
        do {
            SystemClock.sleep(180)
            if (action()) return
        } while (SystemClock.elapsedRealtime() < deadline)
        error("UI or sync timeout")
    }

    private fun screen(): List<Node> {
        if (android.os.Build.VERSION.SDK_INT >= 34) runner.uiAutomation.clearCache()
        return runner.uiAutomation.rootInActiveWindow?.takeIf { it.packageName == app.packageName }?.nodes().orEmpty()
    }

    private fun tap(id: Int) = until {
        val nodes = screen()
        var node = nodes.firstOrNull { it.text?.toString() == app.getString(id) && it.isVisibleToUser }
        if (node == null) {
            nodes.firstOrNull { it.isScrollable }?.performAction(Node.ACTION_SCROLL_FORWARD)
            return@until false
        }
        while (node != null && !node.isClickable) node = node.parent
        node?.isEnabled == true && node.performAction(Node.ACTION_CLICK)
    }

    private fun fill(index: Int, text: String) = until {
        val field = screen().filter { it.isEditable }.getOrNull(index) ?: return@until false
        field.performAction(Node.ACTION_SET_TEXT,Bundle().apply {
            putCharSequence(Node.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text)
        })
    }

    @Test fun createFamilyAndSyncChild() {
        assumeTrue(PairingLab.PROJECT == "demo-teg-stage-c")
        val file = File(app.filesDir,"emulator-owner")
        val password = file.readText().trim()
        check(file.delete())
        check(DemoStore(app).use { it.family() == null })
        val activity = runner.startActivitySync(Intent(app,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        lateinit var model: DeviceModel
        runner.runOnMainSync { model = ViewModelProvider(activity)[DeviceModel::class.java] }
        try {
            tap(R.string.device_parent)
            fill(0,password)
            tap(R.string.cloud_check)
            until { model.authenticated && !model.busy }
            fill(0,"FamilyTest")
            fill(1,"Founder")
            tap(R.string.confirm_zone)
            until { model.ready && model.shared && !model.busy }
            assertEquals("FamilyTest",model.store.family()?.name)
            val owner = DeviceSession(app).active()
            val cloud = CloudFamily(app,model.store)
            assertNotNull(cloud.existing(owner))
            assertTrue(model.store.saveChild(DemoProfile.PARENT,emptyList(),Child(0,"A",null,null,true)))
            val child = model.store.children().single()
            runner.runOnMainSync { model.issue(child) }
            until { !model.busy }
            val invite = requireNotNull(model.invite)
            val client = PairingLab.anonymous()
            PairingLab.claim(client,invite,null)
            val view = childView(client,invite.child)
            assertEquals("A",view.body.getString("name"))
            sendCommand(client,invite.child,view.stamp,"TABLE","START","")
            runner.runOnMainSync { model.refresh() }
            until { !model.busy }
            assertEquals(0,model.error)
            assertEquals("APPLIED",childView(client,invite.child).status)
            val document = requireNotNull(cloud.existing(owner))
            val (bytes,links) = FamilyRows(model.store).decode(document)
            assertEquals(setOf(invite.child),links)
            assertArrayEquals(model.store.archiveData(DemoProfile.PARENT),bytes)
        } finally { runner.runOnMainSync { activity.finish() } }
    }
}
