package com.upper.trading.domain.repository

import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    suspend fun getProfile(): Result<UserProfile>

    suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile>

    suspend fun updateAddress(address: UserAddress): Result<UserProfile>

    fun observeCachedProfile(): Flow<UserProfile?>

    fun getCachedProfileSync(): UserProfile? = null
}
