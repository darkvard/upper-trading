package com.upper.trading.presentation.features.kyc.selfie.camera.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.viewfinder.compose.MutableCoordinateTransformer
import androidx.camera.viewfinder.core.ImplementationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.FaceLivenessEvaluation
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.max

/**
 * Remembers and manages the Compose-native CameraX lifecycle ([CameraXViewfinder] +
 * [ImageAnalysis] + [ImageCapture]) paired with [FaceDetectionAnalyzer] for 6-step KYC liveness.
 * Automatically falls back to the back camera if the device/emulator lacks a front camera.
 */
@Composable
fun rememberSelfieCameraController(
    isCameraActive: Boolean,
    onFaceEvaluated: (FaceLivenessEvaluation) -> Unit,
    onPhotoCaptured: (ByteArray) -> Unit,
    onCaptureError: () -> Unit,
    onCaptureFaceInvalid: () -> Unit,
    onCameraUnavailable: () -> Unit,
    onCameraFallbackToBack: () -> Unit
): SelfieCameraController {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val latestOnEvaluated by rememberUpdatedState(onFaceEvaluated)
    val latestOnCaptured by rememberUpdatedState(onPhotoCaptured)
    val latestOnCaptureError by rememberUpdatedState(onCaptureError)
    val latestOnFaceInvalid by rememberUpdatedState(onCaptureFaceInvalid)
    val latestOnUnavailable by rememberUpdatedState(onCameraUnavailable)
    val latestOnFallbackToBack by rememberUpdatedState(onCameraFallbackToBack)

    val controller = remember(context, isInspection) {
        SelfieCameraController(
            context = context,
            isInspectionMode = isInspection,
            onFaceEvaluated = { latestOnEvaluated(it) },
            onPhotoCaptured = { latestOnCaptured(it) },
            onCaptureError = { latestOnCaptureError() },
            onCaptureFaceInvalid = { latestOnFaceInvalid() },
            onCameraUnavailable = { latestOnUnavailable() },
            onCameraFallbackToBack = { latestOnFallbackToBack() }
        )
    }

    if (!isInspection) {
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(controller, lifecycleOwner, isCameraActive) {
            if (isCameraActive) {
                controller.bind(lifecycleOwner)
            } else {
                controller.unbind()
            }
            onDispose {
                controller.unbind()
            }
        }

        DisposableEffect(controller) {
            onDispose {
                controller.release()
            }
        }
    }

    return controller
}

@Stable
class SelfieCameraController(
    private val context: Context,
    private val isInspectionMode: Boolean,
    onFaceEvaluated: (FaceLivenessEvaluation) -> Unit,
    private val onPhotoCaptured: (ByteArray) -> Unit,
    private val onCaptureError: () -> Unit,
    private val onCaptureFaceInvalid: () -> Unit,
    private val onCameraUnavailable: () -> Unit,
    private val onCameraFallbackToBack: () -> Unit
) {
    private val mainExecutor: Executor = ContextCompat.getMainExecutor(context)
    private val workerExecutor = Executors.newSingleThreadExecutor()
    private val coordinateTransformer = MutableCoordinateTransformer()

    private var surfaceRequest by mutableStateOf<SurfaceRequest?>(null)
    private var isHardwareCameraOpen by mutableStateOf(false)
    private var cameraControl: CameraControl? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private var observedCameraInfo: CameraInfo? = null
    private val cameraStateObserver = Observer<CameraState> { cameraState ->
        isHardwareCameraOpen = cameraState.type == CameraState.Type.OPEN
    }

    val isCameraReady: Boolean
        get() = isInspectionMode || (surfaceRequest != null && isHardwareCameraOpen)

    @Volatile
    private var isUsingFrontCamera: Boolean = true

    private val imageCapture: ImageCapture? = if (isInspectionMode) {
        null
    } else {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    private val analyzer: FaceDetectionAnalyzer? = if (isInspectionMode) {
        null
    } else {
        FaceDetectionAnalyzer { evaluation ->
            mainExecutor.execute { onFaceEvaluated(evaluation) }
        }
    }

    @Composable
    fun CameraPreview(modifier: Modifier = Modifier) {
        val activeRequest = surfaceRequest
        if (isInspectionMode || activeRequest == null) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF2D3342), Color(0xFF1A1E28))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isInspectionMode) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
            return
        }

        CameraXViewfinder(
            surfaceRequest = activeRequest,
            implementationMode = ImplementationMode.EMBEDDED,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            coordinateTransformer = coordinateTransformer,
            modifier = modifier.fillMaxSize()
        )
    }

    fun bind(lifecycleOwner: LifecycleOwner) {
        val currentCapture = imageCapture ?: return
        val currentAnalyzer = analyzer ?: return
        currentAnalyzer.reset()

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener(
            {
                val provider = runCatching { cameraProviderFuture.get() }
                    .onFailure { onCameraUnavailable() }
                    .getOrNull() ?: return@addListener
                cameraProvider = provider

                val frontBound = tryBindCamera(
                    provider = provider,
                    lifecycleOwner = lifecycleOwner,
                    selector = CameraSelector.DEFAULT_FRONT_CAMERA,
                    isFront = true,
                    imageCapture = currentCapture,
                    analyzer = currentAnalyzer
                )
                if (frontBound) return@addListener

                val backBound = tryBindCamera(
                    provider = provider,
                    lifecycleOwner = lifecycleOwner,
                    selector = CameraSelector.DEFAULT_BACK_CAMERA,
                    isFront = false,
                    imageCapture = currentCapture,
                    analyzer = currentAnalyzer
                )
                if (backBound) {
                    onCameraFallbackToBack()
                } else {
                    onCameraUnavailable()
                }
            },
            mainExecutor
        )
    }

    private fun tryBindCamera(
        provider: ProcessCameraProvider,
        lifecycleOwner: LifecycleOwner,
        selector: CameraSelector,
        isFront: Boolean,
        imageCapture: ImageCapture,
        analyzer: FaceDetectionAnalyzer
    ): Boolean {
        val hasLens = runCatching { provider.hasCamera(selector) }.getOrDefault(false)
        if (!hasLens) return false

        isUsingFrontCamera = isFront
        analyzer.isFrontCamera = isFront

        val preview = Preview.Builder().build().apply {
            setSurfaceProvider { request ->
                surfaceRequest = request
            }
        }
        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(workerExecutor, analyzer)
            }

        return runCatching {
            clearCameraStateObserver()
            provider.unbindAll()
            val camera = provider.bindToLifecycle(
                lifecycleOwner,
                selector,
                preview,
                imageAnalysis,
                imageCapture
            )
            cameraControl = camera.cameraControl
            observedCameraInfo = camera.cameraInfo.also { info ->
                info.cameraState.observe(lifecycleOwner, cameraStateObserver)
            }
            true
        }.getOrElse {
            clearCameraStateObserver()
            surfaceRequest = null
            cameraControl = null
            false
        }
    }

    private fun clearCameraStateObserver() {
        observedCameraInfo?.cameraState?.removeObserver(cameraStateObserver)
        observedCameraInfo = null
        isHardwareCameraOpen = false
    }

    fun focusAt(tapOffset: Offset) {
        val request = surfaceRequest ?: return
        val control = cameraControl ?: return
        val surfaceCoords = with(coordinateTransformer) { tapOffset.transform() }
        val factory = SurfaceOrientedMeteringPointFactory(
            request.resolution.width.toFloat(),
            request.resolution.height.toFloat()
        )
        val point = factory.createPoint(surfaceCoords.x, surfaceCoords.y)
        val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
            .setAutoCancelDuration(FOCUS_AUTO_CANCEL_SECONDS, TimeUnit.SECONDS)
            .build()
        control.startFocusAndMetering(action)
    }

    fun unbind() {
        clearCameraStateObserver()
        cameraControl = null
        surfaceRequest = null
        cameraProvider?.unbindAll()
    }

    fun captureSelfie() {
        val currentCapture = imageCapture ?: run {
            onCaptureError()
            return
        }
        val currentAnalyzer = analyzer ?: run {
            onCaptureError()
            return
        }
        val mirrorCapture = isUsingFrontCamera

        currentCapture.takePicture(
            workerExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val portraitBitmap = runCatching {
                        image.toPortraitBitmap(mirrorHorizontally = mirrorCapture)
                    }.getOrNull()
                    image.close()

                    if (portraitBitmap == null) {
                        currentAnalyzer.resetHoldOnly()
                        mainExecutor.execute { onCaptureError() }
                        return
                    }

                    // Validate the actual captured frame so dodging right at shutter time never reaches preview.
                    currentAnalyzer.verifyCapturedBitmap(portraitBitmap) { isValidFace ->
                        if (!isValidFace) {
                            portraitBitmap.recycle()
                            currentAnalyzer.resetHoldOnly()
                            mainExecutor.execute { onCaptureFaceInvalid() }
                            return@verifyCapturedBitmap
                        }

                        workerExecutor.execute {
                            val jpegBytes = compressToJpeg(portraitBitmap)
                            portraitBitmap.recycle()
                            mainExecutor.execute {
                                if (jpegBytes.isNotEmpty()) {
                                    onPhotoCaptured(jpegBytes)
                                } else {
                                    currentAnalyzer.resetHoldOnly()
                                    onCaptureError()
                                }
                            }
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    mainExecutor.execute {
                        currentAnalyzer.resetHoldOnly()
                        onCaptureError()
                    }
                }
            }
        )
    }

    fun release() {
        unbind()
        analyzer?.close()
        workerExecutor.shutdown()
    }

    private fun ImageProxy.toPortraitBitmap(mirrorHorizontally: Boolean): Bitmap? {
        val buffer = planes.firstOrNull()?.buffer ?: return null
        val rawBytes = ByteArray(buffer.remaining())
        buffer.get(rawBytes)

        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return null
        val rotation = imageInfo.rotationDegrees.toFloat()

        val matrix = Matrix().apply {
            postRotate(rotation)
            if (mirrorHorizontally) {
                postScale(-1f, 1f)
            }
        }
        val transformed = Bitmap.createBitmap(
            decoded,
            0,
            0,
            decoded.width,
            decoded.height,
            matrix,
            true
        )
        if (transformed != decoded) decoded.recycle()

        val finalBitmap = scaleDownIfNeeded(transformed, MAX_SELFIE_DIMENSION_PX)
        if (finalBitmap != transformed) transformed.recycle()
        return finalBitmap
    }

    private fun compressToJpeg(bitmap: Bitmap): ByteArray {
        return ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
            stream.toByteArray()
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / largest
        val targetWidth = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val targetHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    private companion object {
        const val MAX_SELFIE_DIMENSION_PX = 1080
        const val JPEG_QUALITY = 88
        const val FOCUS_AUTO_CANCEL_SECONDS = 3L
    }
}

@ThemePreviews
@Composable
private fun PreviewSelfieCameraController() {
    TradingPreview {
        val controller = rememberSelfieCameraController(
            isCameraActive = false,
            onFaceEvaluated = {},
            onPhotoCaptured = {},
            onCaptureError = {},
            onCaptureFaceInvalid = {},
            onCameraUnavailable = {},
            onCameraFallbackToBack = {}
        )
        controller.CameraPreview(modifier = Modifier.fillMaxSize())
    }
}
