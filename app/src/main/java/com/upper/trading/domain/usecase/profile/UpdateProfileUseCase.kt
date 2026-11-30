package com.upper.trading.domain.usecase.profile

import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(params: UpdateProfileParams): Result<UserProfile> =
        profileRepository.updateProfile(params)
}
