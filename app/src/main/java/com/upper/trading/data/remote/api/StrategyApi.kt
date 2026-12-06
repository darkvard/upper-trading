package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.strategy.StrategyItemDto
import com.upper.trading.data.remote.dto.strategy.SubscribeStrategyParamsDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface StrategyApi {

    @GET("strategies")
    suspend fun listInvestmentStrategies(
        @Query("search") search: String?
    ): List<StrategyItemDto>

    @POST("strategies/{strategyId}/subscribe")
    suspend fun subscribeInvestmentStrategy(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Path("strategyId") strategyId: String,
        @Body params: SubscribeStrategyParamsDto
    ): Response<Unit>
}
