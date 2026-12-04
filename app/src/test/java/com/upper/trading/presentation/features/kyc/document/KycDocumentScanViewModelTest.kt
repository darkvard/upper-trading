package com.upper.trading.presentation.features.kyc.document

import app.cash.turbine.test
import com.upper.trading.domain.model.CachedKycDocuments
import com.upper.trading.domain.model.CachedKycSelfie
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.model.KycPresignedUrl
import com.upper.trading.domain.model.KycStatus
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.repository.KycRepository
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KycDocumentScanViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeKycRepository
    private lateinit var viewModel: KycDocumentScanViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeKycRepository()
        viewModel = KycDocumentScanViewModel(kycRepository = fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cached documents trigger RedirectToCachedPreview when bypassCacheRedirect is false`() =
        runTest {
            fakeRepository.cachedDocuments = CachedKycDocuments(
                documentType = KycIdDocumentType.PASSPORT,
                frontKey = "cached-front",
                frontBytes = byteArrayOf(1, 2),
                backKey = null,
                backBytes = null,
                submittedSignature = "sig"
            )

            viewModel.effect.test {
                viewModel.onIntent(KycDocumentScanIntent.Initialize(bypassCacheRedirect = false))
                advanceUntilIdle()
                assertEquals(
                    KycDocumentScanEffect.RedirectToCachedPreview(KycIdDocumentType.PASSPORT),
                    awaitItem()
                )
            }
            assertTrue(viewModel.state.value.isCheckingCache)
            assertEquals(KycIdDocumentType.PASSPORT, viewModel.state.value.selectedDocumentType)
        }

    @Test
    fun `bypassCacheRedirect shows selector preselected with cached document type`() = runTest {
        fakeRepository.cachedDocuments = CachedKycDocuments(
            documentType = KycIdDocumentType.DRIVER_LICENSE,
            frontKey = "cached-front",
            frontBytes = byteArrayOf(1, 2),
            backKey = "cached-back",
            backBytes = byteArrayOf(3, 4),
            submittedSignature = "sig"
        )

        viewModel.effect.test {
            viewModel.onIntent(KycDocumentScanIntent.Initialize(bypassCacheRedirect = true))
            advanceUntilIdle()
            expectNoEvents()
        }
        assertFalse(viewModel.state.value.isCheckingCache)
        assertEquals(KycIdDocumentType.DRIVER_LICENSE, viewModel.state.value.selectedDocumentType)
    }

    @Test
    fun `no cached documents shows selector and StartScan navigates to selected type`() =
        runTest {
            viewModel.onIntent(KycDocumentScanIntent.Initialize(bypassCacheRedirect = false))
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isCheckingCache)
            viewModel.onIntent(
                KycDocumentScanIntent.SelectDocumentType(KycIdDocumentType.DRIVER_LICENSE)
            )

            viewModel.effect.test {
                viewModel.onIntent(KycDocumentScanIntent.StartScanClick)
                assertEquals(KycDocumentScanEffect.RequestCameraPermission, awaitItem())
                viewModel.onIntent(KycDocumentScanIntent.CameraPermissionGranted)
                assertEquals(
                    KycDocumentScanEffect.NavigateToDocumentCamera(KycIdDocumentType.DRIVER_LICENSE),
                    awaitItem()
                )
            }
        }

    private class FakeKycRepository : KycRepository {
        var cachedDocuments: CachedKycDocuments? = null

        override suspend fun getKycStatus(): Result<KycStatus> = error("unused")

        override suspend fun createPresignedUrl(
            documentType: KycPresignedDocumentType,
            contentType: String
        ): Result<KycPresignedUrl> = error("unused")

        override suspend fun uploadToPresignedUrl(
            uploadUrl: String,
            documentType: KycPresignedDocumentType,
            fileKey: String,
            imageBytes: ByteArray,
            contentType: String
        ): Result<Unit> = error("unused")

        override suspend fun submitDocuments(
            idDocumentType: KycIdDocumentType,
            idFrontKey: String,
            idBackKey: String?,
            selfieKey: String
        ): Result<Unit> = error("unused")

        override fun observeKycTier(): Flow<KycTier> = MutableStateFlow(KycTier.TIER_0_UNVERIFIED)
        override fun observeSavedSelfiePath(): Flow<String> = MutableStateFlow("")
        override suspend fun getCachedSelfie(): CachedKycSelfie? = null
        override suspend fun saveSubmittedDocumentMetadata(
            documentType: KycIdDocumentType,
            signature: String
        ) = Unit

        override suspend fun getCachedDocuments(): CachedKycDocuments? = cachedDocuments
    }
}
