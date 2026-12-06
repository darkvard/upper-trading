package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.StrategyApi
import com.upper.trading.data.remote.dto.strategy.StrategyItemDto
import com.upper.trading.data.remote.dto.strategy.SubscribeStrategyParamsDto
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class StrategyRemoteDataSource @Inject constructor(
    private val api: StrategyApi,
    private val json: Json
) {

    suspend fun listInvestmentStrategies(
        search: String?
    ): List<StrategyItemDto> = safeApiCall(json) {
        api.listInvestmentStrategies(search)
    }

    suspend fun subscribeInvestmentStrategy(
        idempotencyKey: String,
        strategyId: String,
        params: SubscribeStrategyParamsDto
    ): Unit = safeApiCall(json) {
        val response = api.subscribeInvestmentStrategy(
            idempotencyKey,
            strategyId,
            params
        )
        if (!response.isSuccessful) throw HttpException(response)
    }
}
