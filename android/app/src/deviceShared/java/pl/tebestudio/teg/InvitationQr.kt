package pl.tebestudio.teg

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.BitMatrix
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

internal object InvitationQr {
    fun encode(invitation: ChildInvitation): BitMatrix =
        QRCodeWriter().encode(invitation.payload(), BarcodeFormat.QR_CODE, 0, 0,
            mapOf(EncodeHintType.MARGIN to 4, EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M))

    // CameraX YUV_420_888 has one byte per luminance sample. Rows can have padding.
    // null means no readable symbol. Never interpret QR data as a URI or a server address.
    fun decode(y: ByteArray, stride: Int, width: Int, height: Int): String? {
        if (width <= 0 || height <= 0 || stride < width ||
            (height - 1L) * stride + width > y.size) return null
        val source = PlanarYUVLuminanceSource(y, stride, height, 0, 0, width, height, false)
        return try {
            QRCodeReader().decode(BinaryBitmap(HybridBinarizer(source))).text
        } catch (_: ReaderException) {
            null
        }
    }

    fun parse(text: String): ChildInvitation? =
        ChildInvitation.parse(text, PairingLab.PROJECT)?.takeIf { it.child == PairingLab.CHILD }
}
