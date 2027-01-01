package pl.tebestudio.teg

import com.google.zxing.common.BitMatrix
import org.junit.Assert.*
import org.junit.Test

class InvitationQrTest {
    private fun camera(matrix: BitMatrix, padding: Int, scale: Int = 6): String? {
        val width = matrix.width * scale
        val stride = width + padding
        val frame = ByteArray(stride * width - padding) { -1 }
        for (row in 0 until width) for (col in 0 until width) {
            if (matrix[col / scale, row / scale]) frame[row * stride + col] = 0
        }
        return InvitationQr.decode(frame, stride, width, width)
    }

    @Test fun allSlotsRoundTripAcrossRotationsWithPaddedRows() {
        for (slot in 1..5) {
            val invite = ChildInvitation.issue(PairingLab.PROJECT, PairingLab.CHILD, slot)
            val matrix = InvitationQr.encode(invite)
            repeat(4) {
                val text = requireNotNull(camera(matrix, it * 8))
                assertTrue(InvitationQr.parse(text)?.payload() == invite.payload())
                matrix.rotate90()
            }
        }
    }

    @Test fun unrelatedQrCodesNeverBecomeInvites() {
        for (foreign in listOf(
            ChildInvitation.issue("other-project", PairingLab.CHILD, 1),
            ChildInvitation.issue(PairingLab.PROJECT, "another-child", 1)
        )) {
            val text = requireNotNull(camera(InvitationQr.encode(foreign), 0))
            assertNull(InvitationQr.parse(text))
        }
        assertNull(InvitationQr.parse("https://example.invalid"))
        assertNull(InvitationQr.parse("TEG1."))
    }

    @Test fun noResultForEmptyOrTruncatedFrames() {
        assertNull(InvitationQr.decode(ByteArray(320 * 240), 320, 320, 240))
        assertNull(InvitationQr.decode(ByteArray(15), 320, 320, 240))
        assertNull(InvitationQr.decode(ByteArray(400), 19, 20, 20))
    }
}
