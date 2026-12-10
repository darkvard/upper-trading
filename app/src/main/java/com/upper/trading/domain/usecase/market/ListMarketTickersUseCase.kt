package com.upper.trading.domain.usecase.market

import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.repository.MarketRepository
import javax.inject.Inject

class ListMarketTickersUseCase @Inject constructor(
    private val repository: MarketRepository,
) {
    suspend operator fun invoke(
        category: TradeTickerCategory,
        search: String?,
    ): Result<List<TradeTickerItem>> = repository.listMarketTickers(category, search)
}
