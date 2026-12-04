package com.upper.trading.presentation.features.kyc.selfie.camera.components

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.upper.trading.domain.kyc.FaceLivenessEvaluator
import com.upper.trading.domain.model.FaceLivenessEvaluation
import com.upper.trading.domain.model.FaceMetrics
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Throttled CameraX ImageAnalysis.Analyzer backed by ML Kit Face Detection.
 * Normalizes face bounding box & Euler angles into [FaceMetrics] and delegates
 * 6-step liveness evaluation to [FaceLivenessEvaluator].
 */
class FaceDetectionAnalyzer(
    private val evaluator: FaceLivenessEvaluator = FaceLivenessEvaluator(),
    private val onEvaluated: (FaceLivenessEvaluation) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector: FaceDetector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(MIN_FACE_SIZE)
            .build()
    )

    private val isAnalyzing = AtomicBoolean(false)

    @Volatile
    private var lastAnalyzedElapsedMs: Long = 0L

    @Volatile
    var isFrontCamera: Boolean = true

    fun reset() {
        evaluator.reset()
    }

    fun resetHoldOnly() {
        evaluator.resetHoldOnly()
    }

    fun close() {
        detector.close()
    }

    /**
     * Verifies a captured portrait bitmap directly with ML Kit so empty/dodged shutter frames
     * are rejected before entering the preview confirmation screen.
     */
    fun verifyCapturedBitmap(
        bitmap: android.graphics.Bitmap,
        onResult: (isValid: Boolean) -> Unit
    ) {
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        val width = bitmap.width.coerceAtLeast(1).toFloat()
        val height = bitmap.height.coerceAtLeast(1).toFloat()

        detector.process(inputImage)
            .addOnSuccessListener { faces ->
                if (faces.size != 1) {
                    onResult(false)
                    return@addOnSuccessListener
                }
                val face = faces[0]
                val box = face.boundingBox
                val metrics = FaceMetrics(
                    faceCount = 1,
                    centerXRatio = box.centerX() / width,
                    centerYRatio = box.centerY() / height,
                    widthRatio = box.width() / width,
                    yawDegrees = face.headEulerAngleY,
                    pitchDegrees = face.headEulerAngleX
                )
                onResult(FaceLivenessEvaluator.isValidCapturedFace(metrics))
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val nowMs = SystemClock.elapsedRealtime()
        if (nowMs - lastAnalyzedElapsedMs < ANALYSIS_INTERVAL_MS ||
            !isAnalyzing.compareAndSet(false, true)
        ) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            isAnalyzing.set(false)
            imageProxy.close()
            return
        }

        lastAnalyzedElapsedMs = nowMs
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val isSwapped = rotationDegrees == 90 || rotationDegrees == 270
        val uprightWidth = (if (isSwapped) imageProxy.height else imageProxy.width)
            .coerceAtLeast(1)
            .toFloat()
        val uprightHeight = (if (isSwapped) imageProxy.width else imageProxy.height)
            .coerceAtLeast(1)
            .toFloat()
        val frontCameraActive = isFrontCamera

        try {
            val inputImage = InputImage.fromMediaImage(mediaImage, rotationDegrees)
            detector.process(inputImage)
                .addOnSuccessListener { faces ->
                    val metrics = if (faces.size == 1) {
                        val face = faces[0]
                        val box = face.boundingBox
                        val rawCenterX = box.centerX() / uprightWidth
                        FaceMetrics(
                            faceCount = 1,
                            centerXRatio = if (frontCameraActive) 1f - rawCenterX else rawCenterX,
                            centerYRatio = box.centerY() / uprightHeight,
                            widthRatio = box.width() / uprightWidth,
                            // Turning to the user's own left yields positive Euler Y regardless of front/back lens.
                            yawDegrees = face.headEulerAngleY,
                            pitchDegrees = face.headEulerAngleX
                        )
                    } else {
                        FaceMetrics(faceCount = faces.size)
                    }
                    val evaluation = evaluator.evaluate(metrics, SystemClock.elapsedRealtime())
                    onEvaluated(evaluation)
                }
                .addOnCompleteListener {
                    isAnalyzing.set(false)
                    imageProxy.close()
                }
        } catch (_: Exception) {
            isAnalyzing.set(false)
            imageProxy.close()
        }
    }

    private companion object {
        const val ANALYSIS_INTERVAL_MS = 150L
        const val MIN_FACE_SIZE = 0.22f
    }
}
