package com.upper.trading.domain.usecase.profile

import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(): Result<UserProfile> = profileRepository.getProfile()

    fun observeCached(): Flow<UserProfile?> = profileRepository.observeCachedProfile()

    fun getCachedSync(): UserProfile? = profileRepository.getCachedProfileSync()
}
