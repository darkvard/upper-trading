package com.upper.trading.domain.repository

import com.upper.trading.domain.model.StrategyItem
import com.upper.trading.domain.model.SubscribeStrategyParams

interface StrategyRepository {

    suspend fun listInvestmentStrategies(
        search: String? = null
    ): Result<List<StrategyItem>>

    suspend fun subscribeInvestmentStrategy(
        idempotencyKey: String,
        strategyId: String,
        params: SubscribeStrategyParams
    ): Result<Unit>
}
