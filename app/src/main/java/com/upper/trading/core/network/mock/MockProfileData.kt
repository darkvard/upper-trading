package com.upper.trading.core.network.mock

/**
 * Mock JSON payloads for Module 02 (User Profile) matching OpenAPI 3.0.3 contract.
 */
object MockProfileData {

    fun buildProfileJson(
        email: String = MockProfileConstants.DEFAULT_EMAIL,
        phoneNumber: String = MockProfileConstants.DEFAULT_PHONE_NUMBER,
        fullName: String = MockProfileConstants.DEFAULT_FULL_NAME,
        username: String = MockProfileConstants.DEFAULT_USERNAME,
        dateOfBirth: String = MockProfileConstants.DEFAULT_DATE_OF_BIRTH,
        addressLine: String = MockProfileConstants.DEFAULT_ADDRESS_LINE,
        city: String = MockProfileConstants.DEFAULT_CITY,
        postcode: String = MockProfileConstants.DEFAULT_POSTCODE,
        countryCode: String = MockProfileConstants.DEFAULT_COUNTRY_CODE,
        hasPasscode: Boolean = false,
        biometricEnabled: Boolean = false,
        kycTier: String = "TIER_0_UNVERIFIED"
    ): String = """
    {
        "user_id": "${MockProfileConstants.DEFAULT_USER_ID}",
        "email": "$email",
        "phone_number": "$phoneNumber",
        "full_name": "$fullName",
        "username": "$username",
        "avatar_url": "${MockProfileConstants.DEFAULT_AVATAR_URL}",
        "date_of_birth": "$dateOfBirth",
        "address": {
            "address_line": "$addressLine",
            "city": "$city",
            "postcode": "$postcode",
            "country_code": "$countryCode"
        },
        "security": {
            "has_passcode": $hasPasscode,
            "biometric_enabled": $biometricEnabled,
            "two_factor_enabled": false
        },
        "kyc_tier": "$kycTier",
        "created_at": "${MockProfileConstants.DEFAULT_CREATED_AT}"
    }
    """.trimIndent()

    val ERROR_VALIDATION_JSON: String = """
    {
        "code": "${MockProfileConstants.CODE_VALIDATION_ERROR}",
        "message": "${MockProfileConstants.MSG_VALIDATION_ERROR}",
        "trace_id": "trace-profile-400"
    }
    """.trimIndent()
}
