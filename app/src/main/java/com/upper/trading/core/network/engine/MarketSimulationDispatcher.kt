package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockMarketData
import okhttp3.Request
import javax.inject.Inject

class MarketSimulationDispatcher @Inject constructor() {

    fun dispatch(request: Request): SimulationResult? = when {
        request.matchesSimulationRoute("GET", "markets", "symbols") ->
            SimulationResult(200, MockMarketData.LIST_TRADING_SYMBOL_RULES)

        request.matchesSimulationRoute("GET", "markets", "services", "overview") ->
            SimulationResult(
                200,
                MockMarketData.servicesOverview(request.url.queryParameter("category")),
            )

        request.matchesSimulationRoute("GET", "markets", "tickers") ->
            SimulationResult(
                200,
                MockMarketData.listMarketTickers(
                    category = request.url.queryParameter("category"),
                    search = request.url.queryParameter("search"),
                ),
            )

        request.matchesSimulationRoute("POST", "markets", "watchlist") ->
            SimulationResult(201, "")

        request.matchesSimulationRoute("DELETE", "markets", "watchlist", "*") ->
            SimulationResult(204, "")

        request.matchesSimulationRoute("GET", "markets", "symbols", "*", "candles") ->
            SimulationResult(200, MockMarketData.GET_SYMBOL_CANDLES)

        request.matchesSimulationRoute("GET", "markets", "symbols", "*", "orderbook") ->
            SimulationResult(200, MockMarketData.GET_SYMBOL_ORDER_BOOK)

        request.matchesSimulationRoute("GET", "markets", "symbols", "*", "trades") ->
            SimulationResult(200, MockMarketData.GET_SYMBOL_RECENT_TRADES)

        else -> null
    }
}
