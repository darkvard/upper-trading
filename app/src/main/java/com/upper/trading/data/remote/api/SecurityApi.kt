package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.security.ActiveDeviceDto
import com.upper.trading.data.remote.dto.security.EnrollBiometricKeyRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeChangeRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeSetupRequestDto
import com.upper.trading.data.remote.dto.security.PasscodeVerifyResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface SecurityApi {

    @POST("users/me/security/passcode")
    suspend fun createPasscode(@Body request: PasscodeSetupRequestDto): Response<Unit>

    @PUT("users/me/security/passcode")
    suspend fun changePasscode(@Body request: PasscodeChangeRequestDto): Response<Unit>

    @POST("users/me/security/passcode/verify")
    suspend fun verifyPasscode(@Body request: PasscodeSetupRequestDto): PasscodeVerifyResponseDto

    @POST("users/me/security/biometric-key")
    suspend fun enrollBiometricKey(@Body request: EnrollBiometricKeyRequestDto): Response<Unit>

    @GET("users/me/devices")
    suspend fun listActiveDevices(): List<ActiveDeviceDto>
}
