package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockP2PData
import okhttp3.Request
import javax.inject.Inject

class P2PSimulationDispatcher @Inject constructor() {

    fun dispatch(request: Request): SimulationResult? = when {
        request.matchesSimulationRoute("GET", "p2p", "ads") ->
            SimulationResult(200, when (request.url.queryParameter("side")) {
                "BUY" -> MockP2PData.LIST_BUY_P2_PADS
                else -> MockP2PData.LIST_P2_PADS
            })

        request.matchesSimulationRoute("POST", "p2p", "ads") ->
            SimulationResult(201, "")

        request.matchesSimulationRoute("POST", "p2p", "orders") ->
            SimulationResult(201, MockP2PData.CREATE_P2_PORDER)

        request.matchesSimulationRoute("POST", "p2p", "orders", "*", "mark-paid") ->
            SimulationResult(200, "")

        request.matchesSimulationRoute("POST", "p2p", "orders", "*", "release") ->
            SimulationResult(200, "")

        request.matchesSimulationRoute("POST", "p2p", "orders", "*", "dispute") ->
            SimulationResult(200, "")

        else -> null
    }
}
