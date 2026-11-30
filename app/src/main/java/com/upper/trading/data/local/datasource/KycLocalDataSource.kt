package com.upper.trading.data.local.datasource

import kotlinx.coroutines.flow.Flow

interface KycLocalDataSource {
    val kycTier: Flow<String>
    suspend fun setKycTier(kycTier: String)
}
