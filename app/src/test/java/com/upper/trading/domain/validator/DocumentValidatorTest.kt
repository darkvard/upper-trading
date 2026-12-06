package com.upper.trading.domain.validator

import com.upper.trading.domain.kyc.DocumentOcrSnapshot
import com.upper.trading.domain.model.KycIdDocumentType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentValidatorTest {

    private val validator = DocumentValidator()

    @Test
    fun `rejects snapshot with insufficient characters or lines`() {
        val result = validator.validate(
            documentType = KycIdDocumentType.NATIONAL_ID,
            side = DocumentValidationSide.FRONT,
            snapshot = DocumentOcrSnapshot(rawText = "ABC 123", hasPortraitFace = true)
        )
        assertFalse(result.isValid)
        assertEquals(DocumentValidationFailure.UNREADABLE_TEXT, result.failure)
    }

    @Test
    fun `rejects front side when no portrait face is detected`() {
        val backLikeSnapshot = DocumentOcrSnapshot(
            rawText = """
                CỤC TRƯỞNG CỤC CẢNH SÁT
                IDVNM3060138962079306013896<<2
                0611110F3111116VNM<<<<<<<<<<<2
            """.trimIndent(),
            hasPortraitFace = false
        )
        val result = validator.validate(
            documentType = KycIdDocumentType.NATIONAL_ID,
            side = DocumentValidationSide.FRONT,
            snapshot = backLikeSnapshot
        )
        assertFalse(result.isValid)
        assertEquals(DocumentValidationFailure.NO_PORTRAIT_ON_FRONT, result.failure)
    }

    @Test
    fun `rejects back side when user accidentally captures front side for back`() {
        val front = DocumentOcrSnapshot(
            rawText = """
                CĂN CƯỚC CÔNG DÂN
                Số / No.: 079306013896
                Họ và tên: NGUYỄN HUỲNH MINH THƯ
            """.trimIndent(),
            hasPortraitFace = true
        )
        val slightlyDifferentFront = DocumentOcrSnapshot(
            rawText = """
                CĂN CƯỚC CÔNG DÂN
                Citizen Identity Card
                Số / No.: 079306013896
                Quê quán: Nhà Bè, Hồ Chí Minh
            """.trimIndent(),
            hasPortraitFace = true
        )

        val result = validator.validate(
            documentType = KycIdDocumentType.NATIONAL_ID,
            side = DocumentValidationSide.BACK,
            snapshot = slightlyDifferentFront,
            pairedFrontSnapshot = front
        )
        assertFalse(result.isValid)
        assertEquals(DocumentValidationFailure.WRONG_SIDE_FRONT_ON_BACK, result.failure)
    }

    @Test
    fun `rejects mismatched document type when passport scanned for national id`() {
        val passportSnapshot = DocumentOcrSnapshot(
            rawText = """
                PASSPORT
                P<VNMNGUYEN<<VAN<AN<<<<<<<<<<<<<<<<<<<<<<<
                C12345678VNM9001011M3001018<<<<<<<<<<<<<<04
            """.trimIndent(),
            hasPortraitFace = true
        )

        val result = validator.validate(
            documentType = KycIdDocumentType.NATIONAL_ID,
            side = DocumentValidationSide.FRONT,
            snapshot = passportSnapshot
        )
        assertFalse(result.isValid)
        assertEquals(DocumentValidationFailure.WRONG_DOCUMENT_TYPE, result.failure)
    }

    @Test
    fun `passport passes when portrait and valid MRZ line are present`() {
        val snapshot = DocumentOcrSnapshot(
            rawText = """
                PASSPORT
                P<VNMNGUYEN<<VAN<AN<<<<<<<<<<<<<<<<<<<<<<<
                C12345678VNM9001011M3001018<<<<<<<<<<<<<<04
            """.trimIndent(),
            hasPortraitFace = true
        )
        val result = validator.validate(
            documentType = KycIdDocumentType.PASSPORT,
            side = DocumentValidationSide.FRONT,
            snapshot = snapshot
        )
        assertTrue(result.isValid)
    }

    @Test
    fun `passport fails when portrait exists but neither MRZ nor keywords exist`() {
        val snapshot = DocumentOcrSnapshot(
            rawText = """
                STUDENT MEMBERSHIP CARD
                VALID FOR LIBRARY ACCESS ONLY
                UNIVERSITY CAMPUS
            """.trimIndent(),
            hasPortraitFace = true
        )
        val result = validator.validate(
            documentType = KycIdDocumentType.PASSPORT,
            side = DocumentValidationSide.FRONT,
            snapshot = snapshot
        )
        assertFalse(result.isValid)
        assertEquals(DocumentValidationFailure.PASSPORT_MRZ_OR_KEYWORDS_MISSING, result.failure)
    }

    @Test
    fun `national id front passes with portrait + 12 digit citizen number and back passes with TD1 MRZ`() {
        val front = DocumentOcrSnapshot(
            rawText = """
                CĂN CƯỚC CÔNG DÂN
                Số / No: 001095012345
                Họ và tên: NGUYEN VAN A
            """.trimIndent(),
            hasPortraitFace = true
        )
        val back = DocumentOcrSnapshot(
            rawText = """
                Đặc điểm nhận dạng: Nốt ruồi
                IDVNM0950123451001095012345<<8
                9501012M3001015VNM<<<<<<<<<<<2
            """.trimIndent(),
            hasPortraitFace = false
        )

        assertTrue(
            validator.validate(KycIdDocumentType.NATIONAL_ID, DocumentValidationSide.FRONT, front).isValid
        )
        assertTrue(
            validator.validate(
                KycIdDocumentType.NATIONAL_ID,
                DocumentValidationSide.BACK,
                back,
                pairedFrontSnapshot = front
            ).isValid
        )
    }

    @Test
    fun `rejects when back side text duplicates front side text`() {
        val front = DocumentOcrSnapshot(
            rawText = """
                CĂN CƯỚC CÔNG DÂN
                Số / No: 001095012345
                Họ và tên: NGUYEN VAN A
            """.trimIndent(),
            hasPortraitFace = true
        )
        val duplicateBack = DocumentOcrSnapshot(
            rawText = """
                CĂN CƯỚC CÔNG DÂN
                Số / No: 001095012345
                Họ và tên: NGUYEN VAN A
            """.trimIndent(),
            hasPortraitFace = false
        )

        val result = validator.validate(
            documentType = KycIdDocumentType.NATIONAL_ID,
            side = DocumentValidationSide.BACK,
            snapshot = duplicateBack,
            pairedFrontSnapshot = front
        )
        assertFalse(result.isValid)
        assertEquals(DocumentValidationFailure.DUPLICATE_FRONT_AND_BACK, result.failure)
    }

    @Test
    fun `driver license validates both front with portrait and back sides`() {
        val front = DocumentOcrSnapshot(
            rawText = """
                GIẤY PHÉP LÁI XE
                No: 790123456789
                Class: B2
            """.trimIndent(),
            hasPortraitFace = true
        )
        val back = DocumentOcrSnapshot(
            rawText = """
                Các loại xe cơ giới đường bộ được điều khiển
                Hạng B2: Ô tô chở người đến 9 chỗ ngồi
                Ngày cấp: 01/01/2023
            """.trimIndent(),
            hasPortraitFace = false
        )

        assertTrue(
            validator.validate(KycIdDocumentType.DRIVER_LICENSE, DocumentValidationSide.FRONT, front).isValid
        )
        assertTrue(
            validator.validate(
                KycIdDocumentType.DRIVER_LICENSE,
                DocumentValidationSide.BACK,
                back,
                pairedFrontSnapshot = front
            ).isValid
        )
    }
}
