package com.upper.trading.domain.kyc

/**
 * Raw OCR and portrait-face attributes extracted from a cropped document JPEG image.
 */
data class DocumentOcrSnapshot(
    val rawText: String,
    val hasPortraitFace: Boolean = false,
    val lines: List<String> = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
) {
    val nonWhitespaceChars: Int
        get() = rawText.count { !it.isWhitespace() }
}

/**
 * Abstracts on-device OCR and portrait extraction so ViewModels stay free of Android/ML Kit APIs.
 */
interface DocumentOcrExtractor {
    suspend fun extractText(jpegBytes: ByteArray): Result<DocumentOcrSnapshot>
}
