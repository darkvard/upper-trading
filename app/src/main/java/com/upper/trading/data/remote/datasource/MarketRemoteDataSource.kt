package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.MarketApi
import com.upper.trading.data.remote.dto.market.MarketCandleDto
import com.upper.trading.data.remote.dto.market.MarketTradeDto
import com.upper.trading.data.remote.dto.market.OrderBookSnapshotDto
import com.upper.trading.data.remote.dto.market.TickerItemDto
import com.upper.trading.data.remote.dto.market.TradingSymbolRuleDto
import com.upper.trading.data.remote.dto.market.WatchlistSymbolParamsDto
import com.upper.trading.domain.model.CandleInterval
import com.upper.trading.domain.model.TickerCategory
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class MarketRemoteDataSource @Inject constructor(
    private val api: MarketApi,
    private val json: Json
) {

    suspend fun listTradingSymbolRules(): List<TradingSymbolRuleDto> = safeApiCall(json) {
        api.listTradingSymbolRules()
    }

    suspend fun listMarketTickers(
        category: TickerCategory,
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
        interval: CandleInterval,
        limit: Int
    ): List<MarketCandleDto> = safeApiCall(json) {
        api.getSymbolCandles(
            symbol,
            when (interval) {
                CandleInterval.MINUTE_1 -> "1m"
                CandleInterval.MINUTE_5 -> "5m"
                CandleInterval.MINUTE_15 -> "15m"
                CandleInterval.HOUR_1 -> "1h"
                CandleInterval.HOUR_4 -> "4h"
                CandleInterval.DAY_1 -> "1d"
                CandleInterval.WEEK_1 -> "1w"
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
