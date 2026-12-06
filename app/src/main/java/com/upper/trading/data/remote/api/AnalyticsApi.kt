package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.analytics.AnalyticsMarketIndexDto
import com.upper.trading.data.remote.dto.analytics.ArticlePageDto
import retrofit2.http.GET
import retrofit2.http.Query

interface AnalyticsApi {

    @GET("analytics/market-index")
    suspend fun getAnalyticsMarketIndex(
        @Query("timeframe") timeframe: String
    ): AnalyticsMarketIndexDto

    @GET("analytics/articles")
    suspend fun listAnalyticsArticles(
        @Query("category") category: String,
        @Query("search") search: String?,
        @Query("cursor") cursor: String?
    ): ArticlePageDto
}
