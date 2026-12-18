@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.upper.trading.presentation.features.trade.detail.markets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.features.trade.detail.markets.components.TradeMarketsDetailContent
import com.upper.trading.presentation.features.trade.detail.markets.components.TradeMarketsDetailHeader
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
internal fun TradeMarketsDetailRoute(
    symbolId: String,
    symbol: String,
    initialIsFavorite: Boolean,
    onBackClick: () -> Unit,
    onExpandChartClick: (symbol: String, range: ChartRange, chartType: ChartType) -> Unit,
    onTransactionClick: (symbol: String) -> Unit,
    viewModel: TradeMarketsDetailViewModel = hiltViewModel(
        creationCallback = { factory: TradeMarketsDetailViewModel.Factory ->
            factory.create(symbolId, symbol, initialIsFavorite)
        },
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            TradeMarketsDetailEffect.NavigateToBack -> onBackClick()
            is TradeMarketsDetailEffect.NavigateToCandleChartDetail ->
                onExpandChartClick(effect.symbol, effect.range, effect.chartType)
            is TradeMarketsDetailEffect.NavigateToTradingTerminal ->
                onTransactionClick(effect.symbol)
        }
    }
    TradeMarketsDetailScreen(state, onBackClick, viewModel::onIntent)
}

@Composable
internal fun TradeMarketsDetailScreen(
    state: TradeMarketsDetailState,
    onBackClick: () -> Unit,
    onIntent: (TradeMarketsDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var parentScrollInProgress by remember { mutableStateOf(false) }
    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { parentScrollInProgress = it }
    }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TradeMarketsDetailHeader(
                model = state.instrument,
                isLoading = state.isLoading && state.chart.candles.isEmpty(),
                onBackClick = onBackClick,
                onIntent = onIntent,
                modifier = Modifier.padding(16.dp),
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp,
            ) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    AppPrimaryButton(
                        text = stringResource(R.string.main_trade),
                        onClick = { onIntent(TradeMarketsDetailIntent.OnTradeClick) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        enabled = !state.isLoading && state.instrument.canTrade,
                        color = MaterialTheme.colorScheme.primary,
                        height = 48.dp,
                        shape = MaterialTheme.shapes.medium,
                        textStyle = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    ) { paddingValues ->
        LoadingContent(
            modifier = Modifier.padding(paddingValues),
            enabled = state.isLoading && state.chart.candles.isEmpty(),
        ) { loadingModifier ->
            CompositionLocalProvider(LocalOverscrollFactory provides null) {
                Column(
                    modifier = loadingModifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(vertical = 0.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TradeMarketsDetailContent(
                        state,
                        onIntent,
                        parentScrollInProgress = parentScrollInProgress,
                    )
                    if (state.errorMessage != null && state.chart.candles.isEmpty()) {
                        AppPrimaryButton(
                            text = stringResource(R.string.market_detail_retry),
                            onClick = { onIntent(TradeMarketsDetailIntent.OnRetryClick) },
                        )
                    }
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketsDetailScreen() {
    TradingPreview {
        TradeMarketsDetailScreen(
            state = TradeMarketsDetailState(),
            onBackClick = {},
            onIntent = {},
        )
    }
}
