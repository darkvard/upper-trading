package com.upper.trading.presentation.features.trade.services

import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

internal data class TradeServicesState(
    val selectedCategory: Category = Category.Current,
    val currentAsset: AssetSummary? = null,
    val orderBookRows: List<QuoteRow> = emptyList(),
    val recentTransactions: List<QuoteRow> = emptyList()
) : UiState {
    enum class Category { Current, All, Cryptocurrency }
    enum class Direction { Buy, Sell }

    data class AssetSummary(
        val symbol: String,
        val name: String,
        val priceDisplay: String,
        val changeDisplay: String
    )

    data class QuoteRow(
        val priceDisplay: String,
        val quantityDisplay: String,
        val totalDisplay: String,
        val direction: Direction
    )
}

internal sealed interface TradeServicesIntent : UiIntent {
    data class CategoryTabClick(val category: TradeServicesState.Category) : TradeServicesIntent
    data object OrderBookSeeAllClick : TradeServicesIntent
    data object RecentTransactionsSeeAllClick : TradeServicesIntent
}

internal sealed interface TradeServicesEffect : UiEffect {
    data class OpenOrderBook(val symbol: String) : TradeServicesEffect
    data class OpenRecentTransactions(val symbol: String) : TradeServicesEffect
}
