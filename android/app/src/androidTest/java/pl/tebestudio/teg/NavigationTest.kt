package pl.tebestudio.teg

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun AccessibilityNodeInfo.match(label: String): AccessibilityNodeInfo? {
        if (viewIdResourceName == label || text?.toString()?.trim() == label || hintText?.toString() == label) return this
        for (index in 0 until childCount) {
            getChild(index)?.match(label)?.let { return it }
        }
        return null
    }

    private fun AccessibilityNodeInfo.scroll(action: Int): Boolean {
        if (isScrollable && performAction(action)) return true
        for (index in 0 until childCount) if (getChild(index)?.scroll(action) == true) return true
        return false
    }

    private fun find(label: String, scroll: Int? = null): AccessibilityNodeInfo {
        val deadline = SystemClock.elapsedRealtime() + 10000
        do {
            val root = instrumentation.uiAutomation.rootInActiveWindow
            if (root?.packageName == context.packageName) {
                val match = root.match(label)
                if (match != null) return match
                if (scroll != null && root.scroll(scroll)) instrumentation.uiAutomation.waitForIdle(150, 3000)
            }
            SystemClock.sleep(100)
        } while (SystemClock.elapsedRealtime() < deadline)
        error("Missing control: $label")
    }

    private fun click(label: String, scroll: Int? = null) {
        var node = find(label, scroll)
        while (!node.isClickable) node = requireNotNull(node.parent)
        assertTrue(node.performAction(AccessibilityNodeInfo.ACTION_CLICK))
    }

    @Test fun childCanReachGoalAndBankForms() {
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(intent)
        try {
            click(context.getString(R.string.open_demo))
            find(context.getString(R.string.demo_family))
            click(context.getString(R.string.confirm_zone))
            val child = context.getString(R.string.child_name, "", context.getString(R.string.child), 1L).trim()
            click(child)
            click(context.getString(R.string.goals))
            click(context.getString(R.string.add_goal))
            find(context.getString(R.string.set_aside))
            click(context.getString(R.string.finance))
            click(context.getString(R.string.interest_details))
            find(context.getString(R.string.rate_history))
            val root = instrumentation.uiAutomation.rootInActiveWindow
            assertTrue(root.match("savings_rate") == null)
            click(context.getString(R.string.close))
            find(context.getString(R.string.deposit))
            click(context.getString(R.string.withdrawal))
            find(context.getString(R.string.request_withdrawal), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            click(context.getString(R.string.switch_profile), AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
            click(context.getString(R.string.parent))
            find(context.getString(R.string.manage_children))
            click(child)
            click(context.getString(R.string.finance))
            click(context.getString(R.string.interest_details))
            find(context.getString(R.string.family_help))
            val field = find("savings_rate", AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            val edit = if (field.isEditable) field else requireNotNull(field.parent)
            assertTrue(edit.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "5,25")
            }))
            val tomorrow = DemoStore(context).use { it.read().savings!!.today.plusDays(1) }
            click(context.getString(R.string.save_from, tomorrow.displayDate()), AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            instrumentation.waitForIdleSync()
            DemoStore(context).use { assertTrue(it.read().savings!!.rate(tomorrow, false) == 525) }
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }
}
