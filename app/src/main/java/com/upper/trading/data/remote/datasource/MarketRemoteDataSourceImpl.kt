package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.MarketApi
import com.upper.trading.data.remote.dto.market.MarketTradeDto
import com.upper.trading.data.remote.dto.market.OrderBookSnapshotDto
import com.upper.trading.data.remote.dto.market.ServicesOverviewDto
import com.upper.trading.data.remote.dto.market.TradingSymbolCandleDto
import com.upper.trading.data.remote.dto.market.TradingSymbolDetailDto
import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeTickerCategory
import javax.inject.Inject
import kotlinx.serialization.json.Json

class MarketRemoteDataSourceImpl @Inject constructor(
    private val api: MarketApi,
    private val json: Json,
) : MarketRemoteDataSource {

    override suspend fun getServicesOverview(category: TradeTickerCategory): ServicesOverviewDto =
        safeApiCall(json) { api.getServicesOverview(category.name) }

    override suspend fun getSymbolCandles(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int,
    ): List<TradingSymbolCandleDto> = safeApiCall(json) {
        api.getSymbolCandles(symbol, interval.toApiValue(), limit)
    }

    override suspend fun getMarketDetail(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int,
        depth: Int,
        tradesLimit: Int,
    ): TradingSymbolDetailDto = safeApiCall(json) {
        api.getMarketDetail(
            symbol = symbol,
            interval = interval.toApiValue(),
            limit = limit,
            depth = depth,
            tradesLimit = tradesLimit,
        )
    }

    override suspend fun getSymbolOrderBook(
        symbol: String,
        depth: Int,
    ): OrderBookSnapshotDto = safeApiCall(json) {
        api.getSymbolOrderBook(symbol, depth)
    }

    override suspend fun getSymbolRecentTrades(
        symbol: String,
        limit: Int,
    ): List<MarketTradeDto> = safeApiCall(json) {
        api.getSymbolRecentTrades(symbol, limit)
    }
}

private fun TradeCandleInterval.toApiValue(): String = when (this) {
    TradeCandleInterval.MINUTE_1 -> "1m"
    TradeCandleInterval.MINUTE_5 -> "5m"
    TradeCandleInterval.MINUTE_15 -> "15m"
    TradeCandleInterval.HOUR_1 -> "1h"
    TradeCandleInterval.HOUR_4 -> "4h"
    TradeCandleInterval.DAY_1 -> "1d"
    TradeCandleInterval.WEEK_1 -> "1w"
    TradeCandleInterval.MONTH_1 -> "1mo"
}
