package com.upper.trading.domain.usecase.card

import com.upper.trading.domain.repository.CardRepository
import javax.inject.Inject

class DeleteCardUseCase @Inject constructor(
    private val repository: CardRepository
) {
    suspend operator fun invoke(cardId: String): Result<Unit> = repository.deleteCard(cardId)
}
