package com.upper.trading.data.kyc

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.upper.trading.di.qualifier.IoDispatcher
import com.upper.trading.domain.kyc.DocumentOcrExtractor
import com.upper.trading.domain.kyc.DocumentOcrSnapshot
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * ML Kit implementation of [DocumentOcrExtractor] running both Latin Text Recognition and
 * Face Detection in parallel to confirm whether a document side contains a portrait photo.
 */
@Singleton
class MlKitDocumentOcrExtractor @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : DocumentOcrExtractor {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val faceDetector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(MIN_PORTRAIT_FACE_RATIO)
            .build()
    )

    override suspend fun extractText(jpegBytes: ByteArray): Result<DocumentOcrSnapshot> =
        withContext(ioDispatcher) {
            if (jpegBytes.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Document image bytes are empty"))
            }

            val bitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
                ?: return@withContext Result.failure(IllegalStateException("Unable to decode JPEG bytes"))

            try {
                coroutineScope {
                    val inputImage = InputImage.fromBitmap(bitmap, 0)
                    val ocrDeferred = async { recognizeText(inputImage) }
                    val faceDeferred = async { detectPortraitFace(inputImage, bitmap) }

                    val ocrResult = ocrDeferred.await()
                    val hasPortraitFace = faceDeferred.await()

                    ocrResult.map { rawText ->
                        val snapshot = DocumentOcrSnapshot(
                            rawText = rawText,
                            hasPortraitFace = hasPortraitFace
                        )
                        Log.d(
                            TAG,
                            """
                            |===== Processing OCR & Portrait Extraction =====
                            |image: ${bitmap.width}x${bitmap.height}, hasPortraitFace: $hasPortraitFace, chars: ${snapshot.nonWhitespaceChars}, lines: ${snapshot.lines.size}
                            |extractedText:
                            |${rawText.ifBlank { "<EMPTY>" }}
                            |================================================
                            """.trimMargin()
                        )
                        snapshot
                    }
                }
            } finally {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
        }

    private suspend fun recognizeText(inputImage: InputImage): Result<String> =
        suspendCancellableCoroutine { continuation ->
            recognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    if (continuation.isActive) {
                        continuation.resume(Result.success(visionText.text.trim()))
                    }
                }
                .addOnFailureListener { error ->
                    Log.e(TAG, "Processing OCR extraction failed", error)
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(error))
                    }
                }
        }

    private suspend fun detectPortraitFace(
        inputImage: InputImage,
        bitmap: Bitmap
    ): Boolean = suspendCancellableCoroutine { continuation ->
        faceDetector.process(inputImage)
            .addOnSuccessListener { faces ->
                val minWidthPx = bitmap.width * MIN_PORTRAIT_FACE_RATIO
                val minHeightPx = bitmap.height * MIN_PORTRAIT_FACE_RATIO
                val hasValidPortrait = faces.any { face ->
                    face.boundingBox.width() >= minWidthPx &&
                        face.boundingBox.height() >= minHeightPx
                }
                if (continuation.isActive) {
                    continuation.resume(hasValidPortrait)
                }
            }
            .addOnFailureListener { error ->
                Log.w(TAG, "Portrait face detection failed, assuming false", error)
                if (continuation.isActive) {
                    continuation.resume(false)
                }
            }
    }

    private companion object {
        const val TAG = "KycDocumentOcr"
        const val MIN_PORTRAIT_FACE_RATIO = 0.08f
    }
}
