package pl.tebestudio.teg

import java.security.SecureRandom

/**
 * Proposed wire format for manual entry and QR. This parses a request, never a session.
 * The trusted project must be obtained independently, never from the invitation itself.
 */
internal class ChildInvitation private constructor(
    private val project: String,
    val child: String,
    val slot: Int,
    val code: String
) {
    fun payload(): String = "TEG1.$project.$child.$slot.$code"

    override fun toString(): String = "ChildInvitation([redacted])"

    companion object {
        private val projectId = Regex("[a-z][a-z0-9-]{4,28}[a-z0-9]")
        private val childId = Regex("[a-zA-Z0-9_-]{1,64}")
        private val token = Regex("[a-f0-9]{32}")
        private const val HEX = "0123456789abcdef"
        private val random by lazy { SecureRandom() }

        fun issue(project: String, child: String, slot: Int): ChildInvitation {
            require(projectId.matches(project) && childId.matches(child) && slot in 1..5)
            val bytes = ByteArray(16).also { random.nextBytes(it) }
            val code = buildString(32) {
                for (b in bytes) {
                    append(HEX[(b.toInt() and 255) ushr 4])
                    append(HEX[b.toInt() and 15])
                }
            }
            return ChildInvitation(project, child, slot, code)
        }

        fun parse(input: String, expectedProject: String): ChildInvitation? {
            // 4 version characters, 4 separators, project (30), child (64), slot (1), code (32).
            if (input.length > 135 || !projectId.matches(expectedProject)) return null
            val parts = input.split('.', limit = 6)
            if (parts.size != 5 || parts[0] != "TEG1" || parts[1] != expectedProject) return null
            if (!childId.matches(parts[2]) || parts[3].length != 1 || parts[3][0] !in '1'..'5') return null
            if (!token.matches(parts[4])) return null
            return ChildInvitation(expectedProject, parts[2], parts[3].toInt(), parts[4])
        }
    }
}
