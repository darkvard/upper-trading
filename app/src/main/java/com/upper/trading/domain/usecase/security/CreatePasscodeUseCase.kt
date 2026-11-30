package com.upper.trading.domain.usecase.security

import com.upper.trading.domain.repository.SecurityRepository
import javax.inject.Inject

class CreatePasscodeUseCase @Inject constructor(
    private val securityRepository: SecurityRepository
) {
    suspend operator fun invoke(passcode: String): Result<Unit> {
        if (!PASSCODE_REGEX.matches(passcode)) {
            return Result.failure(IllegalArgumentException("Passcode must be 4 digits"))
        }
        return securityRepository.createPasscode(passcode)
    }

    private companion object {
        val PASSCODE_REGEX = Regex("^\\d{4}$")
    }
}
