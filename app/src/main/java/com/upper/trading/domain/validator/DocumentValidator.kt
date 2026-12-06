package com.upper.trading.domain.validator

import com.upper.trading.domain.kyc.DocumentOcrSnapshot
import com.upper.trading.domain.model.KycIdDocumentType
import java.text.Normalizer
import javax.inject.Inject

enum class DocumentValidationSide {
    FRONT,
    BACK
}

enum class DocumentValidationFailure {
    UNREADABLE_TEXT,
    NO_PORTRAIT_ON_FRONT,
    WRONG_DOCUMENT_TYPE,
    WRONG_SIDE_FRONT_ON_BACK,
    PASSPORT_MRZ_OR_KEYWORDS_MISSING,
    NATIONAL_ID_FRONT_INVALID,
    NATIONAL_ID_BACK_INVALID,
    DRIVER_LICENSE_FRONT_INVALID,
    DRIVER_LICENSE_BACK_INVALID,
    DUPLICATE_FRONT_AND_BACK
}

data class DocumentValidationResult(
    val isValid: Boolean,
    val failure: DocumentValidationFailure? = null
) {
    companion object {
        fun valid() = DocumentValidationResult(isValid = true)
        fun invalid(reason: DocumentValidationFailure) =
            DocumentValidationResult(isValid = false, failure = reason)
    }
}

/**
 * Validates extracted OCR text and portrait presence against per-document and per-side rules.
 * Pure Kotlin with zero Android or ML Kit dependencies.
 */
class DocumentValidator @Inject constructor() {

    fun validate(
        documentType: KycIdDocumentType,
        side: DocumentValidationSide,
        snapshot: DocumentOcrSnapshot,
        pairedFrontSnapshot: DocumentOcrSnapshot? = null
    ): DocumentValidationResult {
        if (snapshot.nonWhitespaceChars < MIN_DOCUMENT_CHARS || snapshot.lines.size < MIN_LINES) {
            return DocumentValidationResult.invalid(DocumentValidationFailure.UNREADABLE_TEXT)
        }

        if (side == DocumentValidationSide.FRONT && !snapshot.hasPortraitFace) {
            return DocumentValidationResult.invalid(DocumentValidationFailure.NO_PORTRAIT_ON_FRONT)
        }

        if (side == DocumentValidationSide.BACK &&
            pairedFrontSnapshot != null &&
            isDuplicateContent(pairedFrontSnapshot, snapshot)
        ) {
            return DocumentValidationResult.invalid(DocumentValidationFailure.DUPLICATE_FRONT_AND_BACK)
        }

        return when (documentType) {
            KycIdDocumentType.PASSPORT -> validatePassport(snapshot)
            KycIdDocumentType.NATIONAL_ID -> validateNationalId(side, snapshot)
            KycIdDocumentType.DRIVER_LICENSE -> validateDriverLicense(side, snapshot)
        }
    }

    private fun validatePassport(snapshot: DocumentOcrSnapshot): DocumentValidationResult {
        val normalizedUpper = normalizeAsciiUpper(snapshot.rawText)
        if (hasNationalIdStrongMarkers(normalizedUpper) || hasDriverLicenseStrongMarkers(normalizedUpper)) {
            return DocumentValidationResult.invalid(DocumentValidationFailure.WRONG_DOCUMENT_TYPE)
        }

        val hasMrzLine = snapshot.lines.any { line ->
            val compact = line.replace(" ", "").uppercase()
            compact.startsWith("P<") || (compact.count { it == '<' } >= 4 && compact.length >= 20)
        }
        val hasKeywords = PASSPORT_KEYWORDS.any { normalizedUpper.contains(it) }
        val hasPassportNumber = PASSPORT_NUMBER_REGEX.containsMatchIn(normalizedUpper)

        return if (hasMrzLine || (hasKeywords && hasPassportNumber)) {
            DocumentValidationResult.valid()
        } else {
            DocumentValidationResult.invalid(DocumentValidationFailure.PASSPORT_MRZ_OR_KEYWORDS_MISSING)
        }
    }

    private fun validateNationalId(
        side: DocumentValidationSide,
        snapshot: DocumentOcrSnapshot
    ): DocumentValidationResult {
        val normalizedUpper = normalizeAsciiUpper(snapshot.rawText)
        if (hasPassportStrongMarkers(normalizedUpper) || hasDriverLicenseStrongMarkers(normalizedUpper)) {
            return DocumentValidationResult.invalid(DocumentValidationFailure.WRONG_DOCUMENT_TYPE)
        }

        val nonMrzText = snapshot.lines
            .filterNot { it.contains("<<") }
            .joinToString("\n")
            .let(::normalizeAsciiUpper)
        val hasIdNumber = ID_DIGITS_REGEX.containsMatchIn(nonMrzText.replace(" ", ""))
        val hasFrontKeyword = NATIONAL_ID_FRONT_KEYWORDS.any { normalizedUpper.contains(it) }
        val hasBackKeyword = NATIONAL_ID_BACK_KEYWORDS.any { normalizedUpper.contains(it) }
        val hasTd1Mrz = snapshot.lines.any { line ->
            val compact = line.replace(" ", "").uppercase()
            (compact.startsWith("ID") && compact.count { it == '<' } >= 2) ||
                (compact.count { it == '<' } >= 5 && compact.length >= 22)
        }

        return if (side == DocumentValidationSide.FRONT) {
            if (hasTd1Mrz || (hasBackKeyword && !hasFrontKeyword)) {
                DocumentValidationResult.invalid(DocumentValidationFailure.NATIONAL_ID_FRONT_INVALID)
            } else if (hasIdNumber || hasFrontKeyword) {
                DocumentValidationResult.valid()
            } else {
                DocumentValidationResult.invalid(DocumentValidationFailure.NATIONAL_ID_FRONT_INVALID)
            }
        } else {
            if (snapshot.hasPortraitFace && hasFrontKeyword && !hasTd1Mrz && !hasBackKeyword) {
                DocumentValidationResult.invalid(DocumentValidationFailure.WRONG_SIDE_FRONT_ON_BACK)
            } else if (hasTd1Mrz || hasBackKeyword || snapshot.nonWhitespaceChars >= MIN_BACK_FALLBACK_CHARS) {
                DocumentValidationResult.valid()
            } else {
                DocumentValidationResult.invalid(DocumentValidationFailure.NATIONAL_ID_BACK_INVALID)
            }
        }
    }

    private fun validateDriverLicense(
        side: DocumentValidationSide,
        snapshot: DocumentOcrSnapshot
    ): DocumentValidationResult {
        val normalizedUpper = normalizeAsciiUpper(snapshot.rawText)
        if (hasPassportStrongMarkers(normalizedUpper) || hasNationalIdStrongMarkers(normalizedUpper)) {
            return DocumentValidationResult.invalid(DocumentValidationFailure.WRONG_DOCUMENT_TYPE)
        }

        val hasFrontKeyword = DRIVER_LICENSE_KEYWORDS.any { normalizedUpper.contains(it) }
        val hasBackKeyword = DRIVER_LICENSE_BACK_KEYWORDS.any { normalizedUpper.contains(it) }
        val hasLicenseCode = LICENSE_CODE_REGEX.containsMatchIn(normalizedUpper.replace(" ", ""))

        return if (side == DocumentValidationSide.FRONT) {
            if (hasFrontKeyword || hasLicenseCode) {
                DocumentValidationResult.valid()
            } else {
                DocumentValidationResult.invalid(DocumentValidationFailure.DRIVER_LICENSE_FRONT_INVALID)
            }
        } else {
            if (snapshot.hasPortraitFace && hasFrontKeyword && !hasBackKeyword) {
                DocumentValidationResult.invalid(DocumentValidationFailure.WRONG_SIDE_FRONT_ON_BACK)
            } else if (hasBackKeyword || hasFrontKeyword || snapshot.nonWhitespaceChars >= MIN_BACK_FALLBACK_CHARS) {
                DocumentValidationResult.valid()
            } else {
                DocumentValidationResult.invalid(DocumentValidationFailure.DRIVER_LICENSE_BACK_INVALID)
            }
        }
    }

    private fun hasPassportStrongMarkers(normalizedUpper: String): Boolean {
        return PASSPORT_STRONG_KEYWORDS.any { normalizedUpper.contains(it) } ||
            normalizedUpper.lines().any { it.replace(" ", "").startsWith("P<") }
    }

    private fun hasNationalIdStrongMarkers(normalizedUpper: String): Boolean {
        return NATIONAL_ID_STRONG_KEYWORDS.any { normalizedUpper.contains(it) }
    }

    private fun hasDriverLicenseStrongMarkers(normalizedUpper: String): Boolean {
        return DRIVER_LICENSE_STRONG_KEYWORDS.any { normalizedUpper.contains(it) }
    }

    private fun isDuplicateContent(
        front: DocumentOcrSnapshot,
        back: DocumentOcrSnapshot
    ): Boolean {
        val frontSet = front.lines.map { normalizeAsciiUpper(it) }.filter { it.length >= 4 }.toSet()
        val backSet = back.lines.map { normalizeAsciiUpper(it) }.filter { it.length >= 4 }.toSet()
        if (frontSet.isEmpty() || backSet.isEmpty()) return false
        val intersectionCount = frontSet.intersect(backSet).size
        val minSize = minOf(frontSet.size, backSet.size)
        return intersectionCount.toFloat() / minSize.toFloat() >= DUPLICATE_OVERLAP_THRESHOLD
    }

    private fun normalizeAsciiUpper(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return DIACRITICS_REGEX.replace(decomposed, "")
            .replace('Đ', 'D')
            .replace('đ', 'd')
            .uppercase()
    }

    companion object {
        const val MIN_DOCUMENT_CHARS = 12
        const val MIN_BACK_FALLBACK_CHARS = 18
        const val MIN_LINES = 2
        const val DUPLICATE_OVERLAP_THRESHOLD = 0.80f

        private val DIACRITICS_REGEX = "\\p{InCombiningDiacriticalMarks}+".toRegex()
        private val ID_DIGITS_REGEX = "\\d{9,12}".toRegex()
        private val PASSPORT_NUMBER_REGEX = "[A-Z0-9]{7,9}".toRegex()
        private val LICENSE_CODE_REGEX = "[A-Z0-9]{6,14}".toRegex()

        private val PASSPORT_STRONG_KEYWORDS = listOf("PASSPORT", "HO CHIEU", "PASSEPORT")
        private val PASSPORT_KEYWORDS = PASSPORT_STRONG_KEYWORDS + listOf("SURNAME", "NATIONALITY")

        private val NATIONAL_ID_STRONG_KEYWORDS = listOf(
            "CAN CUOC", "CITIZEN IDENTITY", "CHUNG MINH", "IDVNM"
        )
        private val NATIONAL_ID_FRONT_KEYWORDS = NATIONAL_ID_STRONG_KEYWORDS + listOf(
            "IDENTITY CARD", "NATIONAL ID", "FULL NAME", "HO VA TEN"
        )
        private val NATIONAL_ID_BACK_KEYWORDS = listOf(
            "DAC DIEM", "PERSONAL IDENTIFICATION", "NGAY CAP", "DATE OF ISSUE",
            "CUC TRUONG", "CUC CANH SAT", "BO CONG AN", "CONG AN", "NGON TRO", "NOI THUONG TRU"
        )

        private val DRIVER_LICENSE_STRONG_KEYWORDS = listOf(
            "GIAY PHEP LAI XE", "DRIVER LICENSE", "DRIVER LICENCE", "DRIVING LICENCE", "DRIVING LICENSE"
        )
        private val DRIVER_LICENSE_KEYWORDS = DRIVER_LICENSE_STRONG_KEYWORDS + listOf(
            "DRIVER", "LICENCE", "LICENSE", "LAI XE", "CLASS", "HANG"
        )
        private val DRIVER_LICENSE_BACK_KEYWORDS = listOf(
            "CAC LOAI XE", "MOTOR", "DIEU KHIEN", "NGAY TRUNG TUYEN", "BEGINNING"
        )
    }
}
