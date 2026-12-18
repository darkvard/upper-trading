package com.upper.trading.domain.repository

import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.model.TradeTradingSymbolRule
import kotlinx.coroutines.flow.Flow

interface TradingSymbolRepository {
    suspend fun listTradingSymbolRules(): Result<List<TradeTradingSymbolRule>>

    suspend fun listMarketTickers(
        category: TradeTickerCategory = TradeTickerCategory.CRYPTO,
        search: String? = null,
    ): Result<List<TradeTickerItem>>

    fun observeFavoriteStates(): Flow<Map<String, Boolean>>

    suspend fun getFavorites(): Map<String, Boolean>

    suspend fun getFavoriteState(symbolId: String): Boolean?

    suspend fun setFavorite(symbolId: String, symbol: String, isFavorite: Boolean): Result<Unit>

    suspend fun saveTicker(ticker: TradeTickerItem)

    fun observeWatchlist(): Flow<List<TradeTickerItem>>

    suspend fun refreshWatchlist(): Result<List<TradeTickerItem>>
}
