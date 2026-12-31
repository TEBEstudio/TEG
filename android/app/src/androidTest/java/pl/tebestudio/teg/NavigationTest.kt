package pl.tebestudio.teg

import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun AccessibilityNodeInfo.match(label: String): AccessibilityNodeInfo? {
        if (text?.contains(label) == true) return this
        for (index in 0 until childCount) {
            getChild(index)?.match(label)?.let { return it }
        }
        return null
    }

    private fun find(label: String): AccessibilityNodeInfo {
        val deadline = SystemClock.elapsedRealtime() + 10000
        do {
            val root = instrumentation.uiAutomation.rootInActiveWindow
            if (root?.packageName == context.packageName) {
                val match = root.match(label)
                if (match != null) return match
            }
            SystemClock.sleep(100)
        } while (SystemClock.elapsedRealtime() < deadline)
        error("Missing control: $label")
    }

    private fun click(label: String) {
        var node = find(label)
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
            click(context.getString(R.string.child))
            click(context.getString(R.string.goals))
            click(context.getString(R.string.add_goal))
            find(context.getString(R.string.set_aside))
            click(context.getString(R.string.finance))
            find(context.getString(R.string.deposit))
            click(context.getString(R.string.withdrawal))
            find(context.getString(R.string.request_withdrawal))
        } finally { instrumentation.runOnMainSync { activity.finish() } }
    }
}
