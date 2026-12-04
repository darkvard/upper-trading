package com.upper.trading.domain.usecase.kyc

import com.upper.trading.domain.model.CachedKycDocuments
import com.upper.trading.domain.model.CachedKycSelfie
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.model.KycPresignedUrl
import com.upper.trading.domain.model.KycStatus
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.repository.KycRepository
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubmitKycDocumentsUseCaseTest {

    @Test
    fun `uploads both sides and submits when National ID has no cache`() = runTest {
        val repo = FakeKycRepository()
        val useCase = SubmitKycDocumentsUseCase(repo, UploadKycImageUseCase(repo))

        val result = useCase(
            documentType = KycIdDocumentType.NATIONAL_ID,
            selfieKey = "selfie-key",
            frontBytes = byteArrayOf(1, 2),
            cachedFrontKey = null,
            backBytes = byteArrayOf(3, 4),
            cachedBackKey = null,
            previousSubmittedSignature = null
        ).getOrThrow()

        assertEquals(2, repo.uploadedTypes.size)
        assertEquals(KycPresignedDocumentType.ID_FRONT, repo.uploadedTypes[0])
        assertEquals(KycPresignedDocumentType.ID_BACK, repo.uploadedTypes[1])
        assertEquals(1, repo.submitCount)
        assertFalse(result.skippedRemoteSubmit)
        assertEquals("key-ID_FRONT", result.frontKey)
        assertEquals("key-ID_BACK", result.backKey)
    }

    @Test
    fun `skips upload and remote submit when snapshot signature already submitted`() = runTest {
        val repo = FakeKycRepository()
        val useCase = SubmitKycDocumentsUseCase(repo, UploadKycImageUseCase(repo))
        val signature = SubmitKycDocumentsUseCase.buildSignature(
            documentType = KycIdDocumentType.NATIONAL_ID,
            frontKey = "cached-front",
            backKey = "cached-back",
            selfieKey = "selfie-key"
        )

        val result = useCase(
            documentType = KycIdDocumentType.NATIONAL_ID,
            selfieKey = "selfie-key",
            frontBytes = byteArrayOf(1, 2),
            cachedFrontKey = "cached-front",
            backBytes = byteArrayOf(3, 4),
            cachedBackKey = "cached-back",
            previousSubmittedSignature = signature
        ).getOrThrow()

        assertTrue(repo.uploadedTypes.isEmpty())
        assertEquals(0, repo.submitCount)
        assertTrue(result.skippedRemoteSubmit)
    }

    @Test
    fun `uploads only retaken back side while keeping cached front key`() = runTest {
        val repo = FakeKycRepository()
        val useCase = SubmitKycDocumentsUseCase(repo, UploadKycImageUseCase(repo))
        val oldSignature = SubmitKycDocumentsUseCase.buildSignature(
            documentType = KycIdDocumentType.NATIONAL_ID,
            frontKey = "cached-front",
            backKey = "old-back",
            selfieKey = "selfie-key"
        )

        val result = useCase(
            documentType = KycIdDocumentType.NATIONAL_ID,
            selfieKey = "selfie-key",
            frontBytes = byteArrayOf(1, 2),
            cachedFrontKey = "cached-front",
            backBytes = byteArrayOf(9, 9),
            cachedBackKey = null,
            previousSubmittedSignature = oldSignature
        ).getOrThrow()

        assertEquals(listOf(KycPresignedDocumentType.ID_BACK), repo.uploadedTypes)
        assertEquals(1, repo.submitCount)
        assertFalse(result.skippedRemoteSubmit)
        assertEquals("cached-front", result.frontKey)
        assertEquals("key-ID_BACK", result.backKey)
    }

    @Test
    fun `passport uploads single front side only`() = runTest {
        val repo = FakeKycRepository()
        val useCase = SubmitKycDocumentsUseCase(repo, UploadKycImageUseCase(repo))

        val result = useCase(
            documentType = KycIdDocumentType.PASSPORT,
            selfieKey = "selfie-key",
            frontBytes = byteArrayOf(5, 6),
            cachedFrontKey = null,
            backBytes = null,
            cachedBackKey = null,
            previousSubmittedSignature = null
        ).getOrThrow()

        assertEquals(listOf(KycPresignedDocumentType.ID_FRONT), repo.uploadedTypes)
        assertEquals(1, repo.submitCount)
        assertNull(result.backKey)
    }

    private class FakeKycRepository : KycRepository {
        val uploadedTypes = mutableListOf<KycPresignedDocumentType>()
        var submitCount = 0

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
            uploadedTypes += documentType
            return Result.success(Unit)
        }

        override suspend fun submitDocuments(
            idDocumentType: KycIdDocumentType,
            idFrontKey: String,
            idBackKey: String?,
            selfieKey: String
        ): Result<Unit> {
            submitCount++
            return Result.success(Unit)
        }

        override fun observeKycTier(): Flow<KycTier> = MutableStateFlow(KycTier.TIER_0_UNVERIFIED)
        override fun observeSavedSelfiePath(): Flow<String> = MutableStateFlow("")
        override suspend fun getCachedSelfie(): CachedKycSelfie? = null
        override suspend fun saveSubmittedDocumentMetadata(documentType: KycIdDocumentType, signature: String) {}
        override suspend fun getCachedDocuments(): CachedKycDocuments? = null
    }
}
