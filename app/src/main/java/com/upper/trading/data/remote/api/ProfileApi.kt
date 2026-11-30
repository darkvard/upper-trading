package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.profile.UpdateUserAddressRequestDto
import com.upper.trading.data.remote.dto.profile.UpdateUserProfileRequestDto
import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.PUT

interface ProfileApi {

    @GET("users/me/profile")
    suspend fun getMyProfile(): UserProfileResponseDto

    @PATCH("users/me/profile")
    suspend fun updateMyProfile(@Body request: UpdateUserProfileRequestDto): UserProfileResponseDto

    @PUT("users/me/address")
    suspend fun updateMyAddress(@Body request: UpdateUserAddressRequestDto): UserProfileResponseDto
}
