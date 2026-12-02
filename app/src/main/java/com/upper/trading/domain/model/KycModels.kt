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

data class CachedKycSelfie(
    val fileKey: String,
    val localPath: String,
    val bytes: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CachedKycSelfie) return false
        return fileKey == other.fileKey &&
            localPath == other.localPath &&
            bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = fileKey.hashCode()
        result = 31 * result + localPath.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}
