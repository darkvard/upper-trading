package com.upper.trading.data.remote.datasource

import com.upper.trading.data.remote.dto.profile.UpdateUserAddressRequestDto
import com.upper.trading.data.remote.dto.profile.UpdateUserProfileRequestDto
import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto

interface ProfileRemoteDataSource {
    suspend fun getMyProfile(): UserProfileResponseDto
    suspend fun updateMyProfile(request: UpdateUserProfileRequestDto): UserProfileResponseDto
    suspend fun updateMyAddress(request: UpdateUserAddressRequestDto): UserProfileResponseDto
}
