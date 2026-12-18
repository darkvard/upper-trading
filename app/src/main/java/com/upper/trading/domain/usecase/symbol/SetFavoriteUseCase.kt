package com.upper.trading.domain.usecase.symbol

import com.upper.trading.domain.repository.TradingSymbolRepository
import javax.inject.Inject

class SetFavoriteUseCase @Inject constructor(
    private val repository: TradingSymbolRepository,
) {
    suspend operator fun invoke(symbolId: String, symbol: String, isFavorite: Boolean): Result<Unit> =
        repository.setFavorite(symbolId, symbol, isFavorite)
}
