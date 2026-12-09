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
import com.upper.trading.presentation.features.trade.markets.components.MarketsContent
import com.upper.trading.presentation.features.trade.markets.components.bottomsheet.MarketFilterBottomSheet
import com.upper.trading.presentation.features.trade.markets.components.MarketsLoadingContent
import com.upper.trading.presentation.features.trade.markets.components.previewMarketTickers
import com.upper.trading.presentation.base.ContentStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MarketsRoute(
    modifier: Modifier = Modifier,
    viewModel: MarketsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppState.current.snackbar
    val focusManager = LocalFocusManager.current

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is MarketsEffect.ShowInfo -> snackbar.showInfo(title = effect.title)
        }
    }

    MarketsScreen(
        state = state,
        onIntent = { intent ->
            if (intent is MarketsIntent.CategoryTabClick || intent is MarketsIntent.AssetClick ||
                intent == MarketsIntent.FilterClick || intent == MarketsIntent.RetryClick
            ) {
                focusManager.clearFocus()
            }
            viewModel.onIntent(intent)
        },
        modifier = modifier,
    )
    if (state.isFilterOpen) {
        MarketFilterBottomSheet(filter = state.filter, sort = state.sort, onIntent = viewModel::onIntent)
    }
}

@Composable
internal fun MarketsScreen(
    state: MarketsState,
    onIntent: (MarketsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.listStatus == ContentStatus.InitialLoading) {
        MarketsLoadingContent(modifier)
    } else {
        MarketsContent(state, onIntent, modifier)
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketsLoading() {
    TradingPreview {
        MarketsScreen(state = MarketsState(), onIntent = {})
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketsContent() {
    TradingPreview {
        MarketsScreen(
            state = MarketsState(
                listStatus = ContentStatus.Ready,
                tickerCache = mapOf(MarketsState.Category.Cryptocurrency to mapOf("" to previewMarketTickers)),
            ),
            onIntent = {},
        )
    }
}
