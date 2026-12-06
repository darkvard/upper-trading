package com.upper.trading.domain.model

import kotlinx.serialization.Serializable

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

@Serializable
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

data class CachedKycDocuments(
    val documentType: KycIdDocumentType,
    val frontKey: String?,
    val frontBytes: ByteArray?,
    val backKey: String?,
    val backBytes: ByteArray?,
    val submittedSignature: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CachedKycDocuments) return false
        return documentType == other.documentType &&
            frontKey == other.frontKey &&
            frontBytes.contentEquals(other.frontBytes) &&
            backKey == other.backKey &&
            backBytes.contentEquals(other.backBytes) &&
            submittedSignature == other.submittedSignature
    }

    override fun hashCode(): Int {
        var result = documentType.hashCode()
        result = 31 * result + (frontKey?.hashCode() ?: 0)
        result = 31 * result + (frontBytes?.contentHashCode() ?: 0)
        result = 31 * result + (backKey?.hashCode() ?: 0)
        result = 31 * result + (backBytes?.contentHashCode() ?: 0)
        result = 31 * result + submittedSignature.hashCode()
        return result
    }
}
