package com.upper.trading.data.local.datasource

import com.upper.trading.domain.storage.UserSessionDataStorage
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KycLocalDataSourceImpl @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage
) : KycLocalDataSource {

    override val kycTier: Flow<String> = userSessionDataStorage.kycTier

    override suspend fun setKycTier(kycTier: String) {
        userSessionDataStorage.setKycTier(kycTier)
    }
}
