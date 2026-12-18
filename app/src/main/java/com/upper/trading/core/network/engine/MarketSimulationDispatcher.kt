package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockMarketData
import javax.inject.Inject
import okhttp3.Request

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

        request.matchesSimulationRoute("GET", "markets", "symbols", "*", "detail") -> {
            val symbol = request.url.pathSegments.getOrNull(4)
            if (!MockMarketData.hasInstrument(symbol)) {
                SimulationResult(404, MockMarketData.INSTRUMENT_NOT_FOUND_JSON)
            } else {
                SimulationResult(
                    200,
                    MockMarketData.marketDetail(
                        symbol = symbol,
                        interval = request.url.queryParameter("interval"),
                        limit = request.url.queryParameter("limit"),
                        range = request.url.queryParameter("range"),
                        depth = request.url.queryParameter("depth"),
                        tradesLimit = request.url.queryParameter("trades_limit"),
                    ),
                )
            }
        }

        request.matchesSimulationRoute("POST", "markets", "watchlist") ->
            SimulationResult(200, "")

        request.matchesSimulationRoute("DELETE", "markets", "watchlist", "*") ->
            SimulationResult(200, "")

        request.matchesSimulationRoute("GET", "markets", "symbols", "*", "candles") -> {
            val symbol = request.url.pathSegments.getOrNull(4)
            if (!MockMarketData.hasInstrument(symbol)) {
                SimulationResult(404, MockMarketData.INSTRUMENT_NOT_FOUND_JSON)
            } else {
                SimulationResult(
                    200,
                    MockMarketData.candles(
                        symbol = symbol,
                        interval = request.url.queryParameter("interval"),
                        limit = request.url.queryParameter("limit"),
                        range = request.url.queryParameter("range"),
                    ),
                )
            }
        }

        request.matchesSimulationRoute("GET", "markets", "symbols", "*", "orderbook") -> {
            val symbol = request.url.pathSegments.getOrNull(4)
            if (!MockMarketData.hasInstrument(symbol)) {
                SimulationResult(404, MockMarketData.INSTRUMENT_NOT_FOUND_JSON)
            } else {
                SimulationResult(
                    200,
                    MockMarketData.orderBook(
                        symbol = symbol,
                        depth = request.url.queryParameter("depth"),
                    ),
                )
            }
        }

        request.matchesSimulationRoute("GET", "markets", "symbols", "*", "trades") -> {
            val symbol = request.url.pathSegments.getOrNull(4)
            if (!MockMarketData.hasInstrument(symbol)) {
                SimulationResult(404, MockMarketData.INSTRUMENT_NOT_FOUND_JSON)
            } else {
                SimulationResult(
                    200,
                    MockMarketData.recentTrades(
                        symbol = symbol,
                        limit = request.url.queryParameter("limit"),
                    ),
                )
            }
        }

        else -> null
    }
}
