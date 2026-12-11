package com.upper.trading.data.remote.dto.profile

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import com.upper.trading.domain.model.OtpChannel

@Serializable
data class UserProfileResponseDto(
    @SerialName("user_id") val userId: String,
    @SerialName("email") val email: String? = null,
    @SerialName("phone_number") val phoneNumber: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("username") val username: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("date_of_birth") val dateOfBirth: String? = null,
    @SerialName("address") val address: UserAddressDto? = null,
    @SerialName("security") val security: UserSecurityFlagsDto? = null,
    @SerialName("kyc_tier") val kycTier: String = "TIER_0_UNVERIFIED",
    @SerialName("created_at") val createdAt: String? = null,
    @Transient val verifiedContactChannel: OtpChannel? = null
)

@Serializable
data class UserAddressDto(
    @SerialName("address_line") val addressLine: String,
    @SerialName("city") val city: String,
    @SerialName("postcode") val postcode: String,
    @SerialName("country_code") val countryCode: String
)

@Serializable
data class UserSecurityFlagsDto(
    @SerialName("has_passcode") val hasPasscode: Boolean = false,
    @SerialName("biometric_enabled") val biometricEnabled: Boolean = false,
    @SerialName("two_factor_enabled") val twoFactorEnabled: Boolean = false
)

@Serializable
data class UpdateUserProfileRequestDto(
    @SerialName("email") val email: String? = null,
    @SerialName("phone_number") val phoneNumber: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("username") val username: String? = null,
    @SerialName("date_of_birth") val dateOfBirth: String? = null
)

@Serializable
data class UpdateUserAddressRequestDto(
    @SerialName("address_line") val addressLine: String,
    @SerialName("city") val city: String,
    @SerialName("postcode") val postcode: String,
    @SerialName("country_code") val countryCode: String
)
