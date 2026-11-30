package com.upper.trading.data.repository

import com.upper.trading.data.local.datasource.SecurityLocalDataSource
import com.upper.trading.data.remote.datasource.SecurityRemoteDataSource
import com.upper.trading.data.remote.dto.security.EnrollBiometricKeyRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeChangeRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeSetupRequestDto
import com.upper.trading.domain.model.ActiveDevice
import com.upper.trading.domain.model.PasscodeVerifyResult
import com.upper.trading.domain.repository.SecurityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityRepositoryImpl @Inject constructor(
    private val remoteDataSource: SecurityRemoteDataSource,
    private val localDataSource: SecurityLocalDataSource
) : SecurityRepository {

    override suspend fun createPasscode(passcode: String): Result<Unit> = runCatching {
        remoteDataSource.createPasscode(PasscodeSetupRequestDto(passcode))
        localDataSource.setHasPasscode(true)
    }

    override suspend fun changePasscode(oldPasscode: String, newPasscode: String): Result<Unit> = runCatching {
        remoteDataSource.changePasscode(PasscodeChangeRequestDto(oldPasscode, newPasscode))
    }

    override suspend fun verifyPasscode(passcode: String): Result<PasscodeVerifyResult> = runCatching {
        val response = remoteDataSource.verifyPasscode(PasscodeSetupRequestDto(passcode))
        PasscodeVerifyResult(
            stepUpToken = response.stepUpToken,
            expiresIn = response.expiresIn
        )
    }

    override suspend fun enrollBiometricKey(publicKeyPem: String, passcode: String): Result<Unit> = runCatching {
        remoteDataSource.enrollBiometricKey(
            EnrollBiometricKeyRequestDto(
                deviceId = localDataSource.getDeviceId(),
                publicKeyPem = publicKeyPem,
                passcode = passcode
            )
        )
        localDataSource.setBiometricEnabled(true)
    }

    override suspend fun getActiveDevices(): Result<List<ActiveDevice>> = runCatching {
        remoteDataSource.listActiveDevices().map { dto ->
            ActiveDevice(
                deviceId = dto.deviceId,
                deviceName = dto.deviceName,
                ipAddress = dto.ipAddress,
                lastActiveAt = dto.lastActiveAt,
                isCurrent = dto.isCurrent
            )
        }
    }

    override fun observeHasPasscode(): Flow<Boolean> = localDataSource.hasPasscode
}
