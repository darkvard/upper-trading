package com.upper.trading.domain.usecase.card

import com.upper.trading.domain.model.AddCardParams
import com.upper.trading.domain.repository.CardRepository
import javax.inject.Inject

class AddCardUseCase @Inject constructor(
    private val repository: CardRepository
) {
    suspend operator fun invoke(params: AddCardParams): Result<String> = repository.addCard(params)
}
