package com.upper.trading.data.remote.dto.security

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PasscodeSetupRequestDto(
    @SerialName("passcode") val passcode: String
)

@Serializable
data class PasscodeChangeRequestDto(
    @SerialName("old_passcode") val oldPasscode: String,
    @SerialName("new_passcode") val newPasscode: String
)

@Serializable
data class PasscodeVerifyResponseDto(
    @SerialName("step_up_token") val stepUpToken: String,
    @SerialName("expires_in") val expiresIn: Int = 300
)

@Serializable
data class EnrollBiometricKeyRequestDto(
    @SerialName("device_id") val deviceId: String,
    @SerialName("public_key_pem") val publicKeyPem: String,
    @SerialName("passcode") val passcode: String
)

@Serializable
data class ActiveDeviceDto(
    @SerialName("device_id") val deviceId: String,
    @SerialName("device_name") val deviceName: String,
    @SerialName("ip_address") val ipAddress: String,
    @SerialName("last_active_at") val lastActiveAt: String,
    @SerialName("is_current") val isCurrent: Boolean
)
