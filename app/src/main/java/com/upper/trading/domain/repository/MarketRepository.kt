package com.upper.trading.domain.repository

import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeMarketCandle
import com.upper.trading.domain.model.TradeMarketDetail
import com.upper.trading.domain.model.TradeMarketTrade
import com.upper.trading.domain.model.TradeOrderBookSnapshot
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory

interface MarketRepository {
    suspend fun getMarketDetail(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int = 100,
        depth: Int = 20,
        tradesLimit: Int = 30,
    ): Result<TradeMarketDetail>

    suspend fun getServicesOverview(
        category: TradeTickerCategory,
    ): Result<TradeServicesOverview>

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
}
