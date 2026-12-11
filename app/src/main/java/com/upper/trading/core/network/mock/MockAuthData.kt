package com.upper.trading.core.network.mock

/**
 * Mock JSON payloads matching OpenAPI 3.0 Contract schemas.
 * Uses [MockAuthConstants] to avoid any hardcoded strings.
 */
object MockAuthData {

    private val DEFAULT_AUTH_PROFILE_JSON = MockProfileData.buildProfileJson()
    private val PROFILE_WITHOUT_LOGIN_CONTACT_JSON = MockProfileData.buildProfileJson(
        email = "",
        phoneNumber = ""
    )

    val OAUTH_SIGN_IN_SUCCESS_JSON: String = buildSignInResponse(
        userProfileJson = DEFAULT_AUTH_PROFILE_JSON,
        isPhoneVerified = true
    )

    val BIOMETRIC_SIGN_IN_SUCCESS_JSON: String = buildSignInResponse(
        userProfileJson = DEFAULT_AUTH_PROFILE_JSON,
        isPhoneVerified = true
    )

    val TOKEN_REFRESH_SUCCESS_JSON: String = buildSignInResponse(
        userProfileJson = DEFAULT_AUTH_PROFILE_JSON,
        isPhoneVerified = true
    )

    private val SIGN_IN_WITHOUT_LOGIN_CONTACT_SUCCESS_JSON: String = buildSignInResponse(
        userProfileJson = PROFILE_WITHOUT_LOGIN_CONTACT_JSON,
        isPhoneVerified = false
    )

    private val SIGN_UP_WITHOUT_LOGIN_CONTACT_SUCCESS_JSON: String = buildSignUpResponse(
        userProfileJson = PROFILE_WITHOUT_LOGIN_CONTACT_JSON
    )

    fun buildEmailOrPhoneSignInSuccessJson(loginType: String?, identifier: String?): String {
        val profile = buildLoginProfile(loginType, identifier)
            ?: return SIGN_IN_WITHOUT_LOGIN_CONTACT_SUCCESS_JSON
        return buildSignInResponse(
            userProfileJson = profile,
            isPhoneVerified = loginType.equals("PHONE", ignoreCase = true)
        )
    }

    fun buildEmailOrPhoneSignUpSuccessJson(loginType: String?, identifier: String?): String {
        val profile = buildLoginProfile(loginType, identifier)
            ?: return SIGN_UP_WITHOUT_LOGIN_CONTACT_SUCCESS_JSON
        return buildSignUpResponse(userProfileJson = profile)
    }

    private fun buildLoginProfile(loginType: String?, identifier: String?): String? {
        if (identifier.isNullOrBlank()) return null
        return when (loginType?.uppercase()) {
            "EMAIL" -> MockProfileData.buildProfileJson(email = identifier, phoneNumber = "")
            "PHONE" -> MockProfileData.buildProfileJson(email = "", phoneNumber = identifier)
            else -> null
        }
    }

    private fun buildSignInResponse(userProfileJson: String, isPhoneVerified: Boolean): String = """
        {
            "access_token": "${MockAuthConstants.SAMPLE_ACCESS_TOKEN}",
            "refresh_token": "${MockAuthConstants.SAMPLE_REFRESH_TOKEN}",
            "expires_in": 3600,
            "user": $userProfileJson,
            "account_completion_state": {
                "is_phone_verified": $isPhoneVerified,
                "has_passcode": false,
                "is_profile_completed": false,
                "is_address_completed": false,
                "kyc_tier": "TIER_0_UNVERIFIED"
            }
        }
    """.trimIndent()

    private fun buildSignUpResponse(userProfileJson: String): String = """
        {
            "access_token": "${MockAuthConstants.SAMPLE_PENDING_ACCESS_TOKEN}",
            "refresh_token": "${MockAuthConstants.SAMPLE_PENDING_REFRESH_TOKEN}",
            "expires_in": 3600,
            "user": $userProfileJson,
            "account_completion_state": {
                "is_phone_verified": false,
                "has_passcode": false,
                "is_profile_completed": false,
                "is_address_completed": false,
                "kyc_tier": "TIER_0_UNVERIFIED"
            }
        }
    """.trimIndent()

    val ERROR_CREDENTIALS_JSON: String = """
    {
        "code": "${MockAuthConstants.CODE_INVALID_CREDENTIALS}",
        "message": "${MockAuthConstants.MSG_INVALID_CREDENTIALS}",
        "trace_id": "trace-mock-401"
    }
    """.trimIndent()

    val ERROR_OTP_JSON: String = """
    {
        "code": "${MockAuthConstants.CODE_INVALID_OTP}",
        "message": "${MockAuthConstants.MSG_INVALID_OTP}",
        "trace_id": "trace-otp-400"
    }
    """.trimIndent()

    val OTP_VERIFY_SUCCESS_JSON: String = """
    {
        "verified": true,
        "action_token": "${MockAuthConstants.SAMPLE_ACTION_TOKEN}"
    }
    """.trimIndent()

    val BIOMETRIC_CHALLENGE_JSON: String = """
    {
        "challenge_nonce": "${MockAuthConstants.SAMPLE_BIOMETRIC_NONCE}",
        "expires_in_seconds": 60
    }
    """.trimIndent()
}
