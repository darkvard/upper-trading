package com.upper.trading.data.repository

import com.upper.trading.core.network.util.tradingResult
import com.upper.trading.data.remote.datasource.AnalyticsRemoteDataSource
import com.upper.trading.data.remote.dto.analytics.toDomain
import com.upper.trading.domain.model.AnalyticsMarketIndex
import com.upper.trading.domain.model.ArticleCategory
import com.upper.trading.domain.model.ArticlePage
import com.upper.trading.domain.model.MarketIndexTimeframe
import com.upper.trading.domain.repository.AnalyticsRepository
import javax.inject.Inject

class AnalyticsRepositoryImpl @Inject constructor(
    private val remote: AnalyticsRemoteDataSource
) : AnalyticsRepository {

    override suspend fun getAnalyticsMarketIndex(
        timeframe: MarketIndexTimeframe
    ): Result<AnalyticsMarketIndex> = tradingResult {
        remote.getAnalyticsMarketIndex(timeframe).toDomain()
    }

    override suspend fun listAnalyticsArticles(
        category: ArticleCategory,
        search: String?,
        cursor: String?
    ): Result<ArticlePage> = tradingResult {
        remote.listAnalyticsArticles(category, search, cursor).toDomain()
    }
}
