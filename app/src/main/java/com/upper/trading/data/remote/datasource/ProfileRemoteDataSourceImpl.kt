package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.ProfileApi
import com.upper.trading.data.remote.dto.profile.UpdateUserAddressRequestDto
import com.upper.trading.data.remote.dto.profile.UpdateUserProfileRequestDto
import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRemoteDataSourceImpl @Inject constructor(
    private val profileApi: ProfileApi,
    private val json: Json
) : ProfileRemoteDataSource {

    override suspend fun getMyProfile(): UserProfileResponseDto = safeApiCall(json) {
        profileApi.getMyProfile()
    }

    override suspend fun updateMyProfile(request: UpdateUserProfileRequestDto): UserProfileResponseDto = safeApiCall(json) {
        profileApi.updateMyProfile(request)
    }

    override suspend fun updateMyAddress(request: UpdateUserAddressRequestDto): UserProfileResponseDto = safeApiCall(json) {
        profileApi.updateMyAddress(request)
    }
}
