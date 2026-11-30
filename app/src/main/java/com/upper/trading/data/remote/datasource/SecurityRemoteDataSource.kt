package com.upper.trading.data.remote.datasource

import com.upper.trading.data.remote.dto.security.ActiveDeviceDto
import com.upper.trading.data.remote.dto.security.EnrollBiometricKeyRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeChangeRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeSetupRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeVerifyResponseDto

interface SecurityRemoteDataSource {
    suspend fun createPasscode(request: PasscodeSetupRequestDto)
    suspend fun changePasscode(request: PasscodeChangeRequestDto)
    suspend fun verifyPasscode(request: PasscodeSetupRequestDto): PasscodeVerifyResponseDto
    suspend fun enrollBiometricKey(request: EnrollBiometricKeyRequestDto)
    suspend fun listActiveDevices(): List<ActiveDeviceDto>
}
