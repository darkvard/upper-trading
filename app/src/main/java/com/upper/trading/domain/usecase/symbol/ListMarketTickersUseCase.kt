package com.upper.trading.domain.usecase.symbol

import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.repository.TradingSymbolRepository
import javax.inject.Inject

class ListMarketTickersUseCase @Inject constructor(
    private val repository: TradingSymbolRepository,
) {
    suspend operator fun invoke(
        category: TradeTickerCategory,
        search: String?,
    ): Result<List<TradeTickerItem>> = repository.listMarketTickers(category, search)
}
