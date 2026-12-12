@file:OptIn(ExperimentalMaterial3Api::class)

package com.upper.trading.presentation.features.trade.home.services

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.TradeDataCoverage
import com.upper.trading.domain.model.TradeMarketBreadth
import com.upper.trading.domain.model.TradeMarketCapability
import com.upper.trading.domain.model.TradePriceReferencePolicy
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.tab.AppTabLayout
import com.upper.trading.presentation.features.trade.home.services.components.ActivityHighlightsSection
import com.upper.trading.presentation.features.trade.home.services.components.MarketMonitorsSection
import com.upper.trading.presentation.features.trade.home.services.components.MarketPulseSection
import com.upper.trading.presentation.features.trade.home.services.components.previewHighlights
import kotlinx.coroutines.launch

@Composable
internal fun TradeServicesHomeRoute(
    modifier: Modifier = Modifier,
    onTooltipVisibilityChanged: (Boolean) -> Unit,
    viewModel: TradeServicesHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tooltipState = rememberTooltipState(isPersistent = true)
    val scope = rememberCoroutineScope()
    val reportTooltipVisibility by rememberUpdatedState(onTooltipVisibilityChanged)
    val isTooltipVisible = tooltipState.isVisible

    LaunchedEffect(isTooltipVisible) {
        reportTooltipVisibility(isTooltipVisible)
    }
    DisposableEffect(Unit) {
        onDispose { reportTooltipVisibility(false) }
    }

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            TradeServicesHomeEffect.ShowMarketBreadthTooltip -> scope.launch { tooltipState.show() }
            is TradeServicesHomeEffect.OpenInstrumentDetail -> Unit
            is TradeServicesHomeEffect.OpenMarketMonitor -> Unit
            is TradeServicesHomeEffect.OpenActivityScreener -> Unit
        }
    }

    TradeServicesScreen(
        state = state,
        tooltipState = tooltipState,
        modifier = modifier,
        onIntent = { intent ->
            if (intent is TradeServicesHomeIntent.CategoryTabClick) tooltipState.dismiss()
            viewModel.onIntent(intent)
        },
    )
}

@Composable
internal fun TradeServicesScreen(
    state: TradeServicesHomeState,
    tooltipState: TooltipState,
    onIntent: (TradeServicesHomeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LoadingContent(modifier, enabled = state.isOverviewLoading) { loadingModifier ->
        Column(
            modifier = loadingModifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Box(Modifier.padding(horizontal = 16.dp)) {
                AppTabLayout(
                    selected = state.selectedCategory,
                    isLoading = state.isCategoryTabsLoading,
                    items = servicesCategories,
                    label = { stringResource(it.label) },
                    onSelect = { onIntent(TradeServicesHomeIntent.CategoryTabClick(it)) },
                )
            }

            if (state.overviewStatus == ContentStatus.Failed) {
                ServicesErrorContent(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    onRetry = { onIntent(TradeServicesHomeIntent.RetryClick) },
                )
            } else {
                key(state.selectedCategory) {
                    TradeServicesContent(
                        state = state,
                        tooltipState = tooltipState,
                        onIntent = onIntent,
                    )
                }
            }
        }
    }
}

@Composable
private fun TradeServicesContent(
    state: TradeServicesHomeState,
    tooltipState: TooltipState,
    onIntent: (TradeServicesHomeIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        MarketPulseSection(state.overview?.breadth, tooltipState, onIntent, state.isOverviewLoading)
        MarketMonitorsSection(onIntent, state.isOverviewLoading)
        ActivityHighlightsSection(
            state.overview?.highlights.orEmpty(),
            onIntent,
            state.isOverviewLoading,
        )
        if (state.overviewStatus == ContentStatus.Updating && state.overview != null) LinearProgressIndicator(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun ServicesErrorContent(modifier: Modifier = Modifier, onRetry: () -> Unit) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(stringResource(R.string.services_load_failed))
        Text(
            text = stringResource(R.string.retry),
            modifier = Modifier.clickable(onClick = onRetry),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
internal fun categoryLabel(category: TradeTickerCategory): String = stringResource(
    when (category) {
        TradeTickerCategory.ALL -> R.string.main_all
        TradeTickerCategory.CRYPTO -> R.string.market_category_crypto
        TradeTickerCategory.STOCKS -> R.string.market_category_stocks
        TradeTickerCategory.FOREX -> R.string.market_category_forex
        TradeTickerCategory.INDICES -> R.string.market_category_indices
        TradeTickerCategory.COMMODITIES -> R.string.market_category_commodities
        TradeTickerCategory.FAVORITES -> R.string.main_favorites
    },
)

private fun previewOverview() = TradeServicesOverview(
    category = TradeTickerCategory.ALL,
    updatedAt = "",
    breadth = TradeMarketBreadth(
        TradeTickerCategory.ALL,
        64,
        36,
        12,
        112,
        64,
        36,
        TradePriceReferencePolicy.MIXED_PROVIDER_REFERENCE,
        TradeDataCoverage.TRACKED_UNIVERSE
    ),
    highlights = previewHighlights(),
    capabilities = mapOf(TradeTickerCategory.CRYPTO to setOf(TradeMarketCapability.PRICE_CHANGE)),
)

@ThemePreviews
@Composable
private fun PreviewTradeServicesScreen() {
    TradingPreview {
        TradeServicesScreen(
            state = TradeServicesHomeState(
                overviewStatus = ContentStatus.Ready,
                overview = previewOverview()
            ),
            tooltipState = rememberTooltipState(isPersistent = true),
            onIntent = {},
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeServicesBreadthTooltip() {
    TradingPreview {
        TradeServicesScreen(
            state = TradeServicesHomeState(
                overviewStatus = ContentStatus.Ready,
                overview = previewOverview()
            ),
            tooltipState = rememberTooltipState(initialIsVisible = true, isPersistent = true),
            onIntent = {},
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeServicesLoading() {
    TradingPreview {
        TradeServicesScreen(
            state = TradeServicesHomeState(),
            tooltipState = rememberTooltipState(isPersistent = true),
            onIntent = {},
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeServicesRefreshing() {
    TradingPreview {
        TradeServicesScreen(
            state = TradeServicesHomeState(
                overviewStatus = ContentStatus.Updating,
                refreshStatus = ContentStatus.Updating,
                overview = previewOverview(),
            ),
            tooltipState = rememberTooltipState(),
            onIntent = {},
        )
    }
}
