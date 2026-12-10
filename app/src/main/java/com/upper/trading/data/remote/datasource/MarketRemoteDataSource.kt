package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.MarketApi
import com.upper.trading.data.remote.dto.market.MarketCandleDto
import com.upper.trading.data.remote.dto.market.MarketTradeDto
import com.upper.trading.data.remote.dto.market.OrderBookSnapshotDto
import com.upper.trading.data.remote.dto.market.ServicesOverviewDto
import com.upper.trading.data.remote.dto.market.TickerItemDto
import com.upper.trading.data.remote.dto.market.TradingSymbolRuleDto
import com.upper.trading.data.remote.dto.market.WatchlistSymbolParamsDto
import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeTickerCategory
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class MarketRemoteDataSource @Inject constructor(
    private val api: MarketApi,
    private val json: Json
) {

    suspend fun getServicesOverview(category: TradeTickerCategory): ServicesOverviewDto = safeApiCall(json) {
        api.getServicesOverview(category.name)
    }

    suspend fun listTradingSymbolRules(): List<TradingSymbolRuleDto> = safeApiCall(json) {
        api.listTradingSymbolRules()
    }

    suspend fun listMarketTickers(
        category: TradeTickerCategory,
        search: String?
    ): List<TickerItemDto> = safeApiCall(json) {
        api.listMarketTickers(category.name, search)
    }

    suspend fun addWatchlistSymbol(
        params: WatchlistSymbolParamsDto
    ): Unit = safeApiCall(json) {
        val response = api.addWatchlistSymbol(params)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun removeWatchlistSymbol(
        symbol: String
    ): Unit = safeApiCall(json) {
        val response = api.removeWatchlistSymbol(symbol)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun getSymbolCandles(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int
    ): List<MarketCandleDto> = safeApiCall(json) {
        api.getSymbolCandles(
            symbol,
            when (interval) {
                TradeCandleInterval.MINUTE_1 -> "1m"
                TradeCandleInterval.MINUTE_5 -> "5m"
                TradeCandleInterval.MINUTE_15 -> "15m"
                TradeCandleInterval.HOUR_1 -> "1h"
                TradeCandleInterval.HOUR_4 -> "4h"
                TradeCandleInterval.DAY_1 -> "1d"
                TradeCandleInterval.WEEK_1 -> "1w"
            },
            limit
        )
    }

    suspend fun getSymbolOrderBook(
        symbol: String,
        depth: Int
    ): OrderBookSnapshotDto = safeApiCall(json) {
        api.getSymbolOrderBook(symbol, depth)
    }

    suspend fun getSymbolRecentTrades(
        symbol: String,
        limit: Int
    ): List<MarketTradeDto> = safeApiCall(json) {
        api.getSymbolRecentTrades(symbol, limit)
    }
}
