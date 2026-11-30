package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.SecurityApi
import com.upper.trading.data.remote.dto.security.ActiveDeviceDto
import com.upper.trading.data.remote.dto.security.EnrollBiometricKeyRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeChangeRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeSetupRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeVerifyResponseDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityRemoteDataSourceImpl @Inject constructor(
    private val securityApi: SecurityApi,
    private val json: Json
) : SecurityRemoteDataSource {

    override suspend fun createPasscode(request: PasscodeSetupRequestDto): Unit = safeApiCall(json) {
        val res = securityApi.createPasscode(request)
        if (!res.isSuccessful) throw HttpException(res)
    }

    override suspend fun changePasscode(request: PasscodeChangeRequestDto): Unit = safeApiCall(json) {
        val res = securityApi.changePasscode(request)
        if (!res.isSuccessful) throw HttpException(res)
    }

    override suspend fun verifyPasscode(request: PasscodeSetupRequestDto): PasscodeVerifyResponseDto = safeApiCall(json) {
        securityApi.verifyPasscode(request)
    }

    override suspend fun enrollBiometricKey(request: EnrollBiometricKeyRequestDto): Unit = safeApiCall(json) {
        val res = securityApi.enrollBiometricKey(request)
        if (!res.isSuccessful) throw HttpException(res)
    }

    override suspend fun listActiveDevices(): List<ActiveDeviceDto> = safeApiCall(json) {
        securityApi.listActiveDevices()
    }
}
