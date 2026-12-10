package com.upper.trading.presentation.features.trade.markets

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.TickerCategory
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import com.upper.trading.presentation.base.ContentStatus

internal data class MarketsState(
    val listStatus: ContentStatus = ContentStatus.InitialLoading,
    val selectedCategory: Category = Category.Cryptocurrency,
    val searchQuery: String = "",
    val isFilterOpen: Boolean = false,
    val filter: Filter = Filter.All,
    val sort: Sort = Sort.Default,
    val tickerCache: Map<Category, Map<String, List<TickerRow>>> = emptyMap(),
) : UiState {
    @Immutable
    data class TickerRow(
        val symbol: String,
        val baseAsset: String,
        val name: String,
        val localFiatDisplay: String,
        val lastPrice: String,
        val quoteAsset: String,
        val change24HPercent: Double,
        val isHot: Boolean,
        val icon: TickerIcon,
    ) {
        val changeDirection: ChangeDirection
            get() = when {
                change24HPercent > 0.0 -> ChangeDirection.Up
                change24HPercent < 0.0 -> ChangeDirection.Down
                else -> ChangeDirection.Flat
            }
    }

    sealed interface TickerIcon {
        data class Resource(@param:DrawableRes val id: Int) : TickerIcon

        data class Letter(
            val value: String,
            val colorArgb: Long,
        ) : TickerIcon
    }


    enum class Category(@param:StringRes val label: Int, val tickerCategory: TickerCategory) {
        All(R.string.main_all, TickerCategory.ALL),
        Cryptocurrency(R.string.market_category_crypto, TickerCategory.CRYPTO),
        Stocks(R.string.market_category_stocks, TickerCategory.STOCKS),
        Forex(R.string.market_category_forex, TickerCategory.FOREX),
        Indices(R.string.market_category_indices, TickerCategory.INDICES),
        Commodities(R.string.market_category_commodities, TickerCategory.COMMODITIES),
        Favorites(R.string.main_favorites, TickerCategory.FAVORITES),
    }

    enum class Filter(@param:StringRes val label: Int) {
        All(R.string.main_all),
        Gainers(R.string.market_filter_gainers),
        Losers(R.string.market_filter_losers),
        Hot(R.string.market_filter_hot),
    }

    enum class Sort(@param:StringRes val label: Int) {
        Default(R.string.market_sort_default),
        NameAscending(R.string.market_sort_name_ascending),
        NameDescending(R.string.market_sort_name_descending),
        ChangeDescending(R.string.market_sort_change_descending),
        ChangeAscending(R.string.market_sort_change_ascending),
    }

    enum class ChangeDirection { Up, Down, Flat }

    val assets: List<TickerRow>
        get() = tickerCache[selectedCategory]?.get(searchQuery.trim()).orEmpty()

    val visibleAssets: List<TickerRow>
        get() {
            val filtered = when (filter) {
                Filter.All -> assets
                Filter.Gainers -> assets.filter { it.changeDirection == ChangeDirection.Up }
                Filter.Losers -> assets.filter { it.changeDirection == ChangeDirection.Down }
                Filter.Hot -> assets.filter { it.isHot }
            }
            return when (sort) {
                Sort.Default -> filtered
                Sort.NameAscending ->
                    filtered.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
                Sort.NameDescending ->
                    filtered.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER.reversed()) { it.name })
                Sort.ChangeDescending -> filtered.sortedByDescending { it.change24HPercent }
                Sort.ChangeAscending -> filtered.sortedBy { it.change24HPercent }
            }
        }
}

internal sealed interface MarketsIntent : UiIntent {
    data class CategoryTabClick(val category: MarketsState.Category) : MarketsIntent
    data class SearchQueryChanged(val value: String) : MarketsIntent
    data object FilterClick : MarketsIntent
    data object FilterDismiss : MarketsIntent
    data class FilterSelected(val filter: MarketsState.Filter) : MarketsIntent
    data class SortSelected(val sort: MarketsState.Sort) : MarketsIntent
    data object FilterReset : MarketsIntent
    data object RetryClick : MarketsIntent
    data class AssetClick(val symbol: String) : MarketsIntent
}

internal sealed interface MarketsEffect : UiEffect {
    data class ShowInfo(val title: UiText) : MarketsEffect
}
