package com.upper.trading.presentation.features.kyc.document.camera.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.FocusMeteringAction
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import com.upper.trading.presentation.theme.AppColor
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.core.graphics.scale

/**
 * Lightweight CameraX rear-camera controller ([CameraXViewfinder] + [Preview] + [ImageCapture])
 * without continuous live OCR [androidx.camera.core.ImageAnalysis], keeping preview smooth 60fps
 * and offloading all ML Kit processing to Stage 2.
 */
@Composable
fun rememberDocumentCameraController(
    isCameraActive: Boolean,
    frameAspectRatio: Float,
    isFlashOn: Boolean,
    onPhotoCaptured: (ByteArray) -> Unit,
    onCaptureError: () -> Unit,
    onGalleryLoadFailed: () -> Unit,
    onCameraUnavailable: () -> Unit,
    onCameraFallbackToFront: () -> Unit
): DocumentCameraController {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val latestAspectRatio by rememberUpdatedState(frameAspectRatio)
    val latestOnCaptured by rememberUpdatedState(onPhotoCaptured)
    val latestOnCaptureError by rememberUpdatedState(onCaptureError)
    val latestOnGalleryFailed by rememberUpdatedState(onGalleryLoadFailed)
    val latestOnUnavailable by rememberUpdatedState(onCameraUnavailable)
    val latestOnFallback by rememberUpdatedState(onCameraFallbackToFront)

    val controller = remember(context, isInspection) {
        DocumentCameraController(
            context = context,
            isInspectionMode = isInspection,
            frameAspectRatioProvider = { latestAspectRatio },
            onPhotoCaptured = { latestOnCaptured(it) },
            onCaptureError = { latestOnCaptureError() },
            onGalleryLoadFailed = { latestOnGalleryFailed() },
            onCameraUnavailable = { latestOnUnavailable() },
            onCameraFallbackToFront = { latestOnFallback() }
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

        LaunchedEffect(controller, isFlashOn, controller.isCameraReady) {
            controller.setTorchEnabled(isFlashOn)
        }

        DisposableEffect(controller) {
            onDispose { controller.release() }
        }
    }

    return controller
}

@Stable
class DocumentCameraController(
    private val context: Context,
    private val isInspectionMode: Boolean,
    private val frameAspectRatioProvider: () -> Float,
    private val onPhotoCaptured: (ByteArray) -> Unit,
    private val onCaptureError: () -> Unit,
    private val onGalleryLoadFailed: () -> Unit,
    private val onCameraUnavailable: () -> Unit,
    private val onCameraFallbackToFront: () -> Unit
) {
    private val mainExecutor: Executor = ContextCompat.getMainExecutor(context)
    private val workerExecutor = Executors.newSingleThreadExecutor()

    private var cameraProvider: ProcessCameraProvider? = null
    private var imageCapture: ImageCapture? = null
    private var cameraControl: CameraControl? = null
    private var observedCameraInfo: CameraInfo? = null
    private var surfaceRequest by mutableStateOf<SurfaceRequest?>(null)
    private var isHardwareCameraOpen by mutableStateOf(false)
    private val coordinateTransformer = MutableCoordinateTransformer()

    val isCameraReady: Boolean
        get() = isInspectionMode || (surfaceRequest != null && isHardwareCameraOpen)

    private val cameraStateObserver = Observer<CameraState> { cameraState ->
        isHardwareCameraOpen = cameraState.type == CameraState.Type.OPEN
    }

    @Composable
    fun CameraPreview(modifier: Modifier = Modifier) {
        if (isInspectionMode) {
            Box(
                modifier = modifier.background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AppColor.cameraPreviewFallbackTop,
                            AppColor.cameraPreviewFallbackBottom
                        )
                    )
                )
            )
            return
        }

        val currentRequest = surfaceRequest
        if (currentRequest != null) {
            CameraXViewfinder(
                surfaceRequest = currentRequest,
                implementationMode = ImplementationMode.EMBEDDED,
                contentScale = ContentScale.Crop,
                coordinateTransformer = coordinateTransformer,
                modifier = modifier
            )
        } else {
            Box(
                modifier = modifier.background(AppColor.cameraPreviewBackground)
            )
        }
    }

    fun bind(lifecycleOwner: LifecycleOwner) {
        if (isInspectionMode) return

        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener(
            {
                val provider = runCatching { providerFuture.get() }.getOrNull()
                if (provider == null) {
                    onCameraUnavailable()
                    return@addListener
                }
                cameraProvider = provider

                val boundBack = tryBindSelector(
                    provider = provider,
                    lifecycleOwner = lifecycleOwner,
                    selector = CameraSelector.DEFAULT_BACK_CAMERA
                )
                if (boundBack) return@addListener

                val boundFront = tryBindSelector(
                    provider = provider,
                    lifecycleOwner = lifecycleOwner,
                    selector = CameraSelector.DEFAULT_FRONT_CAMERA
                )
                if (boundFront) {
                    onCameraFallbackToFront()
                } else {
                    onCameraUnavailable()
                }
            },
            mainExecutor
        )
    }

    private fun tryBindSelector(
        provider: ProcessCameraProvider,
        lifecycleOwner: LifecycleOwner,
        selector: CameraSelector
    ): Boolean {
        val hasCamera = runCatching { provider.hasCamera(selector) }.getOrDefault(false)
        if (!hasCamera) return false

        val capture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
        imageCapture = capture

        val preview = Preview.Builder().build().apply {
            setSurfaceProvider { request ->
                surfaceRequest = request
            }
        }

        return runCatching {
            clearCameraStateObserver()
            provider.unbindAll()
            val camera = provider.bindToLifecycle(
                lifecycleOwner,
                selector,
                preview,
                capture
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

    fun setTorchEnabled(enabled: Boolean) {
        if (isInspectionMode) return
        val hasFlash = observedCameraInfo?.hasFlashUnit() == true
        if (hasFlash) {
            cameraControl?.enableTorch(enabled)
        }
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

    fun captureDocument() {
        val currentCapture = imageCapture ?: run {
            onCaptureError()
            return
        }
        val aspectRatio = frameAspectRatioProvider()

        currentCapture.takePicture(
            workerExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val processedBitmap = runCatching {
                        image.toCroppedDocumentBitmap(targetAspectRatio = aspectRatio)
                    }.getOrNull()
                    image.close()

                    if (processedBitmap == null) {
                        mainExecutor.execute { onCaptureError() }
                        return
                    }

                    encodeAndEmitBitmap(
                        bitmap = processedBitmap,
                        onFailure = onCaptureError
                    )
                }

                override fun onError(exception: ImageCaptureException) {
                    mainExecutor.execute { onCaptureError() }
                }
            }
        )
    }

    /**
     * Decodes a gallery-picked [Uri] on the worker thread, crops it to the active ID card aspect
     * ratio, and scales to <= 1440px before returning JPEG bytes for Stage 2 Processing.
     */
    fun processGalleryImage(uri: Uri) {
        val aspectRatio = frameAspectRatioProvider()

        workerExecutor.execute {
            val decoded = runCatching {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.isMutableRequired = false
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            }.getOrNull()

            if (decoded == null) {
                mainExecutor.execute { onGalleryLoadFailed() }
                return@execute
            }

            val cropped = centerCropAndScale(decoded, aspectRatio)
            if (cropped != decoded) decoded.recycle()

            encodeAndEmitBitmap(
                bitmap = cropped,
                onFailure = onGalleryLoadFailed
            )
        }
    }

    private fun encodeAndEmitBitmap(
        bitmap: Bitmap,
        onFailure: () -> Unit
    ) {
        if (bitmap.width < MIN_DOCUMENT_FRAME_WIDTH || bitmap.height < MIN_DOCUMENT_FRAME_HEIGHT) {
            bitmap.recycle()
            mainExecutor.execute { onFailure() }
            return
        }

        val jpegBytes = compressToJpeg(bitmap)
        bitmap.recycle()
        mainExecutor.execute {
            if (jpegBytes.isNotEmpty()) {
                onPhotoCaptured(jpegBytes)
            } else {
                onFailure()
            }
        }
    }

    private fun clearCameraStateObserver() {
        observedCameraInfo?.cameraState?.removeObserver(cameraStateObserver)
        observedCameraInfo = null
        isHardwareCameraOpen = false
    }

    fun unbind() {
        clearCameraStateObserver()
        cameraControl = null
        surfaceRequest = null
        cameraProvider?.unbindAll()
    }

    fun release() {
        unbind()
        workerExecutor.shutdown()
    }

    private fun ImageProxy.toCroppedDocumentBitmap(targetAspectRatio: Float): Bitmap? {
        val buffer = planes.firstOrNull()?.buffer ?: return null
        val rawBytes = ByteArray(buffer.remaining())
        buffer.get(rawBytes)

        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return null
        val rotation = imageInfo.rotationDegrees.toFloat()
        val upright = if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val cropped = centerCropAndScale(upright, targetAspectRatio)
        if (cropped != upright) upright.recycle()
        return cropped
    }

    private fun centerCropAndScale(source: Bitmap, targetAspectRatio: Float): Bitmap {
        val srcWidth = source.width
        val srcHeight = source.height
        if (srcWidth <= 0 || srcHeight <= 0) return source

        val srcAspect = srcWidth.toFloat() / srcHeight.toFloat()
        val cropWidth: Int
        val cropHeight: Int
        if (srcAspect > targetAspectRatio) {
            cropHeight = min(srcHeight, (srcHeight * CROP_PADDING_FACTOR).roundToInt().coerceAtLeast(1))
            cropWidth = min(srcWidth, (cropHeight * targetAspectRatio).roundToInt().coerceAtLeast(1))
        } else {
            cropWidth = min(srcWidth, (srcWidth * CROP_PADDING_FACTOR).roundToInt().coerceAtLeast(1))
            cropHeight = min(srcHeight, (cropWidth / targetAspectRatio).roundToInt().coerceAtLeast(1))
        }

        val left = ((srcWidth - cropWidth) / 2).coerceAtLeast(0)
        val top = ((srcHeight - cropHeight) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(source, left, top, cropWidth, cropHeight)
        val scaled = scaleDownIfNeeded(cropped, MAX_DOCUMENT_DIMENSION_PX)
        if (scaled != cropped) cropped.recycle()
        return scaled
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / largest
        val targetWidth = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val targetHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return bitmap.scale(targetWidth, targetHeight)
    }

    private fun compressToJpeg(bitmap: Bitmap): ByteArray {
        return ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
            stream.toByteArray()
        }
    }

    private companion object {
        const val MIN_DOCUMENT_FRAME_WIDTH = 200
        const val MIN_DOCUMENT_FRAME_HEIGHT = 120
        const val CROP_PADDING_FACTOR = 0.92f
        const val MAX_DOCUMENT_DIMENSION_PX = 1440
        const val JPEG_QUALITY = 88
        const val FOCUS_AUTO_CANCEL_SECONDS = 3L
    }
}
