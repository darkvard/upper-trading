package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.MarketApi
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.data.remote.dto.market.TradingSymbolRuleDto
import com.upper.trading.data.remote.dto.market.WatchlistSymbolParamsDto
import com.upper.trading.domain.model.TradeTickerCategory
import javax.inject.Inject
import kotlinx.serialization.json.Json
import retrofit2.HttpException

class TradingSymbolRemoteDataSourceImpl @Inject constructor(
    private val api: MarketApi,
    private val json: Json,
) : TradingSymbolRemoteDataSource {

    override suspend fun listTradingSymbolRules(): List<TradingSymbolRuleDto> =
        safeApiCall(json) { api.listTradingSymbolRules() }

    override suspend fun listMarketTickers(
        category: TradeTickerCategory,
        search: String?,
    ): List<TradingSymbolTickerDto> = safeApiCall(json) {
        api.listMarketTickers(category.name, search)
    }

    override suspend fun addWatchlistSymbol(params: WatchlistSymbolParamsDto) {
        safeApiCall(json) {
            val response = api.addWatchlistSymbol(params)
            if (!response.isSuccessful) throw HttpException(response)
        }
    }

    override suspend fun removeWatchlistSymbol(symbol: String) {
        safeApiCall(json) {
            val response = api.removeWatchlistSymbol(symbol)
            if (!response.isSuccessful) throw HttpException(response)
        }
    }
}
