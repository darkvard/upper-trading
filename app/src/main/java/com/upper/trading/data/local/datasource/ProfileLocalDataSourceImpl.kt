package com.upper.trading.data.local.datasource

import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import com.upper.trading.di.qualifier.ApplicationScope
import com.upper.trading.domain.storage.UserSessionDataStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileLocalDataSourceImpl @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage,
    private val json: Json,
    @param:ApplicationScope private val appScope: CoroutineScope
) : ProfileLocalDataSource {

    @Volatile
    private var latestProfile: UserProfileResponseDto? = null

    private val profileStateFlow: StateFlow<UserProfileResponseDto?> =
        userSessionDataStorage.cachedProfileJson
            .map { raw ->
                if (raw.isBlank()) null
                else runCatching { json.decodeFromString<UserProfileResponseDto>(raw) }.getOrNull()
            }
            .map { dto ->
                latestProfile = dto
                dto
            }
            .stateIn(appScope, SharingStarted.Eagerly, null)

    override val cachedProfile: Flow<UserProfileResponseDto?> = profileStateFlow

    override fun getCachedProfileSync(): UserProfileResponseDto? = profileStateFlow.value ?: latestProfile

    override suspend fun saveProfile(profile: UserProfileResponseDto) {
        latestProfile = profile
        userSessionDataStorage.setCachedProfileJson(json.encodeToString(profile))
        userSessionDataStorage.setKycTier(profile.kycTier)
        profile.security?.let {
            userSessionDataStorage.setHasPasscode(it.hasPasscode)
            userSessionDataStorage.setBiometricEnabled(it.biometricEnabled)
        }
    }
}
