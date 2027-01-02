package pl.tebestudio.teg

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

@Composable
internal fun InvitationImage(invitation: ChildInvitation) {
    val matrix = remember(invitation) { InvitationQr.encode(invitation) }
    val description = stringResource(R.string.qr_image)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.sizeIn(maxWidth = 292.dp).fillMaxWidth().aspectRatio(1f)
            .semantics { contentDescription = description }) {
            drawRect(Color.White)
            val unit = (size.minDimension / matrix.width).toInt().toFloat()
            val margin = ((size.minDimension - matrix.width * unit) / 2).toInt()
            for (y in 0 until matrix.height) for (x in 0 until matrix.width) {
                if (matrix[x, y]) drawRect(Color.Black,
                    Offset(margin + x * unit, margin + y * unit), Size(unit, unit))
            }
        }
    }
}

@Composable
internal fun ScanInvitation(enabled: Boolean, accepts: (String) -> Boolean = { InvitationQr.parse(it) != null }, onRead: (String) -> Unit) {
    val context = LocalContext.current
    var scanning by remember { mutableStateOf(false) }
    var error by remember { mutableIntStateOf(0) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) scanning = true else error = R.string.qr_permission
    }
    OutlinedButton(enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), onClick = {
        error = 0
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
            scanning = true
        else permission.launch(Manifest.permission.CAMERA)
    }) { Text(stringResource(R.string.qr_scan)) }
    if (error != 0) Text(stringResource(error), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.error)

    if (scanning && enabled) Dialog(onDismissRequest = { scanning = false }) {
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.qr_aim), style = MaterialTheme.typography.titleMedium)
                CameraPreview { result ->
                    scanning = false
                    when {
                        result == null -> error = R.string.qr_unavailable
                        !accepts(result) -> error = R.string.qr_invalid
                        else -> onRead(result)
                    }
                }
                TextButton(onClick = { scanning = false }) { Text(stringResource(R.string.lab_back)) }
            }
        }
    }
}

@Composable
private fun ColumnScope.CameraPreview(onResult: (String?) -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val view = remember(context) {
        PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE }
    }
    AndroidView(factory = { view }, modifier = Modifier.fillMaxWidth().weight(1f, fill = false).aspectRatio(1f))
    val callback by rememberUpdatedState(onResult)
    DisposableEffect(view, owner) {
        val main = ContextCompat.getMainExecutor(context)
        val worker = Executors.newSingleThreadExecutor()
        val preview = Preview.Builder().build().apply { setSurfaceProvider(view.surfaceProvider) }
        val analyzer = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
        var provider: ProcessCameraProvider? = null
        var active = true
        fun finish(result: String?) {
            if (active) {
                active = false
                callback(result)
            }
        }
        // Reuse a single luma buffer. No image is persisted or sent to the lab.
        var pixels = ByteArray(0)
        analyzer.setAnalyzer(worker) { frame ->
            try {
                val plane = frame.planes[0]
                val data = plane.buffer
                if (pixels.size != data.remaining()) pixels = ByteArray(data.remaining())
                data.get(pixels)
                val text = InvitationQr.decode(pixels, plane.rowStride, frame.width, frame.height)
                if (text != null) main.execute { finish(text) }
            } catch (_: RuntimeException) {
                main.execute { finish(null) }
            } finally { frame.close() }
        }
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            if (active) try {
                val cameras = future.get()
                provider = cameras
                val selector = if (cameras.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA))
                    CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                cameras.bindToLifecycle(owner, selector, preview, analyzer)
            } catch (_: Exception) {
                finish(null)
            }
        }, main)
        onDispose {
            active = false
            analyzer.clearAnalyzer()
            provider?.unbind(preview, analyzer)
            worker.shutdown()
        }
    }
}
