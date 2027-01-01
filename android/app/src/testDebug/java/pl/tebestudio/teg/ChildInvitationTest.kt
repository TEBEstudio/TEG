package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test

class ChildInvitationTest {
    private val project = "demo-teg-stage-c"
    private val example = "TEG1.$project.alfa.2.0123456789abcdef0123456789abcdef"

    @Test fun canonicalExample() {
        val invite = requireNotNull(ChildInvitation.parse(example,project))
        assertEquals("alfa",invite.child)
        assertEquals(2,invite.slot)
        assertEquals(example,invite.payload())
        assertFalse(invite.toString().contains(invite.code))
    }

    @Test fun roundTripAllSlotsAndLongestFields() {
        val p = "a".repeat(30)
        val child = "b".repeat(64)
        val used = mutableSetOf<String>()
        for (slot in 1..5) {
            val invite = ChildInvitation.issue(p, child, slot)
            assertTrue(used.add(invite.code))
            assertEquals(135,invite.payload().length)
            val decoded = requireNotNull(ChildInvitation.parse(invite.payload(),p))
            assertEquals(slot,decoded.slot)
            assertTrue(decoded.code == invite.code && decoded.child == child)
        }
    }

    @Test fun rejectOtherProjectAndUntrustedPaths() {
        assertNull(ChildInvitation.parse(example,"demo-teg-other"))
        for (bad in listOf("localhost:8080","https://example.invalid","..","demo-","demo_teg","demo/teg")) {
            assertNull(ChildInvitation.parse(example.replace(project,bad),bad))
        }
        for (invalid in listOf("", "a/b", "x%2Fy", "..", "a".repeat(65))) {
            assertNull(ChildInvitation.parse(example.replace("alfa",invalid),project))
            assertThrows(IllegalArgumentException::class.java) { ChildInvitation.issue(project,invalid,1) }
        }
    }

    @Test fun noPartialOrAmbiguousCode() {
        for (bad in listOf("", "TEG2", example.dropLast(1), example+"\n", example+".OWNER",
            example.replace("TEG1","TEG2"),example.replace("abc","ABC"),"x".repeat(10000))) {
            assertNull(ChildInvitation.parse(bad,project))
        }
        for (slot in listOf("0","6","02","+2","","２")) {
            assertNull(ChildInvitation.parse(example.replace(".2.",".$slot."),project))
        }
    }
}

// JVM-only bridge for the Auth/Firestore emulator suite. Anonymous credentials never enter this process.
internal object InvitationBridge {
    @JvmStatic fun main(args: Array<String>) {
        val project = "demo-teg-stage-c"
        val input = readln()
        if (input == "ISSUE") {
            print(ChildInvitation.issue(project,"bridge",1).payload())
        } else {
            val parsed = ChildInvitation.parse(input,project) ?: return
            print("${parsed.child}.${parsed.slot}.${parsed.code}")
        }
    }
}
