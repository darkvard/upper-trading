package com.upper.trading.data.remote.datasource

import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlRequestDto
import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlResponseDto
import com.upper.trading.data.remote.dto.kyc.KycSubmissionRequestDto
import com.upper.trading.data.remote.dto.kyc.KycVerificationStatusResponseDto

interface KycRemoteDataSource {
    suspend fun getMyKycStatus(): KycVerificationStatusResponseDto

    suspend fun createKycPresignedUrl(request: KycPresignedUrlRequestDto): KycPresignedUrlResponseDto

    suspend fun submitKycDocuments(request: KycSubmissionRequestDto)
}
