package com.upper.trading.data.repository

import com.upper.trading.core.network.config.NetworkConfig
import com.upper.trading.data.local.datasource.KycLocalDataSource
import com.upper.trading.data.remote.datasource.KycRemoteDataSource
import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlRequestDto
import com.upper.trading.data.remote.dto.kyc.KycSubmissionRequestDto
import com.upper.trading.domain.model.CachedKycDocuments
import com.upper.trading.domain.model.CachedKycSelfie
import com.upper.trading.domain.model.KycDocumentStepStatus
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycOverallStatus
import com.upper.trading.domain.model.KycPhoneStepStatus
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.model.KycPresignedUrl
import com.upper.trading.domain.model.KycStatus
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.repository.KycRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KycRepositoryImpl @Inject constructor(
    private val remoteDataSource: KycRemoteDataSource,
    private val localDataSource: KycLocalDataSource
) : KycRepository {

    override suspend fun getKycStatus(): Result<KycStatus> = runCatching {
        val response = remoteDataSource.getMyKycStatus()
        val overallStatus = KycOverallStatus.fromRaw(response.overallStatus)
        val derivedTier = when (overallStatus) {
            KycOverallStatus.VERIFIED -> KycTier.TIER_2_VERIFIED
            KycOverallStatus.PROCESSING -> KycTier.TIER_1_PENDING
            KycOverallStatus.UNVERIFIED, KycOverallStatus.REJECTED -> KycTier.TIER_0_UNVERIFIED
        }
        localDataSource.setKycTier(derivedTier.name)
        KycStatus(
            overallStatus = overallStatus,
            phoneVerified = KycPhoneStepStatus.fromRaw(response.steps.phoneVerified),
            idDocumentStatus = KycDocumentStepStatus.fromRaw(response.steps.idDocumentStatus),
            selfieStatus = KycDocumentStepStatus.fromRaw(response.steps.selfieStatus),
            rejectionReason = response.rejectionReason
        )
    }

    override suspend fun createPresignedUrl(
        documentType: KycPresignedDocumentType,
        contentType: String
    ): Result<KycPresignedUrl> = runCatching {
        val response = remoteDataSource.createKycPresignedUrl(
            KycPresignedUrlRequestDto(
                documentType = documentType.name,
                contentType = contentType
            )
        )
        KycPresignedUrl(
            uploadUrl = response.uploadUrl,
            fileKey = response.fileKey,
            expiresInSeconds = response.expiresInSeconds
        )
    }

    override suspend fun uploadToPresignedUrl(
        uploadUrl: String,
        documentType: KycPresignedDocumentType,
        fileKey: String,
        imageBytes: ByteArray,
        contentType: String
    ): Result<Unit> = runCatching {
        if (!NetworkConfig.useLocalKycImageStorage) {
            remoteDataSource.uploadToPresignedUrl(
                uploadUrl = uploadUrl,
                body = imageBytes.toRequestBody(contentType.toMediaType())
            )
        }
        localDataSource.saveKycImage(
            documentType = documentType,
            fileKey = fileKey,
            bytes = imageBytes
        )
    }

    override suspend fun submitDocuments(
        idDocumentType: KycIdDocumentType,
        idFrontKey: String,
        idBackKey: String?,
        selfieKey: String
    ): Result<Unit> = runCatching {
        remoteDataSource.submitKycDocuments(
            KycSubmissionRequestDto(
                idDocumentType = idDocumentType.name,
                idFrontKey = idFrontKey,
                idBackKey = idBackKey,
                selfieKey = selfieKey
            )
        )
        localDataSource.setKycTier(KycTier.TIER_1_PENDING.name)
    }

    override fun observeKycTier(): Flow<KycTier> {
        return localDataSource.kycTier.map { KycTier.fromRaw(it) }
    }

    override fun observeSavedSelfiePath(): Flow<String> {
        return localDataSource.savedSelfiePath
    }

    override suspend fun getCachedSelfie(): CachedKycSelfie? {
        return localDataSource.getCachedSelfie()
    }

    override suspend fun saveSubmittedDocumentMetadata(
        documentType: KycIdDocumentType,
        signature: String
    ) {
        localDataSource.saveSubmittedDocumentMetadata(
            documentType = documentType,
            signature = signature
        )
    }

    override suspend fun getCachedDocuments(): CachedKycDocuments? {
        return localDataSource.getCachedDocuments()
    }
}
