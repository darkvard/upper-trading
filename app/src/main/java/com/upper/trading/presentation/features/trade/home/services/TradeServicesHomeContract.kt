package com.upper.trading.presentation.features.trade.home.services

import androidx.compose.runtime.Immutable
import com.upper.trading.domain.model.TradeMarketCapability
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState
import kotlinx.collections.immutable.toPersistentList

@Immutable
internal data class TradeServicesHomeState(
    val selectedCategory: TradeMarketsHomeState.Category = TradeMarketsHomeState.Category.All,
    val overviewStatus: ContentStatus = ContentStatus.InitialLoading,
    val overview: TradeServicesOverview? = null,
    val refreshStatus: ContentStatus? = null,
) : UiState {
    val isOverviewLoading: Boolean
        get() = overview == null && overviewStatus.isLoading()

    val isCategoryTabsLoading: Boolean
        get() = isOverviewLoading && overviewStatus == ContentStatus.InitialLoading
}

internal enum class MarketMonitorType { MARKET_DEPTH, VOLATILITY, VOLUME, SESSIONS }

internal sealed interface TradeServicesHomeIntent : UiIntent {
    data class CategoryTabClick(val category: TradeMarketsHomeState.Category) : TradeServicesHomeIntent
    data object MarketBreadthInfoClick : TradeServicesHomeIntent
    data class MonitorClick(val monitor: MarketMonitorType) : TradeServicesHomeIntent
    data class HighlightClick(val instrumentId: String) : TradeServicesHomeIntent
    data object SeeAllHighlightsClick : TradeServicesHomeIntent
    data object RetryClick : TradeServicesHomeIntent
    data object Refresh : TradeServicesHomeIntent
}

internal sealed interface TradeServicesHomeEffect : UiEffect {
    data object ShowMarketBreadthTooltip : TradeServicesHomeEffect
    data class OpenInstrumentDetail(val instrumentId: String) : TradeServicesHomeEffect
    data class OpenMarketMonitor(
        val monitor: MarketMonitorType,
        val category: TradeTickerCategory,
    ) : TradeServicesHomeEffect

    data class OpenActivityScreener(val category: TradeTickerCategory) : TradeServicesHomeEffect
}

internal fun TradeMarketsHomeState.Category.toTickerCategory(): TradeTickerCategory = tickerCategory

internal val servicesCategories = TradeMarketsHomeState.Category.entries
    .filterNot { it == TradeMarketsHomeState.Category.Favorites }
    .toPersistentList()

internal fun Set<TradeMarketCapability>.supports(capability: TradeMarketCapability): Boolean =
    capability in this
