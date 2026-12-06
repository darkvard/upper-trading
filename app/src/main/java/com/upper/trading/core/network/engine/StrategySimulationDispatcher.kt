package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockStrategyData
import okhttp3.Request
import javax.inject.Inject

class StrategySimulationDispatcher @Inject constructor() {

    fun dispatch(request: Request): SimulationResult? = when {
        request.matchesSimulationRoute("GET", "strategies") ->
            SimulationResult(200, MockStrategyData.LIST_INVESTMENT_STRATEGIES)

        request.matchesSimulationRoute("POST", "strategies", "*", "subscribe") ->
            SimulationResult(201, "")

        else -> null
    }
}
