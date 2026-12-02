package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.KycApi
import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlRequestDto
import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlResponseDto
import com.upper.trading.data.remote.dto.kyc.KycSubmissionRequestDto
import com.upper.trading.data.remote.dto.kyc.KycVerificationStatusResponseDto
import kotlinx.serialization.json.Json
import okhttp3.RequestBody
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KycRemoteDataSourceImpl @Inject constructor(
    private val kycApi: KycApi,
    private val json: Json
) : KycRemoteDataSource {

    override suspend fun getMyKycStatus(): KycVerificationStatusResponseDto = safeApiCall(json) {
        kycApi.getMyKycStatus()
    }

    override suspend fun createKycPresignedUrl(request: KycPresignedUrlRequestDto): KycPresignedUrlResponseDto = safeApiCall(json) {
        kycApi.createKycPresignedUrl(request)
    }

    override suspend fun uploadToPresignedUrl(uploadUrl: String, body: RequestBody): Unit = safeApiCall(json) {
        val res = kycApi.uploadToPresignedUrl(uploadUrl, body)
        if (!res.isSuccessful) throw HttpException(res)
    }

    override suspend fun submitKycDocuments(request: KycSubmissionRequestDto): Unit = safeApiCall(json) {
        val res = kycApi.submitKycDocuments(request)
        if (!res.isSuccessful) throw HttpException(res)
    }
}
