package com.upper.trading.domain.repository

import com.upper.trading.domain.model.CandleInterval
import com.upper.trading.domain.model.MarketCandle
import com.upper.trading.domain.model.MarketTrade
import com.upper.trading.domain.model.OrderBookSnapshot
import com.upper.trading.domain.model.TickerCategory
import com.upper.trading.domain.model.TickerItem
import com.upper.trading.domain.model.TradingSymbolRule
import com.upper.trading.domain.model.WatchlistSymbolParams
import kotlinx.coroutines.flow.Flow

interface MarketRepository {

    suspend fun listTradingSymbolRules(): Result<List<TradingSymbolRule>>

    suspend fun listMarketTickers(
        category: TickerCategory = TickerCategory.CRYPTO,
        search: String? = null
    ): Result<List<TickerItem>>

    suspend fun addWatchlistSymbol(
        params: WatchlistSymbolParams
    ): Result<Unit>

    suspend fun removeWatchlistSymbol(
        symbol: String
    ): Result<Unit>

    suspend fun getSymbolCandles(
        symbol: String,
        interval: CandleInterval = CandleInterval.MINUTE_15,
        limit: Int = 100
    ): Result<List<MarketCandle>>

    suspend fun getSymbolOrderBook(
        symbol: String,
        depth: Int = 20
    ): Result<OrderBookSnapshot>

    suspend fun getSymbolRecentTrades(
        symbol: String,
        limit: Int = 30
    ): Result<List<MarketTrade>>

    fun observeWatchlist(): Flow<List<TickerItem>>

    suspend fun refreshWatchlist(): Result<List<TickerItem>>
}
