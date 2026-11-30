package com.upper.trading.core.network.mock

/**
 * Mock JSON payloads for Module 02 (User Profile) matching OpenAPI 3.0.3 contract.
 */
object MockProfileData {

    fun buildProfileJson(
        email: String = MockProfileConstants.DEFAULT_EMAIL,
        phoneNumber: String = MockProfileConstants.DEFAULT_PHONE_NUMBER,
        fullName: String? = null,
        username: String? = null,
        dateOfBirth: String? = null,
        addressLine: String? = null,
        city: String? = null,
        postcode: String? = null,
        countryCode: String? = null,
        hasPasscode: Boolean = false,
        biometricEnabled: Boolean = false,
        kycTier: String = "TIER_0_UNVERIFIED"
    ): String {
        val fullNameJson = fullName?.let { "\"$it\"" } ?: "null"
        val usernameJson = username?.let { "\"$it\"" } ?: "null"
        val dobJson = dateOfBirth?.let { "\"$it\"" } ?: "null"
        val addressJson = if (
            addressLine != null && city != null && postcode != null && countryCode != null
        ) {
            """
            {
                "address_line": "$addressLine",
                "city": "$city",
                "postcode": "$postcode",
                "country_code": "$countryCode"
            }
            """.trimIndent()
        } else {
            "null"
        }

        return """
        {
            "user_id": "${MockProfileConstants.DEFAULT_USER_ID}",
            "email": "$email",
            "phone_number": "$phoneNumber",
            "full_name": $fullNameJson,
            "username": $usernameJson,
            "avatar_url": "${MockProfileConstants.DEFAULT_AVATAR_URL}",
            "date_of_birth": $dobJson,
            "address": $addressJson,
            "security": {
                "has_passcode": $hasPasscode,
                "biometric_enabled": $biometricEnabled,
                "two_factor_enabled": false
            },
            "kyc_tier": "$kycTier",
            "created_at": "${MockProfileConstants.DEFAULT_CREATED_AT}"
        }
        """.trimIndent()
    }

    val ERROR_VALIDATION_JSON: String = """
    {
        "code": "${MockProfileConstants.CODE_VALIDATION_ERROR}",
        "message": "${MockProfileConstants.MSG_VALIDATION_ERROR}",
        "trace_id": "trace-profile-400"
    }
    """.trimIndent()
}
