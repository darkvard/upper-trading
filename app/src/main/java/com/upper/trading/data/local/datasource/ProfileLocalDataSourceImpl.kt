package com.upper.trading.data.local.datasource

import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import com.upper.trading.di.qualifier.ApplicationScope
import com.upper.trading.domain.storage.UserSessionDataStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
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
        combine(
            userSessionDataStorage.cachedProfileJson,
            userSessionDataStorage.verifiedContactChannel
        ) { raw, channel ->
            val profile = if (raw.isBlank()) {
                null
            } else {
                runCatching { json.decodeFromString<UserProfileResponseDto>(raw) }.getOrNull()
            }
            profile?.copy(verifiedContactChannel = channel)
        }.map { dto ->
            latestProfile = dto
            dto
        }.stateIn(appScope, SharingStarted.Eagerly, null)

    override val cachedProfile: Flow<UserProfileResponseDto?> = profileStateFlow

    override fun getCachedProfileSync(): UserProfileResponseDto? =
        profileStateFlow.value ?: latestProfile

    override suspend fun saveProfile(profile: UserProfileResponseDto) {
        val verifiedChannel = getCachedProfileSync()
            ?.takeIf { it.userId == profile.userId }
            ?.verifiedContactChannel
        latestProfile = profile.copy(verifiedContactChannel = verifiedChannel)
        userSessionDataStorage.setCachedProfileJson(
            json.encodeToString(profile.copy(verifiedContactChannel = null))
        )
        userSessionDataStorage.setKycTier(profile.kycTier)
        profile.security?.let {
            userSessionDataStorage.setHasPasscode(it.hasPasscode)
            userSessionDataStorage.setBiometricEnabled(it.biometricEnabled)
        }
    }
}
