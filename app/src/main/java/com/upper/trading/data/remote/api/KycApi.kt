package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlRequestDto
import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlResponseDto
import com.upper.trading.data.remote.dto.kyc.KycSubmissionRequestDto
import com.upper.trading.data.remote.dto.kyc.KycVerificationStatusResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface KycApi {

    @GET("users/me/kyc/status")
    suspend fun getMyKycStatus(): KycVerificationStatusResponseDto

    @POST("users/me/kyc/presigned-url")
    suspend fun createKycPresignedUrl(@Body request: KycPresignedUrlRequestDto): KycPresignedUrlResponseDto

    @POST("users/me/kyc/submissions")
    suspend fun submitKycDocuments(@Body request: KycSubmissionRequestDto): Response<Unit>
}
