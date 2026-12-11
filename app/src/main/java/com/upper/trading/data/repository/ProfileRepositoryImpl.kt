package com.upper.trading.data.repository

import com.upper.trading.data.local.datasource.ProfileLocalDataSource
import com.upper.trading.data.remote.datasource.ProfileRemoteDataSource
import com.upper.trading.data.remote.dto.profile.UpdateUserAddressRequestDto
import com.upper.trading.data.remote.dto.profile.UpdateUserProfileRequestDto
import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.model.UserSecurityFlags
import com.upper.trading.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProfileRemoteDataSource,
    private val localDataSource: ProfileLocalDataSource
) : ProfileRepository {

    override suspend fun getProfile(): Result<UserProfile> = runCatching {
        val response = remoteDataSource.getMyProfile()
        localDataSource.saveProfile(response)
        response.toDomain()
    }

    override suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile> =
        runCatching {
            val response = remoteDataSource.updateMyProfile(
                UpdateUserProfileRequestDto(
                    email = params.email,
                    phoneNumber = params.phoneNumber,
                    fullName = params.fullName,
                    username = params.username,
                    dateOfBirth = params.dateOfBirth
                )
            )
            localDataSource.saveProfile(response)
            response.toDomain()
        }

    override suspend fun updateAddress(address: UserAddress): Result<UserProfile> = runCatching {
        val response = remoteDataSource.updateMyAddress(
            UpdateUserAddressRequestDto(
                addressLine = address.addressLine,
                city = address.city,
                postcode = address.postcode,
                countryCode = address.countryCode
            )
        )
        localDataSource.saveProfile(response)
        response.toDomain()
    }

    override fun observeCachedProfile(): Flow<UserProfile?> {
        return localDataSource.cachedProfile.map { it?.toDomain() }
    }

    override fun getCachedProfileSync(): UserProfile? {
        return localDataSource.getCachedProfileSync()?.toDomain()
    }

    private fun UserProfileResponseDto.toDomain(): UserProfile = UserProfile(
        userId = userId,
        email = email,
        phoneNumber = phoneNumber,
        fullName = fullName,
        username = username,
        avatarUrl = avatarUrl,
        dateOfBirth = dateOfBirth,
        address = address?.let {
            UserAddress(
                addressLine = it.addressLine,
                city = it.city,
                postcode = it.postcode,
                countryCode = it.countryCode
            )
        },
        security = security?.let {
            UserSecurityFlags(
                hasPasscode = it.hasPasscode,
                biometricEnabled = it.biometricEnabled,
                twoFactorEnabled = it.twoFactorEnabled
            )
        } ?: UserSecurityFlags(),
        kycTier = KycTier.fromRaw(kycTier),
        createdAt = createdAt,
        verifiedContactChannel = verifiedContactChannel
    )
}
