package com.upper.trading.presentation.features.kyc.selfie.camera

import app.cash.turbine.test
import com.upper.trading.domain.model.CachedKycDocuments
import com.upper.trading.domain.model.CachedKycSelfie
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.model.KycPresignedUrl
import com.upper.trading.domain.model.KycStatus
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.repository.KycRepository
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
class KycSelfieCameraViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeKycRepository
    private lateinit var viewModel: KycSelfieCameraViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeKycRepository()
        viewModel = KycSelfieCameraViewModel(
            kycRepository = fakeRepository,
            uploadKycImageUseCase = UploadKycImageUseCase(fakeRepository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `FaceEvaluated with shouldAutoCapture triggers capture effect and ignores further updates`() = runTest {
        advanceUntilIdle()
        viewModel.effect.test {
            viewModel.onIntent(
                KycSelfieCameraIntent.FaceEvaluated(
                    step = FaceLivenessStep.HOLD_STILL,
                    guideStatus = FaceGuideStatus.CAPTURING,
                    progress = 1f,
                    shouldAutoCapture = true
                )
            )
            advanceUntilIdle()

            assertTrue(viewModel.state.value.isCapturing)
            assertEquals(KycSelfieCameraEffect.TriggerCapture, awaitItem())

            viewModel.onIntent(
                KycSelfieCameraIntent.FaceEvaluated(
                    step = FaceLivenessStep.CENTER_FACE,
                    guideStatus = FaceGuideStatus.NO_FACE,
                    progress = 0f,
                    shouldAutoCapture = false
                )
            )
            assertEquals(1f, viewModel.state.value.progress, 0.001f)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `PhotoCaptured enters preview mode and RetakePhoto resets back to live camera`() = runTest {
        advanceUntilIdle()
        val sampleBytes = byteArrayOf(10, 20, 30)
        viewModel.onIntent(KycSelfieCameraIntent.PhotoCaptured(sampleBytes))

        assertTrue(viewModel.state.value.isPreviewMode)
        assertFalse(viewModel.state.value.isCapturing)
        assertEquals(1f, viewModel.state.value.progress, 0.001f)

        viewModel.onIntent(KycSelfieCameraIntent.RetakePhoto)

        assertFalse(viewModel.state.value.isPreviewMode)
        assertNull(viewModel.state.value.capturedBytes)
        assertEquals(0f, viewModel.state.value.progress, 0.001f)
        assertEquals(FaceLivenessStep.CENTER_FACE, viewModel.state.value.currentStep)
    }

    @Test
    fun `CaptureFailed keeps HOLD_STILL progress and emits ShowError`() = runTest {
        advanceUntilIdle()
        viewModel.effect.test {
            viewModel.onIntent(KycSelfieCameraIntent.CaptureFailed)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isCapturing)
            assertEquals(FaceLivenessStep.HOLD_STILL, viewModel.state.value.currentStep)
            assertEquals(5f / 6f, viewModel.state.value.progress, 0.001f)
            assertTrue(awaitItem() is KycSelfieCameraEffect.ShowError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `CaptureFaceInvalid keeps HOLD_STILL progress and emits ShowError`() = runTest {
        advanceUntilIdle()
        viewModel.effect.test {
            viewModel.onIntent(KycSelfieCameraIntent.CaptureFaceInvalid)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isCapturing)
            assertEquals(FaceLivenessStep.HOLD_STILL, viewModel.state.value.currentStep)
            assertEquals(5f / 6f, viewModel.state.value.progress, 0.001f)
            assertTrue(awaitItem() is KycSelfieCameraEffect.ShowError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `CameraUnavailable emits ShowError`() = runTest {
        advanceUntilIdle()
        viewModel.effect.test {
            viewModel.onIntent(KycSelfieCameraIntent.CameraUnavailable)
            advanceUntilIdle()

            assertTrue(awaitItem() is KycSelfieCameraEffect.ShowError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `BackCameraFallbackUsed sets flag and emits ShowInfo once`() = runTest {
        advanceUntilIdle()
        viewModel.effect.test {
            viewModel.onIntent(KycSelfieCameraIntent.BackCameraFallbackUsed)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.isUsingBackCamera)
            assertTrue(awaitItem() is KycSelfieCameraEffect.ShowInfo)

            viewModel.onIntent(KycSelfieCameraIntent.BackCameraFallbackUsed)
            advanceUntilIdle()
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `re-entering with cached selfie opens preview immediately and ConfirmUsePhoto skips re-upload`() = runTest {
        val cached = CachedKycSelfie(
            fileKey = "kyc/user/selfie-cached.jpg",
            localPath = "/tmp/selfie_latest.jpg",
            bytes = byteArrayOf(7, 8, 9)
        )
        fakeRepository.cachedSelfie = cached
        val vmWithCache = KycSelfieCameraViewModel(
            kycRepository = fakeRepository,
            uploadKycImageUseCase = UploadKycImageUseCase(fakeRepository)
        )
        advanceUntilIdle()

        assertTrue(vmWithCache.state.value.isPreviewMode)
        assertFalse(vmWithCache.state.value.isCheckingCache)
        assertEquals(cached.fileKey, vmWithCache.state.value.cachedSelfieKey)

        vmWithCache.effect.test {
            vmWithCache.onIntent(KycSelfieCameraIntent.ConfirmUsePhoto)
            advanceUntilIdle()

            assertEquals(0, fakeRepository.uploadCount)
            assertEquals(
                KycSelfieCameraEffect.SelfieSaved(cached.fileKey),
                awaitItem()
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `RetakePhoto on cached selfie clears cache key and ConfirmUsePhoto uploads new capture`() = runTest {
        fakeRepository.cachedSelfie = CachedKycSelfie(
            fileKey = "kyc/user/selfie-cached.jpg",
            localPath = "/tmp/selfie_latest.jpg",
            bytes = byteArrayOf(7, 8, 9)
        )
        val vmWithCache = KycSelfieCameraViewModel(
            kycRepository = fakeRepository,
            uploadKycImageUseCase = UploadKycImageUseCase(fakeRepository)
        )
        advanceUntilIdle()

        vmWithCache.onIntent(KycSelfieCameraIntent.RetakePhoto)
        assertFalse(vmWithCache.state.value.isPreviewMode)
        assertNull(vmWithCache.state.value.cachedSelfieKey)

        vmWithCache.onIntent(KycSelfieCameraIntent.PhotoCaptured(byteArrayOf(1, 2, 3)))
        vmWithCache.effect.test {
            vmWithCache.onIntent(KycSelfieCameraIntent.ConfirmUsePhoto)
            advanceUntilIdle()

            assertEquals(1, fakeRepository.uploadCount)
            assertEquals(
                KycSelfieCameraEffect.SelfieSaved("kyc/user/selfie-123.jpg"),
                awaitItem()
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ConfirmUsePhoto uploads selfie and emits SelfieSaved on success`() = runTest {
        advanceUntilIdle()
        val sampleBytes = byteArrayOf(1, 2, 3, 4)
        viewModel.onIntent(KycSelfieCameraIntent.PhotoCaptured(sampleBytes))

        viewModel.effect.test {
            viewModel.onIntent(KycSelfieCameraIntent.ConfirmUsePhoto)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isUploading)
            assertEquals(1, fakeRepository.uploadCount)
            assertEquals(KycPresignedDocumentType.SELFIE, fakeRepository.lastUploadedDocType)
            assertEquals(
                KycSelfieCameraEffect.SelfieSaved("kyc/user/selfie-123.jpg"),
                awaitItem()
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ConfirmUsePhoto emits ShowError when upload fails`() = runTest {
        advanceUntilIdle()
        fakeRepository.shouldFailUpload = true
        viewModel.onIntent(KycSelfieCameraIntent.PhotoCaptured(byteArrayOf(1, 2, 3)))

        viewModel.effect.test {
            viewModel.onIntent(KycSelfieCameraIntent.ConfirmUsePhoto)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isUploading)
            assertTrue(awaitItem() is KycSelfieCameraEffect.ShowError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ConfirmUsePhoto runs upload and cached document check together and forwards cachedDocumentType`() =
        runTest {
            advanceUntilIdle()
            fakeRepository.cachedDocuments = CachedKycDocuments(
                documentType = KycIdDocumentType.PASSPORT,
                frontKey = "cached-front",
                frontBytes = byteArrayOf(1),
                backKey = null,
                backBytes = null,
                submittedSignature = "sig"
            )
            viewModel.onIntent(KycSelfieCameraIntent.PhotoCaptured(byteArrayOf(4, 5, 6)))

            viewModel.effect.test {
                viewModel.onIntent(KycSelfieCameraIntent.ConfirmUsePhoto)
                advanceUntilIdle()

                assertFalse(viewModel.state.value.isUploading)
                assertEquals(1, fakeRepository.uploadCount)
                assertEquals(
                    KycSelfieCameraEffect.SelfieSaved(
                        selfieKey = "kyc/user/selfie-123.jpg",
                        cachedDocumentType = KycIdDocumentType.PASSPORT
                    ),
                    awaitItem()
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

    private class FakeKycRepository : KycRepository {
        var shouldFailUpload: Boolean = false
        var lastUploadedDocType: KycPresignedDocumentType? = null
        var uploadCount: Int = 0
        var cachedSelfie: CachedKycSelfie? = null
        var cachedDocuments: CachedKycDocuments? = null

        override suspend fun getKycStatus(): Result<KycStatus> = error("unused")

        override suspend fun createPresignedUrl(
            documentType: KycPresignedDocumentType,
            contentType: String
        ): Result<KycPresignedUrl> = Result.success(
            KycPresignedUrl(
                uploadUrl = "https://s3.mock.uppertrading.dev/kyc-uploads/selfie-123.jpg",
                fileKey = "kyc/user/selfie-123.jpg",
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
            lastUploadedDocType = documentType
            uploadCount++
            return if (shouldFailUpload) {
                Result.failure(IllegalStateException("Upload failed"))
            } else {
                Result.success(Unit)
            }
        }

        override suspend fun submitDocuments(
            idDocumentType: KycIdDocumentType,
            idFrontKey: String,
            idBackKey: String?,
            selfieKey: String
        ): Result<Unit> = Result.success(Unit)

        override fun observeKycTier(): Flow<KycTier> = MutableStateFlow(KycTier.TIER_0_UNVERIFIED)

        override fun observeSavedSelfiePath(): Flow<String> = MutableStateFlow("")

        override suspend fun getCachedSelfie(): CachedKycSelfie? = cachedSelfie

        override suspend fun saveSubmittedDocumentMetadata(
            documentType: KycIdDocumentType,
            signature: String
        ) {}

        override suspend fun getCachedDocuments(): CachedKycDocuments? = cachedDocuments
    }
}
