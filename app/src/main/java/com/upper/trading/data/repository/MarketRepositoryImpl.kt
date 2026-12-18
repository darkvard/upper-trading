package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.remote.datasource.MarketRemoteDataSource
import com.upper.trading.data.remote.dto.market.toDomain
import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeMarketCandle
import com.upper.trading.domain.model.TradeMarketDetail
import com.upper.trading.domain.model.TradeMarketTrade
import com.upper.trading.domain.model.TradeOrderBookSnapshot
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.repository.MarketRepository
import javax.inject.Inject

class MarketRepositoryImpl @Inject constructor(
    private val marketRemote: MarketRemoteDataSource,
) : MarketRepository {

    override suspend fun getMarketDetail(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int,
        depth: Int,
        tradesLimit: Int,
    ): Result<TradeMarketDetail> = tradingResult {
        marketRemote.getMarketDetail(symbol, interval, limit, depth, tradesLimit).toDomain()
    }

    override suspend fun getServicesOverview(
        category: TradeTickerCategory,
    ): Result<TradeServicesOverview> = tradingResult {
        marketRemote.getServicesOverview(category).toDomain()
    }

    override suspend fun getSymbolCandles(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int,
    ): Result<List<TradeMarketCandle>> = tradingResult {
        marketRemote.getSymbolCandles(symbol, interval, limit).map { it.toDomain() }
    }

    override suspend fun getSymbolOrderBook(
        symbol: String,
        depth: Int,
    ): Result<TradeOrderBookSnapshot> = tradingResult {
        marketRemote.getSymbolOrderBook(symbol, depth).toDomain()
    }

    override suspend fun getSymbolRecentTrades(
        symbol: String,
        limit: Int,
    ): Result<List<TradeMarketTrade>> = tradingResult {
        marketRemote.getSymbolRecentTrades(symbol, limit).map { it.toDomain() }
    }
}
