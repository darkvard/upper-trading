package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.AnalyticsApi
import com.upper.trading.data.remote.dto.analytics.AnalyticsMarketIndexDto
import com.upper.trading.data.remote.dto.analytics.ArticlePageDto
import com.upper.trading.domain.model.ArticleCategory
import com.upper.trading.domain.model.MarketIndexTimeframe
import javax.inject.Inject
import kotlinx.serialization.json.Json

class AnalyticsRemoteDataSource @Inject constructor(
    private val api: AnalyticsApi,
    private val json: Json
) {

    suspend fun getAnalyticsMarketIndex(
        timeframe: MarketIndexTimeframe
    ): AnalyticsMarketIndexDto = safeApiCall(json) {
        api.getAnalyticsMarketIndex(
            when (timeframe) {
                MarketIndexTimeframe.MONTH_1 -> "1M"
                MarketIndexTimeframe.MONTH_6 -> "6M"
                MarketIndexTimeframe.YEAR_1 -> "1Y"
            }
        )
    }

    suspend fun listAnalyticsArticles(
        category: ArticleCategory,
        search: String?,
        cursor: String?
    ): ArticlePageDto = safeApiCall(json) {
        api.listAnalyticsArticles(
            category.name,
            search,
            cursor
        )
    }
}
