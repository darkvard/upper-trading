package com.upper.trading.domain.usecase.card

import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.domain.repository.CardRepository
import javax.inject.Inject

class VerifyCardOtpUseCase @Inject constructor(
    private val repository: CardRepository
) {
    suspend operator fun invoke(cardId: String, otpCode: String): Result<LinkedCard> =
        repository.verifyCardOtp(cardId, otpCode)
}
