package com.upper.trading.data.local.datasource

import kotlinx.coroutines.flow.Flow

interface SecurityLocalDataSource {
    val hasPasscode: Flow<Boolean>
    suspend fun setHasPasscode(hasPasscode: Boolean)
    suspend fun setBiometricEnabled(isEnabled: Boolean)
    fun getDeviceId(): String
}
