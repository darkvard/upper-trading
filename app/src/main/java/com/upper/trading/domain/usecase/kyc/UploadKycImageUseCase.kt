package com.upper.trading.domain.usecase.kyc

import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.repository.KycRepository
import javax.inject.Inject

/**
 * Requests a presigned upload URL for a KYC image and uploads (or locally caches
 * when backend storage is disabled) the binary payload, returning the resulting fileKey.
 */
class UploadKycImageUseCase @Inject constructor(
    private val kycRepository: KycRepository
) {
    suspend operator fun invoke(
        documentType: KycPresignedDocumentType,
        imageBytes: ByteArray,
        contentType: String = DEFAULT_CONTENT_TYPE
    ): Result<String> {
        val presignedResult = kycRepository.createPresignedUrl(
            documentType = documentType,
            contentType = contentType
        )
        val presigned = presignedResult.getOrElse { return Result.failure(it) }

        return kycRepository.uploadToPresignedUrl(
            uploadUrl = presigned.uploadUrl,
            documentType = documentType,
            fileKey = presigned.fileKey,
            imageBytes = imageBytes,
            contentType = contentType
        ).map { presigned.fileKey }
    }

    private companion object {
        const val DEFAULT_CONTENT_TYPE = "image/jpeg"
    }
}
