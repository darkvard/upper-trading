package com.upper.trading.domain.usecase.card

import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.domain.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveLinkedCardsUseCase @Inject constructor(
    private val repository: CardRepository
) {
    operator fun invoke(): Flow<List<LinkedCard>> = repository.observeLinkedCards()
}
