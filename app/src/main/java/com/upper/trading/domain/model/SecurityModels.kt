package com.upper.trading.domain.model

data class PasscodeVerifyResult(
    val stepUpToken: String,
    val expiresIn: Int
)

data class ActiveDevice(
    val deviceId: String,
    val deviceName: String,
    val ipAddress: String,
    val lastActiveAt: String,
    val isCurrent: Boolean
)
