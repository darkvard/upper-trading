package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockSpotData
import okhttp3.Request
import javax.inject.Inject

class SpotSimulationDispatcher @Inject constructor() {

    fun dispatch(request: Request): SimulationResult? = when {
        request.matchesSimulationRoute("POST", "spot", "orders", "preview") ->
            SimulationResult(200, MockSpotData.PREVIEW_SPOT_ORDER)

        request.matchesSimulationRoute("GET", "spot", "orders") ->
            SimulationResult(200, when (request.url.queryParameter("status")) {
                "HISTORY" -> MockSpotData.LIST_SPOT_ORDER_HISTORY
                else -> MockSpotData.LIST_USER_SPOT_ORDERS
            })

        request.matchesSimulationRoute("POST", "spot", "orders") ->
            SimulationResult(201, MockSpotData.PLACE_SPOT_ORDER)

        request.matchesSimulationRoute("DELETE", "spot", "orders") ->
            SimulationResult(200, "")

        request.matchesSimulationRoute("DELETE", "spot", "orders", "*") ->
            SimulationResult(200, "")

        request.matchesSimulationRoute("GET", "spot", "trades") ->
            SimulationResult(200, MockSpotData.LIST_USER_SPOT_TRADES)

        else -> null
    }
}
