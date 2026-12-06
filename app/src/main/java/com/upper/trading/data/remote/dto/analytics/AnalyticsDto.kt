package com.upper.trading.data.remote.dto.analytics

import com.upper.trading.domain.model.AnalyticsMarketIndex
import com.upper.trading.domain.model.ArticleAuthor
import com.upper.trading.domain.model.ArticleCategory
import com.upper.trading.domain.model.ArticleItem
import com.upper.trading.domain.model.ArticlePage
import com.upper.trading.domain.model.MarketIndexPoint
import com.upper.trading.domain.model.MarketIndexTimeframe
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MarketIndexPointDto(
    @SerialName("month_label")
    val monthLabel: String = "",
    val value: Double = 0.0,
)

@Serializable
data class AnalyticsMarketIndexDto(
    @SerialName("article_name")
    val articleName: String = "",
    @SerialName("current_value_display")
    val currentValueDisplay: String = "",
    @SerialName("change_percent")
    val changePercent: Double = 0.0,
    val points: List<MarketIndexPointDto> = emptyList(),
)

@Serializable
data class ArticleAuthorDto(
    val name: String = "",
    @SerialName("avatar_url")
    val avatarUrl: String = "",
)

@Serializable
data class ArticleItemDto(
    val id: String = "",
    val category: ArticleCategoryDto,
    val title: String = "",
    val summary: String = "",
    @SerialName("cover_icon")
    val coverIcon: String = "",
    @SerialName("is_highlighted")
    val isHighlighted: Boolean = false,
    val author: ArticleAuthorDto,
    @SerialName("published_at")
    val publishedAt: String = "",
)

@Serializable
data class ArticlePageDto(
    @SerialName("next_cursor")
    val nextCursor: String? = null,
    val items: List<ArticleItemDto> = emptyList(),
)

@Serializable
enum class MarketIndexTimeframeDto {
    @SerialName("1M")
    MONTH_1,
    @SerialName("6M")
    MONTH_6,
    @SerialName("1Y")
    YEAR_1,
}

@Serializable
enum class ArticleCategoryDto {
    ARTICLES,
    NEWS,
}

internal fun MarketIndexPointDto.toDomain(): MarketIndexPoint = MarketIndexPoint(
    monthLabel = monthLabel,
    value = value
)

internal fun AnalyticsMarketIndexDto.toDomain(): AnalyticsMarketIndex = AnalyticsMarketIndex(
    articleName = articleName,
    currentValueDisplay = currentValueDisplay,
    changePercent = changePercent,
    points = points.map { it.toDomain() }
)

internal fun ArticleAuthorDto.toDomain(): ArticleAuthor = ArticleAuthor(
    name = name,
    avatarUrl = avatarUrl
)

internal fun ArticleItemDto.toDomain(): ArticleItem = ArticleItem(
    id = id,
    category = category.toDomain(),
    title = title,
    summary = summary,
    coverIcon = coverIcon,
    isHighlighted = isHighlighted,
    author = author.toDomain(),
    publishedAt = publishedAt
)

internal fun ArticlePageDto.toDomain(): ArticlePage = ArticlePage(
    nextCursor = nextCursor,
    items = items.map { it.toDomain() }
)

internal fun ArticleCategoryDto.toDomain(): ArticleCategory = ArticleCategory.valueOf(name)
