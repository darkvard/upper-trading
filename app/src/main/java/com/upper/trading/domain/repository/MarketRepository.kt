package com.upper.trading.domain.repository

import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeMarketCandle
import com.upper.trading.domain.model.TradeMarketTrade
import com.upper.trading.domain.model.TradeOrderBookSnapshot
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.model.TradeTradingSymbolRule
import com.upper.trading.domain.model.TradeWatchlistSymbolParams
import kotlinx.coroutines.flow.Flow

interface MarketRepository {

    suspend fun getServicesOverview(
        category: TradeTickerCategory,
    ): Result<TradeServicesOverview>

    suspend fun listTradingSymbolRules(): Result<List<TradeTradingSymbolRule>>

    suspend fun listMarketTickers(
        category: TradeTickerCategory = TradeTickerCategory.CRYPTO,
        search: String? = null
    ): Result<List<TradeTickerItem>>

    suspend fun addWatchlistSymbol(
        params: TradeWatchlistSymbolParams
    ): Result<Unit>

    suspend fun removeWatchlistSymbol(
        symbol: String
    ): Result<Unit>

    suspend fun getSymbolCandles(
        symbol: String,
        interval: TradeCandleInterval = TradeCandleInterval.MINUTE_15,
        limit: Int = 100
    ): Result<List<TradeMarketCandle>>

    suspend fun getSymbolOrderBook(
        symbol: String,
        depth: Int = 20
    ): Result<TradeOrderBookSnapshot>

    suspend fun getSymbolRecentTrades(
        symbol: String,
        limit: Int = 30
    ): Result<List<TradeMarketTrade>>

    fun observeWatchlist(): Flow<List<TradeTickerItem>>

    suspend fun refreshWatchlist(): Result<List<TradeTickerItem>>
}
