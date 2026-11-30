package com.upper.trading.data.local.datasource

import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import com.upper.trading.domain.storage.UserSessionDataStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileLocalDataSourceImpl @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage,
    private val json: Json
) : ProfileLocalDataSource {

    override val cachedProfile: Flow<UserProfileResponseDto?> =
        userSessionDataStorage.cachedProfileJson.map { raw ->
            if (raw.isBlank()) null
            else runCatching { json.decodeFromString<UserProfileResponseDto>(raw) }.getOrNull()
        }

    override suspend fun saveProfile(profile: UserProfileResponseDto) {
        userSessionDataStorage.setCachedProfileJson(json.encodeToString(profile))
        userSessionDataStorage.setKycTier(profile.kycTier)
        profile.security?.let {
            userSessionDataStorage.setHasPasscode(it.hasPasscode)
            userSessionDataStorage.setBiometricEnabled(it.biometricEnabled)
        }
    }
}
