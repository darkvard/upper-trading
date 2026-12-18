package com.upper.trading.presentation.features.trade.home.markets

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.upper.trading.R
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import com.upper.trading.presentation.model.ContentStatus

@Immutable
internal data class TradeMarketsHomeState(
    val listStatus: ContentStatus = ContentStatus.InitialLoading,
    val selectedCategory: Category = Category.All,
    val searchQuery: String = "",
    val isFilterOpen: Boolean = false,
    val filter: Filter = Filter.All,
    val sort: Sort = Sort.Default,
    val favoriteStates: Map<String, Boolean> = emptyMap(),
    val tickerCache: Map<Category, Map<String, List<TickerRow>>> = emptyMap(),
) : UiState {
    @Immutable
    data class TickerRow(
        val id: String,
        val symbol: String,
        val baseAsset: String,
        val name: String,
        val localFiatDisplay: String,
        val lastPrice: String,
        val quoteAsset: String,
        val change24HPercent: Double,
        val isHot: Boolean,
        val isFavorite: Boolean,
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


    enum class Category(@param:StringRes val label: Int, val tickerCategory: TradeTickerCategory) {
        All(R.string.main_all, TradeTickerCategory.ALL),
        Crypto(R.string.market_category_crypto, TradeTickerCategory.CRYPTO),
        Stocks(R.string.market_category_stocks, TradeTickerCategory.STOCKS),
        Forex(R.string.market_category_forex, TradeTickerCategory.FOREX),
        Indices(R.string.market_category_indices, TradeTickerCategory.INDICES),
        Commodities(R.string.market_category_commodities, TradeTickerCategory.COMMODITIES),
        Favorites(R.string.main_favorites, TradeTickerCategory.FAVORITES),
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
        get() = tickerCache[selectedCategory]?.get(searchQuery.trim()).orEmpty().map { row ->
            row.copy(isFavorite = favoriteStates[row.id] ?: row.isFavorite)
        }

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

internal sealed interface TradeMarketsHomeIntent : UiIntent {
    data class CategoryTabClick(val category: TradeMarketsHomeState.Category) : TradeMarketsHomeIntent
    data class SearchQueryChanged(val value: String) : TradeMarketsHomeIntent
    data object FilterClick : TradeMarketsHomeIntent
    data object FilterDismiss : TradeMarketsHomeIntent
    data class FilterSelected(val filter: TradeMarketsHomeState.Filter) : TradeMarketsHomeIntent
    data class SortSelected(val sort: TradeMarketsHomeState.Sort) : TradeMarketsHomeIntent
    data object FilterReset : TradeMarketsHomeIntent
    data object RetryClick : TradeMarketsHomeIntent
    data class AssetClick(val symbolId: String, val symbol: String) : TradeMarketsHomeIntent
}

internal sealed interface TradeMarketsHomeEffect : UiEffect {
    data class OpenMarketDetail(val symbolId: String, val symbol: String, val isFavorite: Boolean) : TradeMarketsHomeEffect
}
