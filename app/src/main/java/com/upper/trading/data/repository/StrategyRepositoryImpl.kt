package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.remote.datasource.StrategyRemoteDataSource
import com.upper.trading.data.remote.dto.strategy.toDomain
import com.upper.trading.data.remote.dto.strategy.toDto
import com.upper.trading.domain.model.StrategyItem
import com.upper.trading.domain.model.SubscribeStrategyParams
import com.upper.trading.domain.repository.StrategyRepository
import javax.inject.Inject

class StrategyRepositoryImpl @Inject constructor(
    private val remote: StrategyRemoteDataSource
) : StrategyRepository {

    override suspend fun listInvestmentStrategies(
        search: String?
    ): Result<List<StrategyItem>> = tradingResult {
        remote.listInvestmentStrategies(search).map { it.toDomain() }
    }

    override suspend fun subscribeInvestmentStrategy(
        idempotencyKey: String,
        strategyId: String,
        params: SubscribeStrategyParams
    ): Result<Unit> = tradingResult {
        remote.subscribeInvestmentStrategy(idempotencyKey, strategyId, params.toDto())
    }
}
