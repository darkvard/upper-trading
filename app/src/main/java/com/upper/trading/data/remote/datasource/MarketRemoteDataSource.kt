package com.upper.trading.data.remote.datasource

import com.upper.trading.data.remote.dto.market.MarketTradeDto
import com.upper.trading.data.remote.dto.market.OrderBookSnapshotDto
import com.upper.trading.data.remote.dto.market.ServicesOverviewDto
import com.upper.trading.data.remote.dto.market.TradingSymbolCandleDto
import com.upper.trading.data.remote.dto.market.TradingSymbolDetailDto
import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeTickerCategory

interface MarketRemoteDataSource {
    suspend fun getServicesOverview(category: TradeTickerCategory): ServicesOverviewDto

    suspend fun getSymbolCandles(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int,
    ): List<TradingSymbolCandleDto>

    suspend fun getMarketDetail(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int,
        depth: Int,
        tradesLimit: Int,
    ): TradingSymbolDetailDto

    suspend fun getSymbolOrderBook(symbol: String, depth: Int): OrderBookSnapshotDto

    suspend fun getSymbolRecentTrades(symbol: String, limit: Int): List<MarketTradeDto>
}
