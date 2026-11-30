package com.upper.trading.data.local.datasource

import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import kotlinx.coroutines.flow.Flow

interface ProfileLocalDataSource {
    val cachedProfile: Flow<UserProfileResponseDto?>
    suspend fun saveProfile(profile: UserProfileResponseDto)
}
