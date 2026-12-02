package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlRequestDto
import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlResponseDto
import com.upper.trading.data.remote.dto.kyc.KycSubmissionRequestDto
import com.upper.trading.data.remote.dto.kyc.KycVerificationStatusResponseDto
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Url

interface KycApi {

    @GET("users/me/kyc/status")
    suspend fun getMyKycStatus(): KycVerificationStatusResponseDto

    @POST("users/me/kyc/presigned-url")
    suspend fun createKycPresignedUrl(@Body request: KycPresignedUrlRequestDto): KycPresignedUrlResponseDto

    @PUT
    suspend fun uploadToPresignedUrl(
        @Url uploadUrl: String,
        @Body body: RequestBody
    ): Response<Unit>

    @POST("users/me/kyc/submissions")
    suspend fun submitKycDocuments(@Body request: KycSubmissionRequestDto): Response<Unit>
}
