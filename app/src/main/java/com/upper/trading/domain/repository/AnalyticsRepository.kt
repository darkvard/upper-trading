package com.upper.trading.domain.repository

import com.upper.trading.domain.model.AnalyticsMarketIndex
import com.upper.trading.domain.model.ArticleCategory
import com.upper.trading.domain.model.ArticlePage
import com.upper.trading.domain.model.MarketIndexTimeframe

interface AnalyticsRepository {

    suspend fun getAnalyticsMarketIndex(
        timeframe: MarketIndexTimeframe = MarketIndexTimeframe.YEAR_1
    ): Result<AnalyticsMarketIndex>

    suspend fun listAnalyticsArticles(
        category: ArticleCategory = ArticleCategory.ARTICLES,
        search: String? = null,
        cursor: String? = null
    ): Result<ArticlePage>
}
