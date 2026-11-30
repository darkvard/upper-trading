package com.upper.trading.core.network.mock

/**
 * Mock JSON payloads for Module 04 (eKYC Verification) matching OpenAPI 3.0.3 contract.
 */
object MockKycData {

    fun buildStatusJson(
        overallStatus: String = "UNVERIFIED",
        phoneVerified: String = "COMPLETED",
        idDocumentStatus: String = "NOT_UPLOADED",
        selfieStatus: String = "NOT_UPLOADED",
        rejectionReason: String? = null
    ): String {
        val reasonJson = if (rejectionReason != null) "\"$rejectionReason\"" else "null"
        return """
        {
            "overall_status": "$overallStatus",
            "steps": {
                "phone_verified": "$phoneVerified",
                "id_document_status": "$idDocumentStatus",
                "selfie_status": "$selfieStatus"
            },
            "rejection_reason": $reasonJson
        }
        """.trimIndent()
    }

    fun buildPresignedUrlJson(documentType: String): String {
        val normalized = documentType.lowercase()
        val fileKey = "kyc/mock-user/$normalized-${System.currentTimeMillis()}.jpg"
        return """
        {
            "upload_url": "${MockKycConstants.MOCK_S3_UPLOAD_BASE_URL}/$fileKey?signature=mock_sig",
            "file_key": "$fileKey",
            "expires_in_seconds": ${MockKycConstants.PRESIGNED_EXPIRES_IN_SECONDS}
        }
        """.trimIndent()
    }

    val ERROR_INVALID_KYC_JSON: String = """
    {
        "code": "${MockKycConstants.CODE_INVALID_KYC_REQUEST}",
        "message": "${MockKycConstants.MSG_INVALID_KYC_REQUEST}",
        "trace_id": "trace-kyc-400"
    }
    """.trimIndent()
}
