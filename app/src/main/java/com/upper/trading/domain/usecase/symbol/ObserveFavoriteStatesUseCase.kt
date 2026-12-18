package com.upper.trading.domain.usecase.symbol

import com.upper.trading.domain.repository.TradingSymbolRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveFavoriteStatesUseCase @Inject constructor(
    private val repository: TradingSymbolRepository,
) {
    operator fun invoke(): Flow<Map<String, Boolean>> = repository.observeFavoriteStates()
}
