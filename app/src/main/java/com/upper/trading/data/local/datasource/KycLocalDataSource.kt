package com.upper.trading.data.local.datasource

import com.upper.trading.domain.model.CachedKycDocuments
import com.upper.trading.domain.model.CachedKycSelfie
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import kotlinx.coroutines.flow.Flow

interface KycLocalDataSource {
    val kycTier: Flow<String>
    val savedSelfiePath: Flow<String>
    suspend fun setKycTier(kycTier: String)
    suspend fun saveKycImage(
        documentType: KycPresignedDocumentType,
        fileKey: String,
        bytes: ByteArray
    ): String
    suspend fun getCachedSelfie(): CachedKycSelfie?
    suspend fun saveSubmittedDocumentMetadata(
        documentType: KycIdDocumentType,
        signature: String
    )
    suspend fun getCachedDocuments(): CachedKycDocuments?
}
