package com.upper.trading.domain.repository

import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.model.KycPresignedUrl
import com.upper.trading.domain.model.KycStatus
import com.upper.trading.domain.model.KycTier
import kotlinx.coroutines.flow.Flow

interface KycRepository {
    suspend fun getKycStatus(): Result<KycStatus>

    suspend fun createPresignedUrl(
        documentType: KycPresignedDocumentType,
        contentType: String = "image/jpeg"
    ): Result<KycPresignedUrl>

    suspend fun submitDocuments(
        idDocumentType: KycIdDocumentType,
        idFrontKey: String,
        idBackKey: String? = null,
        selfieKey: String
    ): Result<Unit>

    fun observeKycTier(): Flow<KycTier>
}
