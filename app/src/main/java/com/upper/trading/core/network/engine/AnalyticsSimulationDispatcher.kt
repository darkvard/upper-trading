package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockAnalyticsData
import okhttp3.Request
import javax.inject.Inject

class AnalyticsSimulationDispatcher @Inject constructor() {

    fun dispatch(request: Request): SimulationResult? = when {
        request.matchesSimulationRoute("GET", "analytics", "market-index") ->
            SimulationResult(200, MockAnalyticsData.GET_ANALYTICS_MARKET_INDEX)

        request.matchesSimulationRoute("GET", "analytics", "articles") ->
            SimulationResult(200, when (request.url.queryParameter("category") to request.url.queryParameter("cursor")) {
                "NEWS" to null -> MockAnalyticsData.LIST_ANALYTICS_NEWS
                "ARTICLES" to "mock-articles-page-2" -> MockAnalyticsData.LIST_ANALYTICS_ARTICLE_PAGE_TWO
                null to "mock-articles-page-2" -> MockAnalyticsData.LIST_ANALYTICS_ARTICLE_PAGE_TWO
                else -> MockAnalyticsData.LIST_ANALYTICS_ARTICLES
            })

        else -> null
    }
}
