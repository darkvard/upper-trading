package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.local.datasource.TradingCache
import com.upper.trading.data.remote.datasource.MarketRemoteDataSource
import com.upper.trading.data.remote.dto.market.TickerItemDto
import com.upper.trading.data.remote.dto.market.toDomain
import com.upper.trading.data.remote.dto.market.toDto
import com.upper.trading.domain.model.CandleInterval
import com.upper.trading.domain.model.MarketCandle
import com.upper.trading.domain.model.MarketTrade
import com.upper.trading.domain.model.OrderBookSnapshot
import com.upper.trading.domain.model.TickerCategory
import com.upper.trading.domain.model.TickerItem
import com.upper.trading.domain.model.TradingSymbolRule
import com.upper.trading.domain.model.WatchlistSymbolParams
import com.upper.trading.domain.repository.MarketRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MarketRepositoryImpl @Inject constructor(
    private val remote: MarketRemoteDataSource,
    private val cache: TradingCache
) : MarketRepository {

    override suspend fun listTradingSymbolRules(): Result<List<TradingSymbolRule>> = tradingResult {
        remote.listTradingSymbolRules().map { it.toDomain() }
    }

    override suspend fun listMarketTickers(
        category: TickerCategory,
        search: String?
    ): Result<List<TickerItem>> = tradingResult {
        remote.listMarketTickers(category, search).map { it.toDomain() }
    }

    override suspend fun addWatchlistSymbol(
        params: WatchlistSymbolParams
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
        interval: CandleInterval,
        limit: Int
    ): Result<List<MarketCandle>> = tradingResult {
        remote.getSymbolCandles(symbol, interval, limit).map { it.toDomain() }
    }

    override suspend fun getSymbolOrderBook(
        symbol: String,
        depth: Int
    ): Result<OrderBookSnapshot> = tradingResult {
        remote.getSymbolOrderBook(symbol, depth).toDomain()
    }

    override suspend fun getSymbolRecentTrades(
        symbol: String,
        limit: Int
    ): Result<List<MarketTrade>> = tradingResult {
        remote.getSymbolRecentTrades(symbol, limit).map { it.toDomain() }
    }

    override fun observeWatchlist(): Flow<List<TickerItem>> =
        cache.observeWatchlist().map { tickers -> tickers.map { it.toDomain() } }

    override suspend fun refreshWatchlist(): Result<List<TickerItem>> = tradingResult {
        refreshFavorites().map { it.toDomain() }
    }

    private suspend fun refreshFavorites(): List<TickerItemDto> =
        cache.watchlist { remote.listMarketTickers(TickerCategory.FAVORITES, null) }
}
