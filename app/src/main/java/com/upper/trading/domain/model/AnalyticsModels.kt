package com.upper.trading.domain.model

data class MarketIndexPoint(
    val monthLabel: String = "",
    val value: Double = 0.0,
)

data class AnalyticsMarketIndex(
    val articleName: String = "",
    val currentValueDisplay: String = "",
    val changePercent: Double = 0.0,
    val points: List<MarketIndexPoint> = emptyList(),
)

data class ArticleAuthor(
    val name: String = "",
    val avatarUrl: String = "",
)

data class ArticleItem(
    val id: String = "",
    val category: ArticleCategory,
    val title: String = "",
    val summary: String = "",
    val coverIcon: String = "",
    val isHighlighted: Boolean = false,
    val author: ArticleAuthor,
    val publishedAt: String = "",
)

data class ArticlePage(
    val nextCursor: String? = null,
    val items: List<ArticleItem> = emptyList(),
)

enum class MarketIndexTimeframe {
    MONTH_1,
    MONTH_6,
    YEAR_1,
}

enum class ArticleCategory {
    ARTICLES,
    NEWS,
}
