package com.upper.trading.data.local.datasource

import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import kotlinx.coroutines.flow.Flow

interface FavoriteLocalDataSource {
    fun observeFavorites(): Flow<Map<String, Boolean>>

    suspend fun getFavorites(): Map<String, Boolean>

    suspend fun updateFromServer(tickers: List<TradingSymbolTickerDto>, replaceOwnerFavorites: Boolean)

    suspend fun setFavorite(symbolId: String, isFavorite: Boolean)
}
