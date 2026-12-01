package com.upper.trading.domain.usecase.card

import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.domain.repository.CardRepository
import javax.inject.Inject

class FetchLinkedCardsUseCase @Inject constructor(
    private val repository: CardRepository
) {
    suspend operator fun invoke(): Result<List<LinkedCard>> = repository.fetchLinkedCards()
}
