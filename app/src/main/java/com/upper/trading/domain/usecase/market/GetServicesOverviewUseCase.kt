package com.upper.trading.domain.usecase.market

import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.repository.MarketRepository
import javax.inject.Inject

class GetServicesOverviewUseCase @Inject constructor(
    private val repository: MarketRepository,
) {
    suspend operator fun invoke(category: TradeTickerCategory): Result<TradeServicesOverview> =
        repository.getServicesOverview(category)
}
