@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.upper.trading.presentation.features.trade.services

import com.upper.trading.presentation.features.trade.services.components.MarketPulseSection
import com.upper.trading.presentation.features.trade.services.components.MarketMonitorsSection
import com.upper.trading.presentation.features.trade.services.components.ActivityHighlightsSection
import com.upper.trading.presentation.features.trade.services.components.TradeServicesLoadingContent
import com.upper.trading.presentation.features.trade.services.components.previewHighlights
import androidx.compose.foundation.clickable
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TooltipState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.TradeMarketBreadth
import com.upper.trading.domain.model.TradeMarketCapability
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.presentation.base.ContentStatus
import com.upper.trading.presentation.components.tab.AppTabLayout
import kotlinx.coroutines.launch

@Composable
internal fun TradeServicesRoute(
    modifier: Modifier = Modifier,
    onTooltipVisibilityChanged: (Boolean) -> Unit,
    viewModel: TradeServicesViewModel = hiltViewModel(),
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
            TradeServicesEffect.ShowMarketBreadthTooltip -> scope.launch { tooltipState.show() }
            is TradeServicesEffect.OpenInstrumentDetail -> Unit
            is TradeServicesEffect.OpenMarketMonitor -> Unit
            is TradeServicesEffect.OpenActivityScreener -> Unit
        }
    }

    TradeServicesScreen(
        state = state,
        tooltipState = tooltipState,
        modifier = modifier,
        onIntent = { intent ->
            if (intent is TradeServicesIntent.CategoryTabClick) tooltipState.dismiss()
            viewModel.onIntent(intent)
        },
    )
}

@Composable
internal fun TradeServicesScreen(
    state: TradeServicesState,
    tooltipState: TooltipState,
    onIntent: (TradeServicesIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Box(Modifier.padding(horizontal = 16.dp)) {
            AppTabLayout(
                selected = state.selectedCategory,
                items = servicesCategories,
                label = { stringResource(it.label) },
                onSelect = { onIntent(TradeServicesIntent.CategoryTabClick(it)) },
            )
        }

        when (state.overviewStatus) {
            ContentStatus.InitialLoading -> {
                TradeServicesLoadingContent()
            }
            ContentStatus.Failed -> {
                ServicesErrorContent(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onRetry = { onIntent(TradeServicesIntent.RetryClick) },
                )
            }
            ContentStatus.Ready, ContentStatus.Updating -> {
                if (state.overview == null) {
                    TradeServicesLoadingContent()
                } else {
                    TradeServicesContent(
                        overview = state.overview,
                        tooltipState = tooltipState,
                        onIntent = onIntent,
                        isUpdating = state.overviewStatus == ContentStatus.Updating,
                    )
                }
            }
        }
    }
}

@Composable
private fun TradeServicesContent(
    overview: TradeServicesOverview,
    tooltipState: TooltipState,
    onIntent: (TradeServicesIntent) -> Unit,
    isUpdating: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        MarketPulseSection(overview.breadth, tooltipState, onIntent)
        MarketMonitorsSection(onIntent)
        ActivityHighlightsSection(overview.highlights, onIntent)
        if (isUpdating) LinearProgressIndicator(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}

@Composable
internal fun SectionColumn(
    title: String,
    action: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(),
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            action?.invoke()
        }
        content()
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
        com.upper.trading.domain.model.TradePriceReferencePolicy.MIXED_PROVIDER_REFERENCE,
        com.upper.trading.domain.model.TradeDataCoverage.TRACKED_UNIVERSE
    ),
    highlights = previewHighlights(),
    capabilities = mapOf(TradeTickerCategory.CRYPTO to setOf(TradeMarketCapability.PRICE_CHANGE)),
)

@ThemePreviews
@Composable
private fun PreviewTradeServicesScreen() {
    TradingPreview {
        TradeServicesScreen(
            state = TradeServicesState(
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
            state = TradeServicesState(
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
            state = TradeServicesState(),
            tooltipState = rememberTooltipState(isPersistent = true),
            onIntent = {},
        )
    }
}
