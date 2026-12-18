package com.upper.trading.data.local.datasource

import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.domain.model.TradeTickerCategory
import kotlinx.coroutines.flow.Flow

interface TradingSymbolLocalDataSource {
    fun observeSymbols(
        assetCategory: String? = null,
    ): Flow<List<TradingSymbolTickerDto>>

    suspend fun getFreshTickers(
        category: TradeTickerCategory,
        search: String?,
    ): List<TradingSymbolTickerDto>?

    suspend fun saveTickers(
        category: TradeTickerCategory,
        tickers: List<TradingSymbolTickerDto>,
        isCompleteSnapshot: Boolean,
    )
}
