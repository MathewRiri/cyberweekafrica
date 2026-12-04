package com.cyberweekcompanion.app.feature.networking

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cyberweekcompanion.app.data.model.NetworkingQrPayload
import com.cyberweekcompanion.app.data.model.SharedNetworkingProfile
import com.cyberweekcompanion.app.ui.components.PrimaryButton
import com.cyberweekcompanion.app.ui.components.SecondaryButton
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun ScanQrScreen(onBack: () -> Unit, onDecoded: (SharedNetworkingProfile) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var permissionGranted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var scanning by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }
    var manual by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val completed = remember { AtomicBoolean(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        scanning = granted
        permissionDenied = !granted
    }
    Column(modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack) { Text("←  Networking") }
        Text("Scan to connect", style = MaterialTheme.typography.headlineMedium)
        Text("Point your camera at a CyberWeek networking QR. The attendee’s details are reviewed before they’re saved.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (scanning && permissionGranted) {
            CameraQrPreview(lifecycleOwner, onFailure = { error = "Camera is unavailable. Paste a networking QR payload below instead."; scanning = false }, onText = { scanned ->
                if (completed.compareAndSet(false, true)) {
                    runCatching { NetworkingQrPayload.decode(scanned) }
                        .onSuccess { result -> ContextCompat.getMainExecutor(context).execute { onDecoded(result) } }
                        .onFailure { failure -> ContextCompat.getMainExecutor(context).execute { error = failure.message ?: "This QR code could not be read."; completed.set(false) } }
                }
            })
        } else {
            if (permissionDenied) {
                Text("Camera access was declined. Allow access in app settings, or paste a networking QR payload below.", color = MaterialTheme.colorScheme.error)
                SecondaryButton("Open app settings", { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }, modifier = Modifier.fillMaxWidth())
            }
            if (!permissionDenied) PrimaryButton("Start camera", {
                if (permissionGranted) scanning = true else permissionLauncher.launch(Manifest.permission.CAMERA)
            }, modifier = Modifier.fillMaxWidth())
        }
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider()
        Text("Manual fallback", style = MaterialTheme.typography.titleMedium)
        Text("Paste the text from a networking QR code. Links are not opened.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(manual, { manual = it }, label = { Text("Networking QR payload") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        SecondaryButton("Review profile", {
            runCatching { NetworkingQrPayload.decode(manual.trim()) }.onSuccess(onDecoded).onFailure { error = it.message ?: "Invalid QR payload." }
        }, modifier = Modifier.fillMaxWidth(), enabled = manual.isNotBlank())
        Text("Only versioned CyberWeek networking profiles are accepted.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CameraQrPreview(lifecycleOwner: androidx.lifecycle.LifecycleOwner, onFailure: () -> Unit, onText: (String) -> Unit) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val callback by rememberUpdatedState(onText)
    val failCallback by rememberUpdatedState(onFailure)
    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            runCatching {
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis.setAnalyzer(executor) { frame -> decodeFrame(frame, callback) }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            }.onFailure { failCallback() }
        }
        providerFuture.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose { runCatching { providerFuture.get().unbindAll() }; executor.shutdown() }
    }
    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxWidth().heightIn(min = 280.dp, max = 420.dp))
}

private fun decodeFrame(frame: ImageProxy, onText: (String) -> Unit) {
    try {
        val plane = frame.planes.firstOrNull() ?: return
        val buffer = plane.buffer
        val bytes = ByteArray(buffer.remaining()).also(buffer::get)
        val width = frame.width
        val height = frame.height
        val luminance = ByteArray(width * height)
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride
        val reader = MultiFormatReader()
        for (y in 0 until height) for (x in 0 until width) luminance[y * width + x] = bytes[y * rowStride + x * pixelStride]
        for (rotation in 0..3) {
            val rotated = when (rotation) {
                0 -> Triple(luminance, width, height)
                1 -> rotate(luminance, width, height, 1)
                2 -> rotate(luminance, width, height, 2)
                else -> rotate(luminance, width, height, 3)
            }
            val source = PlanarYUVLuminanceSource(rotated.first, rotated.second, rotated.third, 0, 0, rotated.second, rotated.third, false)
            try {
                val result = reader.decode(BinaryBitmap(HybridBinarizer(source)))
                onText(result.text)
                return
            } catch (_: NotFoundException) {
                // Try the next orientation.
            } finally { reader.reset() }
        }
    } catch (_: Exception) {
        // A transient frame or malformed code is ignored; the next frame is analyzed.
    } finally { frame.close() }
}

private fun rotate(source: ByteArray, width: Int, height: Int, turns: Int): Triple<ByteArray, Int, Int> {
    val outWidth = if (turns % 2 == 0) width else height
    val outHeight = if (turns % 2 == 0) height else width
    val output = ByteArray(source.size)
    for (y in 0 until height) for (x in 0 until width) {
        val (nx, ny) = when (turns) {
            1 -> height - 1 - y to x
            2 -> width - 1 - x to height - 1 - y
            else -> y to width - 1 - x
        }
        output[ny * outWidth + nx] = source[y * width + x]
    }
    return Triple(output, outWidth, outHeight)
}
