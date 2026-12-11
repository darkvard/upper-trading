package com.upper.trading.presentation.features.trade.services

import androidx.compose.runtime.Immutable
import com.upper.trading.domain.model.TradeMarketCapability
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import com.upper.trading.presentation.features.trade.markets.TradeMarketsState

@Immutable
internal data class TradeServicesState(
    val selectedCategory: TradeMarketsState.Category = TradeMarketsState.Category.All,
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

internal sealed interface TradeServicesIntent : UiIntent {
    data class CategoryTabClick(val category: TradeMarketsState.Category) : TradeServicesIntent
    data object MarketBreadthInfoClick : TradeServicesIntent
    data class MonitorClick(val monitor: MarketMonitorType) : TradeServicesIntent
    data class HighlightClick(val instrumentId: String) : TradeServicesIntent
    data object SeeAllHighlightsClick : TradeServicesIntent
    data object RetryClick : TradeServicesIntent
    data object Refresh : TradeServicesIntent
}

internal sealed interface TradeServicesEffect : UiEffect {
    data object ShowMarketBreadthTooltip : TradeServicesEffect
    data class OpenInstrumentDetail(val instrumentId: String) : TradeServicesEffect
    data class OpenMarketMonitor(
        val monitor: MarketMonitorType,
        val category: TradeTickerCategory,
    ) : TradeServicesEffect

    data class OpenActivityScreener(val category: TradeTickerCategory) : TradeServicesEffect
}

internal fun TradeMarketsState.Category.toTickerCategory(): TradeTickerCategory = tickerCategory

internal val servicesCategories = TradeMarketsState.Category.entries.filterNot {
    it == TradeMarketsState.Category.Favorites
}

internal fun Set<TradeMarketCapability>.supports(capability: TradeMarketCapability): Boolean =
    capability in this
