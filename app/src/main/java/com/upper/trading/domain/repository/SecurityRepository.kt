package com.upper.trading.domain.repository

import com.upper.trading.domain.model.ActiveDevice
import com.upper.trading.domain.model.PasscodeVerifyResult
import kotlinx.coroutines.flow.Flow

interface SecurityRepository {
    suspend fun createPasscode(passcode: String): Result<Unit>

    suspend fun changePasscode(oldPasscode: String, newPasscode: String): Result<Unit>

    suspend fun verifyPasscode(passcode: String): Result<PasscodeVerifyResult>

    suspend fun enrollBiometricKey(publicKeyPem: String, passcode: String): Result<Unit>

    suspend fun getActiveDevices(): Result<List<ActiveDevice>>

    fun observeHasPasscode(): Flow<Boolean>
}
