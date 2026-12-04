package com.upper.trading.domain.usecase.kyc

import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.repository.KycRepository
import javax.inject.Inject

data class SubmitKycDocumentsOutput(
    val frontKey: String,
    val backKey: String?,
    val signature: String,
    val skippedRemoteSubmit: Boolean
)

/**
 * Smartly uploads only missing/changed document sides and submits KYC documents to backend.
 * Skips remote upload and submission when the snapshot signature already matches a prior submission.
 */
class SubmitKycDocumentsUseCase @Inject constructor(
    private val kycRepository: KycRepository,
    private val uploadKycImageUseCase: UploadKycImageUseCase
) {
    suspend operator fun invoke(
        documentType: KycIdDocumentType,
        selfieKey: String,
        frontBytes: ByteArray,
        cachedFrontKey: String?,
        backBytes: ByteArray?,
        cachedBackKey: String?,
        previousSubmittedSignature: String?
    ): Result<SubmitKycDocumentsOutput> {
        val resolvedSelfieKey = selfieKey.ifBlank {
            kycRepository.getCachedSelfie()?.fileKey.orEmpty()
        }
        if (resolvedSelfieKey.isBlank()) {
            return Result.failure(IllegalStateException("Missing selfie key for KYC submission"))
        }

        val requiresBackSide = documentType != KycIdDocumentType.PASSPORT
        if (requiresBackSide && backBytes == null) {
            return Result.failure(IllegalStateException("Back side image is required for $documentType"))
        }

        val resolvedFrontKey = cachedFrontKey ?: uploadKycImageUseCase(
            documentType = KycPresignedDocumentType.ID_FRONT,
            imageBytes = frontBytes
        ).getOrElse { return Result.failure(it) }

        val resolvedBackKey = if (requiresBackSide) {
            cachedBackKey ?: uploadKycImageUseCase(
                documentType = KycPresignedDocumentType.ID_BACK,
                imageBytes = requireNotNull(backBytes)
            ).getOrElse { return Result.failure(it) }
        } else {
            null
        }

        val currentSignature = buildSignature(
            documentType = documentType,
            frontKey = resolvedFrontKey,
            backKey = resolvedBackKey,
            selfieKey = resolvedSelfieKey
        )

        if (!previousSubmittedSignature.isNullOrBlank() &&
            currentSignature == previousSubmittedSignature
        ) {
            return Result.success(
                SubmitKycDocumentsOutput(
                    frontKey = resolvedFrontKey,
                    backKey = resolvedBackKey,
                    signature = currentSignature,
                    skippedRemoteSubmit = true
                )
            )
        }

        return kycRepository.submitDocuments(
            idDocumentType = documentType,
            idFrontKey = resolvedFrontKey,
            idBackKey = resolvedBackKey,
            selfieKey = resolvedSelfieKey
        ).map {
            kycRepository.saveSubmittedDocumentMetadata(
                documentType = documentType,
                signature = currentSignature
            )
            SubmitKycDocumentsOutput(
                frontKey = resolvedFrontKey,
                backKey = resolvedBackKey,
                signature = currentSignature,
                skippedRemoteSubmit = false
            )
        }
    }

    companion object {
        fun buildSignature(
            documentType: KycIdDocumentType,
            frontKey: String,
            backKey: String?,
            selfieKey: String
        ): String = "${documentType.name}|$frontKey|${backKey.orEmpty()}|$selfieKey"
    }
}
