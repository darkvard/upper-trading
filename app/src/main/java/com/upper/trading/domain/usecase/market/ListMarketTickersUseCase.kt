package com.upper.trading.domain.usecase.market

import com.upper.trading.domain.model.TickerCategory
import com.upper.trading.domain.model.TickerItem
import com.upper.trading.domain.repository.MarketRepository
import javax.inject.Inject

class ListMarketTickersUseCase @Inject constructor(
    private val repository: MarketRepository,
) {
    suspend operator fun invoke(
        category: TickerCategory,
        search: String?,
    ): Result<List<TickerItem>> = repository.listMarketTickers(category, search)
}
