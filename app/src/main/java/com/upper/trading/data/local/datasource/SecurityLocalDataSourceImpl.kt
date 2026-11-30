package com.upper.trading.data.local.datasource

import com.upper.trading.domain.storage.UserSessionDataStorage
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityLocalDataSourceImpl @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage
) : SecurityLocalDataSource {

    override val hasPasscode: Flow<Boolean> = userSessionDataStorage.hasPasscode

    override suspend fun setHasPasscode(hasPasscode: Boolean) {
        userSessionDataStorage.setHasPasscode(hasPasscode)
    }

    override suspend fun setBiometricEnabled(isEnabled: Boolean) {
        userSessionDataStorage.setBiometricEnabled(isEnabled)
    }

    override fun getDeviceId(): String = userSessionDataStorage.getDeviceId()
}
