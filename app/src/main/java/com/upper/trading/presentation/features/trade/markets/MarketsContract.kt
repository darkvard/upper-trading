package com.upper.trading.presentation.features.trade.markets

import com.upper.trading.presentation.base.ContentStatus
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

internal data class MarketsState(
    val contentStatus: ContentStatus = ContentStatus.Loading,
    val selectedCategory: Category = Category.Cryptocurrency,
    val searchQuery: String = "",
    val isFilterOpen: Boolean = false,
    val assets: List<Asset> = emptyList()
) : UiState {
    enum class Category { All, Cryptocurrency, Favorites }

    data class Asset(
        val symbol: String,
        val name: String,
        val priceDisplay: String,
        val changeDisplay: String,
        val changeDirection: ChangeDirection
    )

    enum class ChangeDirection { Up, Down, Flat }
}

internal sealed interface MarketsIntent : UiIntent {
    data class CategoryTabClick(val category: MarketsState.Category) : MarketsIntent
    data class SearchQueryChanged(val value: String) : MarketsIntent
    data object FilterClick : MarketsIntent
    data object FilterDismiss : MarketsIntent
    data class AssetClick(val symbol: String) : MarketsIntent
}

internal sealed interface MarketsEffect : UiEffect {
    data class OpenTradingDetail(val symbol: String) : MarketsEffect
}
