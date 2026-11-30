package com.upper.trading.data.remote.dto.kyc

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KycVerificationStatusResponseDto(
    @SerialName("overall_status") val overallStatus: String,
    @SerialName("steps") val steps: KycStepsDto,
    @SerialName("rejection_reason") val rejectionReason: String? = null
)

@Serializable
data class KycStepsDto(
    @SerialName("phone_verified") val phoneVerified: String,
    @SerialName("id_document_status") val idDocumentStatus: String,
    @SerialName("selfie_status") val selfieStatus: String
)

@Serializable
data class KycPresignedUrlRequestDto(
    @SerialName("document_type") val documentType: String,
    @SerialName("content_type") val contentType: String
)

@Serializable
data class KycPresignedUrlResponseDto(
    @SerialName("upload_url") val uploadUrl: String,
    @SerialName("file_key") val fileKey: String,
    @SerialName("expires_in_seconds") val expiresInSeconds: Int = 300
)

@Serializable
data class KycSubmissionRequestDto(
    @SerialName("id_document_type") val idDocumentType: String,
    @SerialName("id_front_key") val idFrontKey: String,
    @SerialName("id_back_key") val idBackKey: String? = null,
    @SerialName("selfie_key") val selfieKey: String
)
