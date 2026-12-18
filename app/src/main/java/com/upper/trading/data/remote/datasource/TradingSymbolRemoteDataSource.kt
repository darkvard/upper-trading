package com.upper.trading.data.remote.datasource

import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.data.remote.dto.market.TradingSymbolRuleDto
import com.upper.trading.data.remote.dto.market.WatchlistSymbolParamsDto
import com.upper.trading.domain.model.TradeTickerCategory

interface TradingSymbolRemoteDataSource {
    suspend fun listTradingSymbolRules(): List<TradingSymbolRuleDto>

    suspend fun listMarketTickers(category: TradeTickerCategory, search: String?): List<TradingSymbolTickerDto>

    suspend fun addWatchlistSymbol(params: WatchlistSymbolParamsDto)

    suspend fun removeWatchlistSymbol(symbol: String)
}
