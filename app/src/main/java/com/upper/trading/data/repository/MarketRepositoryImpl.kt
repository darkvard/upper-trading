package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.local.datasource.TradingCache
import com.upper.trading.data.remote.datasource.MarketRemoteDataSource
import com.upper.trading.data.remote.dto.market.TickerItemDto
import com.upper.trading.data.remote.dto.market.toDomain
import com.upper.trading.data.remote.dto.market.toDto
import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeMarketCandle
import com.upper.trading.domain.model.TradeMarketTrade
import com.upper.trading.domain.model.TradeOrderBookSnapshot
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.model.TradeTradingSymbolRule
import com.upper.trading.domain.model.TradeWatchlistSymbolParams
import com.upper.trading.domain.repository.MarketRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MarketRepositoryImpl @Inject constructor(
    private val remote: MarketRemoteDataSource,
    private val cache: TradingCache
) : MarketRepository {

    override suspend fun getServicesOverview(
        category: TradeTickerCategory,
    ) = tradingResult {
        remote.getServicesOverview(category).toDomain()
    }

    override suspend fun listTradingSymbolRules(): Result<List<TradeTradingSymbolRule>> = tradingResult {
        remote.listTradingSymbolRules().map { it.toDomain() }
    }

    override suspend fun listMarketTickers(
        category: TradeTickerCategory,
        search: String?
    ): Result<List<TradeTickerItem>> = tradingResult {
        remote.listMarketTickers(category, search).map { it.toDomain() }
    }

    override suspend fun addWatchlistSymbol(
        params: TradeWatchlistSymbolParams
    ): Result<Unit> = tradingResult {
        remote.addWatchlistSymbol(params.toDto())
    }

    override suspend fun removeWatchlistSymbol(
        symbol: String
    ): Result<Unit> = tradingResult {
        remote.removeWatchlistSymbol(symbol)
    }

    override suspend fun getSymbolCandles(
        symbol: String,
        interval: TradeCandleInterval,
        limit: Int
    ): Result<List<TradeMarketCandle>> = tradingResult {
        remote.getSymbolCandles(symbol, interval, limit).map { it.toDomain() }
    }

    override suspend fun getSymbolOrderBook(
        symbol: String,
        depth: Int
    ): Result<TradeOrderBookSnapshot> = tradingResult {
        remote.getSymbolOrderBook(symbol, depth).toDomain()
    }

    override suspend fun getSymbolRecentTrades(
        symbol: String,
        limit: Int
    ): Result<List<TradeMarketTrade>> = tradingResult {
        remote.getSymbolRecentTrades(symbol, limit).map { it.toDomain() }
    }

    override fun observeWatchlist(): Flow<List<TradeTickerItem>> =
        cache.observeWatchlist().map { tickers -> tickers.map { it.toDomain() } }

    override suspend fun refreshWatchlist(): Result<List<TradeTickerItem>> = tradingResult {
        refreshFavorites().map { it.toDomain() }
    }

    private suspend fun refreshFavorites(): List<TickerItemDto> =
        cache.watchlist { remote.listMarketTickers(TradeTickerCategory.FAVORITES, null) }
}
