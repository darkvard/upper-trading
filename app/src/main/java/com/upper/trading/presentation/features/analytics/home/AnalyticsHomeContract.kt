package com.upper.trading.presentation.features.analytics.home

import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

internal data class AnalyticsHomeState(
    val contentStatus: ContentStatus = ContentStatus.InitialLoading,
    val selectedSection: Section = Section.Articles,
    val chartTitle: String? = null,
    val chartPoints: List<ChartPoint> = emptyList(),
    val isChartExpanded: Boolean = false,
    val searchQuery: String = "",
    val isFilterOpen: Boolean = false,
    val featuredArticle: Article? = null,
    val feed: List<Article> = emptyList()
) : UiState {
    enum class Section { Articles, News }

    data class ChartPoint(val timeMillis: Long, val value: Double)

    data class Article(
        val id: String,
        val title: String,
        val publishedAtDisplay: String,
        val summary: String? = null,
        val thumbnailUrl: String? = null,
        val authorName: String? = null
    )
}

internal sealed interface AnalyticsHomeIntent : UiIntent {
    data class SectionTabClick(val section: AnalyticsHomeState.Section) : AnalyticsHomeIntent
    data object ChartExpandClick : AnalyticsHomeIntent
    data object ChartCollapseClick : AnalyticsHomeIntent
    data class SearchQueryChanged(val value: String) : AnalyticsHomeIntent
    data object FilterClick : AnalyticsHomeIntent
    data object FilterDismiss : AnalyticsHomeIntent
    data class ArticleClick(val id: String) : AnalyticsHomeIntent
    data class ReadClick(val id: String) : AnalyticsHomeIntent
}

internal sealed interface AnalyticsHomeEffect : UiEffect {
    data class OpenArticle(val id: String) : AnalyticsHomeEffect
}
