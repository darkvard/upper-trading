package com.upper.trading.domain.model

enum class KycOverallStatus {
    UNVERIFIED,
    PROCESSING,
    VERIFIED,
    REJECTED;

    companion object {
        fun fromRaw(value: String?): KycOverallStatus =
            entries.firstOrNull { it.name == value } ?: UNVERIFIED
    }
}

enum class KycPhoneStepStatus {
    PENDING,
    COMPLETED,
    FAILED;

    companion object {
        fun fromRaw(value: String?): KycPhoneStepStatus =
            entries.firstOrNull { it.name == value } ?: PENDING
    }
}

enum class KycDocumentStepStatus {
    NOT_UPLOADED,
    PROCESSING,
    VERIFIED,
    REJECTED;

    companion object {
        fun fromRaw(value: String?): KycDocumentStepStatus =
            entries.firstOrNull { it.name == value } ?: NOT_UPLOADED
    }
}

enum class KycPresignedDocumentType {
    ID_FRONT,
    ID_BACK,
    SELFIE
}

enum class KycIdDocumentType {
    NATIONAL_ID,
    PASSPORT,
    DRIVER_LICENSE
}

data class KycStatus(
    val overallStatus: KycOverallStatus,
    val phoneVerified: KycPhoneStepStatus,
    val idDocumentStatus: KycDocumentStepStatus,
    val selfieStatus: KycDocumentStepStatus,
    val rejectionReason: String? = null
)

data class KycPresignedUrl(
    val uploadUrl: String,
    val fileKey: String,
    val expiresInSeconds: Int
)
