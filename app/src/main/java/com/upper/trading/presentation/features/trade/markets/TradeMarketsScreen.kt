package com.upper.trading.presentation.features.trade.markets

import androidx.compose.runtime.Composable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.trade.markets.components.TradeMarketsContent
import com.upper.trading.presentation.features.trade.markets.components.bottomsheet.TradeMarketFilterBottomSheet
import com.upper.trading.presentation.features.trade.markets.components.TradeMarketsLoadingContent
import com.upper.trading.presentation.features.trade.markets.components.previewMarketTickers
import com.upper.trading.presentation.base.ContentStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TradeMarketsRoute(
    modifier: Modifier = Modifier,
    viewModel: TradeMarketsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppState.current.snackbar
    val focusManager = LocalFocusManager.current

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is TradeMarketsEffect.ShowInfo -> snackbar.showInfo(title = effect.title)
        }
    }

    TradeMarketsScreen(
        state = state,
        onIntent = { intent ->
            if (intent is TradeMarketsIntent.CategoryTabClick || intent is TradeMarketsIntent.AssetClick ||
                intent == TradeMarketsIntent.FilterClick || intent == TradeMarketsIntent.RetryClick
            ) {
                focusManager.clearFocus()
            }
            viewModel.onIntent(intent)
        },
        modifier = modifier,
    )
    if (state.isFilterOpen) {
        TradeMarketFilterBottomSheet(filter = state.filter, sort = state.sort, onIntent = viewModel::onIntent)
    }
}

@Composable
internal fun TradeMarketsScreen(
    state: TradeMarketsState,
    onIntent: (TradeMarketsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.listStatus == ContentStatus.InitialLoading) {
        TradeMarketsLoadingContent(modifier)
    } else {
        TradeMarketsContent(state, onIntent, modifier)
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketsLoading() {
    TradingPreview {
        TradeMarketsScreen(state = TradeMarketsState(), onIntent = {})
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketsContent() {
    TradingPreview {
        TradeMarketsScreen(
            state = TradeMarketsState(
                listStatus = ContentStatus.Ready,
                tickerCache = mapOf(TradeMarketsState.Category.Crypto to mapOf("" to previewMarketTickers)),
            ),
            onIntent = {},
        )
    }
}
