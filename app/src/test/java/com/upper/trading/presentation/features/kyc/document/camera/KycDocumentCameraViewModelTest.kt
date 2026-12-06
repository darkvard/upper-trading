package com.upper.trading.presentation.features.kyc.document.camera

import app.cash.turbine.test
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.kyc.DocumentOcrExtractor
import com.upper.trading.domain.kyc.DocumentOcrSnapshot
import com.upper.trading.domain.validator.DocumentValidator
import com.upper.trading.domain.model.CachedKycDocuments
import com.upper.trading.domain.model.CachedKycSelfie
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.model.KycPresignedUrl
import com.upper.trading.domain.model.KycStatus
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.repository.KycRepository
import com.upper.trading.domain.usecase.kyc.SubmitKycDocumentsUseCase
import com.upper.trading.domain.usecase.kyc.UploadKycImageUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KycDocumentCameraViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeKycRepository
    private lateinit var fakeOcrExtractor: FakeDocumentOcrExtractor
    private lateinit var viewModel: KycDocumentCameraViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeKycRepository()
        fakeOcrExtractor = FakeDocumentOcrExtractor()
        val uploadUseCase = UploadKycImageUseCase(fakeRepository)
        val submitUseCase = SubmitKycDocumentsUseCase(fakeRepository, uploadUseCase)
        viewModel = KycDocumentCameraViewModel(
            kycRepository = fakeRepository,
            submitKycDocumentsUseCase = submitUseCase,
            ocrExtractor = fakeOcrExtractor,
            documentValidator = DocumentValidator()
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `national id flows through front capture, info toast, back capture, ocr processing, preview, and submit`() =
        runTest {
            val frontBytes = byteArrayOf(1, 2)
            val backBytes = byteArrayOf(3, 4)
            fakeOcrExtractor.responses[frontBytes.contentHashCode()] = Result.success(
                DocumentOcrSnapshot(
                    rawText = "CITIZEN IDENTITY\nNo: 001095012345\nName: NGUYEN VAN A",
                    hasPortraitFace = true
                )
            )
            fakeOcrExtractor.responses[backBytes.contentHashCode()] = Result.success(
                DocumentOcrSnapshot(
                    rawText = "PERSONAL IDENTIFICATION\nIDVNM095012345<<<<<<\n950101M300101VNM<<2",
                    hasPortraitFace = false
                )
            )

            viewModel.onIntent(
                KycDocumentCameraIntent.Initialize(KycIdDocumentType.NATIONAL_ID, "selfie-1")
            )
            advanceUntilIdle()

            viewModel.effect.test {
                viewModel.onIntent(KycDocumentCameraIntent.PhotoCaptured(frontBytes))
                expectNoEvents()
            }
            assertEquals(DocumentCameraUiStage.CAMERA, viewModel.state.value.uiStage)
            assertEquals(DocumentScanSide.BACK, viewModel.state.value.activeSide)

            viewModel.onIntent(KycDocumentCameraIntent.PhotoCaptured(backBytes))
            assertEquals(DocumentCameraUiStage.PROCESSING, viewModel.state.value.uiStage)

            advanceUntilIdle()
            assertTrue(viewModel.state.value.isProcessingComplete)
            assertEquals(DocumentCardScanStatus.VERIFIED, viewModel.state.value.frontScanStatus)
            assertEquals(DocumentCardScanStatus.VERIFIED, viewModel.state.value.backScanStatus)

            viewModel.onIntent(KycDocumentCameraIntent.AdvanceToPreviewClick)
            assertEquals(DocumentCameraUiStage.PREVIEW, viewModel.state.value.uiStage)

            viewModel.effect.test {
                viewModel.onIntent(KycDocumentCameraIntent.SubmitKycClick)
                advanceUntilIdle()
                assertEquals(KycDocumentCameraEffect.SubmissionCompleted, awaitItem())
            }
            assertEquals(2, fakeRepository.uploadCount)
            assertEquals(1, fakeRepository.submitCount)
        }

    @Test
    fun `passport enters processing directly after front and submits single key`() = runTest {
        val passportBytes = byteArrayOf(5, 6)
        fakeOcrExtractor.responses[passportBytes.contentHashCode()] = Result.success(
            DocumentOcrSnapshot(
                rawText = "PASSPORT\nP<VNMNGUYEN<<AN<<<<<<<<<<<<\nC1234567VNM900101M300101<<<0",
                hasPortraitFace = true
            )
        )

        viewModel.onIntent(
            KycDocumentCameraIntent.Initialize(KycIdDocumentType.PASSPORT, "selfie-1")
        )
        advanceUntilIdle()

        viewModel.onIntent(KycDocumentCameraIntent.PhotoCaptured(passportBytes))
        assertEquals(DocumentCameraUiStage.PROCESSING, viewModel.state.value.uiStage)

        advanceUntilIdle()
        assertTrue(viewModel.state.value.isProcessingComplete)
        viewModel.onIntent(KycDocumentCameraIntent.AdvanceToPreviewClick)
        assertEquals(DocumentCameraUiStage.PREVIEW, viewModel.state.value.uiStage)

        viewModel.effect.test {
            viewModel.onIntent(KycDocumentCameraIntent.SubmitKycClick)
            advanceUntilIdle()
            assertEquals(KycDocumentCameraEffect.SubmissionCompleted, awaitItem())
        }
        assertEquals(1, fakeRepository.uploadCount)
        assertEquals(1, fakeRepository.submitCount)
        assertNull(fakeRepository.lastSubmittedBackKey)
    }

    @Test
    fun `duplicate front and back images fail processing and retake resets full capture flow`() =
        runTest {
            val frontBytes = byteArrayOf(10, 11)
            val backBytes = byteArrayOf(12, 13)
            val frontText = DocumentOcrSnapshot(
                rawText = "CITIZEN IDENTITY\nNo: 001095012345\nName: NGUYEN VAN A",
                hasPortraitFace = true
            )
            val duplicateBackText = DocumentOcrSnapshot(
                rawText = "CITIZEN IDENTITY\nNo: 001095012345\nName: NGUYEN VAN A",
                hasPortraitFace = false
            )
            fakeOcrExtractor.responses[frontBytes.contentHashCode()] = Result.success(frontText)
            fakeOcrExtractor.responses[backBytes.contentHashCode()] = Result.success(duplicateBackText)

            viewModel.onIntent(
                KycDocumentCameraIntent.Initialize(KycIdDocumentType.NATIONAL_ID, "selfie-1")
            )
            advanceUntilIdle()

            viewModel.onIntent(KycDocumentCameraIntent.PhotoCaptured(frontBytes))
            viewModel.onIntent(KycDocumentCameraIntent.PhotoCaptured(backBytes))
            advanceUntilIdle()

            assertEquals(DocumentCameraUiStage.PROCESSING, viewModel.state.value.uiStage)
            assertEquals(DocumentCardScanStatus.VERIFIED, viewModel.state.value.frontScanStatus)
            assertEquals(DocumentCardScanStatus.FAILED, viewModel.state.value.backScanStatus)
            assertEquals(
                UiText.StringResource(R.string.kyc_document_error_duplicate_sides),
                viewModel.state.value.processingError
            )
            assertFalse(viewModel.state.value.isProcessingComplete)

            viewModel.onIntent(KycDocumentCameraIntent.RetakeClick)
            assertEquals(DocumentCameraUiStage.CAMERA, viewModel.state.value.uiStage)
            assertEquals(DocumentScanSide.FRONT, viewModel.state.value.activeSide)
            assertNull(viewModel.state.value.frontBytes)
            assertNull(viewModel.state.value.backBytes)
            assertNull(viewModel.state.value.processingError)
        }

    @Test
    fun `cached documents open preview, skip unchanged submit, and full retake clears cache cleanly`() =
        runTest {
            val signature = SubmitKycDocumentsUseCase.buildSignature(
                documentType = KycIdDocumentType.NATIONAL_ID,
                frontKey = "cached-front",
                backKey = "cached-back",
                selfieKey = "selfie-1"
            )
            fakeRepository.cachedDocuments = CachedKycDocuments(
                documentType = KycIdDocumentType.NATIONAL_ID,
                frontKey = "cached-front",
                frontBytes = byteArrayOf(1),
                backKey = "cached-back",
                backBytes = byteArrayOf(2),
                submittedSignature = signature
            )

            viewModel.onIntent(
                KycDocumentCameraIntent.Initialize(KycIdDocumentType.NATIONAL_ID, "selfie-1")
            )
            advanceUntilIdle()
            assertEquals(DocumentCameraUiStage.PREVIEW, viewModel.state.value.uiStage)

            // Unchanged submit skips remote calls.
            viewModel.effect.test {
                viewModel.onIntent(KycDocumentCameraIntent.SubmitKycClick)
                advanceUntilIdle()
                assertEquals(KycDocumentCameraEffect.SubmissionCompleted, awaitItem())
            }
            assertEquals(0, fakeRepository.uploadCount)
            assertEquals(0, fakeRepository.submitCount)

            // Retake restarts from Front with cleared keys and re-uploads on new Submit.
            viewModel.onIntent(KycDocumentCameraIntent.RetakeClick)
            assertEquals(DocumentCameraUiStage.CAMERA, viewModel.state.value.uiStage)
            assertEquals(DocumentScanSide.FRONT, viewModel.state.value.activeSide)
            assertNull(viewModel.state.value.cachedFrontKey)
            assertNull(viewModel.state.value.cachedBackKey)
            assertNull(viewModel.state.value.frontBytes)
            assertNull(viewModel.state.value.backBytes)

            val newFront = byteArrayOf(20, 21)
            val newBack = byteArrayOf(22, 23)
            fakeOcrExtractor.responses[newFront.contentHashCode()] = Result.success(
                DocumentOcrSnapshot(
                    rawText = "CITIZEN IDENTITY\nNo: 001095012345\nName: NGUYEN VAN A",
                    hasPortraitFace = true
                )
            )
            fakeOcrExtractor.responses[newBack.contentHashCode()] = Result.success(
                DocumentOcrSnapshot(
                    rawText = "PERSONAL IDENTIFICATION\nIDVNM095012345<<<<<<\n950101M300101VNM<<2",
                    hasPortraitFace = false
                )
            )

            viewModel.effect.test {
                viewModel.onIntent(KycDocumentCameraIntent.PhotoCaptured(newFront))
                expectNoEvents()
            }
            viewModel.onIntent(KycDocumentCameraIntent.PhotoCaptured(newBack))
            advanceUntilIdle()
            viewModel.onIntent(KycDocumentCameraIntent.AdvanceToPreviewClick)
            assertEquals(DocumentCameraUiStage.PREVIEW, viewModel.state.value.uiStage)

            viewModel.effect.test {
                viewModel.onIntent(KycDocumentCameraIntent.SubmitKycClick)
                advanceUntilIdle()
                assertEquals(KycDocumentCameraEffect.SubmissionCompleted, awaitItem())
            }
            assertEquals(2, fakeRepository.uploadCount)
            assertEquals(1, fakeRepository.submitCount)
        }

    @Test
    fun `manual capture triggers capture effect only when in camera stage`() = runTest {
        viewModel.onIntent(
            KycDocumentCameraIntent.Initialize(KycIdDocumentType.NATIONAL_ID, "selfie-1")
        )
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.onIntent(KycDocumentCameraIntent.ManualCaptureClick)
            assertEquals(KycDocumentCameraEffect.TriggerCapture, awaitItem())
            assertTrue(viewModel.state.value.isCapturing)
        }
    }

    @Test
    fun `forceNewScan ignores cached documents and starts at front camera`() = runTest {
        fakeRepository.cachedDocuments = CachedKycDocuments(
            documentType = KycIdDocumentType.NATIONAL_ID,
            frontKey = "cached-front",
            frontBytes = byteArrayOf(1),
            backKey = "cached-back",
            backBytes = byteArrayOf(2),
            submittedSignature = "sig-1"
        )

        viewModel.onIntent(
            KycDocumentCameraIntent.Initialize(
                documentType = KycIdDocumentType.NATIONAL_ID,
                selfieKey = "selfie-1",
                forceNewScan = true
            )
        )
        advanceUntilIdle()

        assertEquals(DocumentCameraUiStage.CAMERA, viewModel.state.value.uiStage)
        assertEquals(DocumentScanSide.FRONT, viewModel.state.value.activeSide)
        assertFalse(viewModel.state.value.isCheckingCache)
    }

    @Test
    fun `retake to selector from preview emits NavigateBackToSelector effect`() = runTest {
        fakeRepository.cachedDocuments = CachedKycDocuments(
            documentType = KycIdDocumentType.NATIONAL_ID,
            frontKey = "cached-front",
            frontBytes = byteArrayOf(1),
            backKey = "cached-back",
            backBytes = byteArrayOf(2),
            submittedSignature = "sig-1"
        )

        viewModel.onIntent(
            KycDocumentCameraIntent.Initialize(
                documentType = KycIdDocumentType.NATIONAL_ID,
                selfieKey = "selfie-1",
                forceNewScan = false
            )
        )
        advanceUntilIdle()
        assertEquals(DocumentCameraUiStage.PREVIEW, viewModel.state.value.uiStage)

        viewModel.effect.test {
            viewModel.onIntent(KycDocumentCameraIntent.RetakeToSelectorClick)
            assertEquals(KycDocumentCameraEffect.NavigateBackToSelector, awaitItem())
        }
    }

    private class FakeDocumentOcrExtractor : DocumentOcrExtractor {
        val responses = mutableMapOf<Int, Result<DocumentOcrSnapshot>>()

        override suspend fun extractText(jpegBytes: ByteArray): Result<DocumentOcrSnapshot> {
            return responses[jpegBytes.contentHashCode()]
                ?: Result.failure(IllegalStateException("Missing mock OCR response"))
        }
    }

    private class FakeKycRepository : KycRepository {
        var cachedDocuments: CachedKycDocuments? = null
        var uploadCount = 0
        var submitCount = 0
        var lastSubmittedBackKey: String? = "initial"

        override suspend fun getKycStatus(): Result<KycStatus> = error("unused")

        override suspend fun createPresignedUrl(
            documentType: KycPresignedDocumentType,
            contentType: String
        ): Result<KycPresignedUrl> = Result.success(
            KycPresignedUrl(
                uploadUrl = "https://mock/${documentType.name}",
                fileKey = "key-${documentType.name}",
                expiresInSeconds = 300
            )
        )

        override suspend fun uploadToPresignedUrl(
            uploadUrl: String,
            documentType: KycPresignedDocumentType,
            fileKey: String,
            imageBytes: ByteArray,
            contentType: String
        ): Result<Unit> {
            uploadCount++
            return Result.success(Unit)
        }

        override suspend fun submitDocuments(
            idDocumentType: KycIdDocumentType,
            idFrontKey: String,
            idBackKey: String?,
            selfieKey: String
        ): Result<Unit> {
            submitCount++
            lastSubmittedBackKey = idBackKey
            return Result.success(Unit)
        }

        override fun observeKycTier(): Flow<KycTier> = MutableStateFlow(KycTier.TIER_0_UNVERIFIED)
        override fun observeSavedSelfiePath(): Flow<String> = MutableStateFlow("")
        override suspend fun getCachedSelfie(): CachedKycSelfie? = null
        override suspend fun saveSubmittedDocumentMetadata(documentType: KycIdDocumentType, signature: String) {}
        override suspend fun getCachedDocuments(): CachedKycDocuments? = cachedDocuments
    }
}
