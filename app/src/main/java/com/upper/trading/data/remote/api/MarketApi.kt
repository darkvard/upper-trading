package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.market.TradingSymbolCandleDto
import com.upper.trading.data.remote.dto.market.TradingSymbolDetailDto
import com.upper.trading.data.remote.dto.market.MarketTradeDto
import com.upper.trading.data.remote.dto.market.OrderBookSnapshotDto
import com.upper.trading.data.remote.dto.market.ServicesOverviewDto
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.data.remote.dto.market.TradingSymbolRuleDto
import com.upper.trading.data.remote.dto.market.WatchlistSymbolParamsDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MarketApi {

    @GET("markets/services/overview")
    suspend fun getServicesOverview(
        @Query("category") category: String,
    ): ServicesOverviewDto

    @GET("markets/symbols")
    suspend fun listTradingSymbolRules(): List<TradingSymbolRuleDto>

    @GET("markets/tickers")
    suspend fun listMarketTickers(
        @Query("category") category: String,
        @Query("search") search: String?
    ): List<TradingSymbolTickerDto>

    @POST("markets/watchlist")
    suspend fun addWatchlistSymbol(
        @Body params: WatchlistSymbolParamsDto
    ): Response<Unit>

    @DELETE("markets/watchlist/{symbol}")
    suspend fun removeWatchlistSymbol(
        @Path("symbol") symbol: String
    ): Response<Unit>

    @GET("markets/symbols/{symbol}/candles")
    suspend fun getSymbolCandles(
        @Path("symbol") symbol: String,
        @Query("interval") interval: String,
        @Query("limit") limit: Int,
        @Query("range") range: String? = null,
    ): List<TradingSymbolCandleDto>

    @GET("markets/symbols/{symbol}/detail")
    suspend fun getMarketDetail(
        @Path("symbol") symbol: String,
        @Query("interval") interval: String,
        @Query("limit") limit: Int,
        @Query("depth") depth: Int,
        @Query("trades_limit") tradesLimit: Int,
        @Query("range") range: String? = null,
    ): TradingSymbolDetailDto

    @GET("markets/symbols/{symbol}/orderbook")
    suspend fun getSymbolOrderBook(
        @Path("symbol") symbol: String,
        @Query("depth") depth: Int
    ): OrderBookSnapshotDto

    @GET("markets/symbols/{symbol}/trades")
    suspend fun getSymbolRecentTrades(
        @Path("symbol") symbol: String,
        @Query("limit") limit: Int
    ): List<MarketTradeDto>
}
