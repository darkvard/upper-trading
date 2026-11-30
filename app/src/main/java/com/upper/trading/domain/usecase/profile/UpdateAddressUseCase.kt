package com.upper.trading.domain.usecase.profile

import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateAddressUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(address: UserAddress): Result<UserProfile> =
        profileRepository.updateAddress(address)
}
