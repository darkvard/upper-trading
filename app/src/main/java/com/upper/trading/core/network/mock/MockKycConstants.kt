package com.upper.trading.core.network.mock

/**
 * Constants used exclusively for Module 04 (eKYC Verification) mock responses.
 */
object MockKycConstants {
    const val PRESIGNED_EXPIRES_IN_SECONDS = 300
    const val MOCK_S3_UPLOAD_BASE_URL = "https://s3.mock.uppertrading.dev/kyc-uploads"

    const val CODE_INVALID_KYC_REQUEST = "INVALID_KYC_REQUEST"
    const val MSG_INVALID_KYC_REQUEST = "Missing required KYC document keys."
}
