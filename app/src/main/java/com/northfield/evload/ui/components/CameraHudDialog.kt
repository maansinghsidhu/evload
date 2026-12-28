package com.northfield.evload.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.evload.R
import com.northfield.evload.ui.theme.BrandGaugeDarkBg
import com.northfield.evload.ui.theme.BrandVoltGreen
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun CameraHudModalSheet(
    isAnalyzing: Boolean,
    onDismiss: () -> Unit,
    onAnalyzeBitmap: (Bitmap?) -> Unit,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var cameraError by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    val captureExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { captureExecutor.shutdown() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            val decoded = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            }.getOrNull()
            onAnalyzeBitmap(decoded)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_camera_hud"),
        ) {
            CameraHudHeader(onDismiss = onDismiss)
            Text(
                text = stringResource(R.string.camera_hud_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            CameraPreviewViewport(
                hasCameraPermission = hasCameraPermission,
                cameraError = cameraError,
                onCameraError = { cameraError = true },
                onImageCaptureReady = { imageCapture = it },
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            )
            Spacer(modifier = Modifier.height(14.dp))
            CameraHudActions(
                isAnalyzing = isAnalyzing,
                canCapture = hasCameraPermission && !cameraError && imageCapture != null,
                onCapture = {
                    capturePhotoBitmap(imageCapture, captureExecutor, onAnalyzeBitmap)
                },
                onImportPhoto = { galleryLauncher.launch("image/*") },
                onSampleScan = { onAnalyzeBitmap(null) },
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CameraHudHeader(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.camera_hud_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("btn_close_camera_hud"),
        ) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
        }
    }
}

@Composable
private fun CameraPreviewViewport(
    hasCameraPermission: Boolean,
    cameraError: Boolean,
    onCameraError: () -> Unit,
    onImageCaptureReady: (ImageCapture) -> Unit,
    onRequestPermission: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(BrandGaugeDarkBg),
        contentAlignment = Alignment.Center,
    ) {
        if (hasCameraPermission && !cameraError) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener(
                        {
                            runCatching {
                                val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val capture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()
                                onImageCaptureReady(capture)
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    capture,
                                )
                            }.onFailure { onCameraError() }
                        },
                        ContextCompat.getMainExecutor(ctx),
                    )
                    previewView
                },
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp),
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = BrandVoltGreen)
                Spacer(modifier = Modifier.height(8.dp))
                if (!hasCameraPermission) {
                    OutlinedButton(
                        onClick = onRequestPermission,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_grant_camera"),
                    ) {
                        Text(text = stringResource(R.string.action_grant_camera))
                    }
                }
            }
        }

        CameraReticleOverlay()

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.camera_reticle_label),
                style = MaterialTheme.typography.labelSmall,
                color = BrandVoltGreen,
            )
        }
    }
}

@Composable
private fun CameraReticleOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val padX = size.width * 0.14f
        val padY = size.height * 0.16f
        val corner = 24.dp.toPx()
        val strokeWidth = 2.5.dp.toPx()
        val left = padX
        val top = padY
        val right = size.width - padX
        val bottom = size.height - padY

        drawLine(BrandVoltGreen, Offset(left, top + corner), Offset(left, top), strokeWidth)
        drawLine(BrandVoltGreen, Offset(left, top), Offset(left + corner, top), strokeWidth)
        drawLine(BrandVoltGreen, Offset(right - corner, top), Offset(right, top), strokeWidth)
        drawLine(BrandVoltGreen, Offset(right, top), Offset(right, top + corner), strokeWidth)
        drawLine(BrandVoltGreen, Offset(left, bottom - corner), Offset(left, bottom), strokeWidth)
        drawLine(BrandVoltGreen, Offset(left, bottom), Offset(left + corner, bottom), strokeWidth)
        drawLine(BrandVoltGreen, Offset(right - corner, bottom), Offset(right, bottom), strokeWidth)
        drawLine(BrandVoltGreen, Offset(right, bottom), Offset(right, bottom - corner), strokeWidth)
    }
}

@Composable
private fun CameraHudActions(
    isAnalyzing: Boolean,
    canCapture: Boolean,
    onCapture: () -> Unit,
    onImportPhoto: () -> Unit,
    onSampleScan: () -> Unit,
) {
    if (isAnalyzing) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = stringResource(R.string.camera_analyzing), style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (canCapture) {
            Button(
                onClick = onCapture,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_capture_analyze"),
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.action_capture_analyze))
            }
        }
        OutlinedButton(
            onClick = onImportPhoto,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_import_bill_photo"),
        ) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.action_import_bill_photo))
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Button(
        onClick = onSampleScan,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("btn_sample_ai_scan"),
    ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.action_sample_ai_scan))
    }
}

private fun capturePhotoBitmap(
    capture: ImageCapture?,
    executor: ExecutorService,
    onResult: (Bitmap?) -> Unit,
) {
    val activeCapture = capture ?: return
    activeCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = runCatching { image.toBitmap() }.getOrNull()
                image.close()
                onResult(bitmap)
            }

            override fun onError(exception: ImageCaptureException) {
                onResult(null)
            }
        },
    )
}
