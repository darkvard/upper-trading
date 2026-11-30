package com.upper.trading.domain.model

data class UserProfile(
    val userId: String,
    val email: String?,
    val phoneNumber: String?,
    val fullName: String?,
    val username: String?,
    val avatarUrl: String?,
    val dateOfBirth: String?,
    val address: UserAddress?,
    val security: UserSecurityFlags,
    val kycTier: KycTier,
    val createdAt: String?
)

data class UserAddress(
    val addressLine: String,
    val city: String,
    val postcode: String,
    val countryCode: String
)

data class UserSecurityFlags(
    val hasPasscode: Boolean = false,
    val biometricEnabled: Boolean = false,
    val twoFactorEnabled: Boolean = false
)

data class UpdateProfileParams(
    val email: String? = null,
    val phoneNumber: String? = null,
    val fullName: String? = null,
    val username: String? = null,
    val dateOfBirth: String? = null
)

enum class KycTier {
    TIER_0_UNVERIFIED,
    TIER_1_PENDING,
    TIER_2_VERIFIED;

    companion object {
        fun fromRaw(value: String?): KycTier =
            entries.firstOrNull { it.name == value } ?: TIER_0_UNVERIFIED
    }
}
