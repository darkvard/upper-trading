package com.upper.trading.presentation.features.trade.markets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.components.tab.AppTabLayout
import com.upper.trading.presentation.features.trade.markets.components.MarketSearchFilter
import com.upper.trading.presentation.features.trade.markets.components.MarketTickerList
import com.upper.trading.presentation.features.trade.markets.components.bottomsheet.TradeMarketFilterBottomSheet
import com.upper.trading.presentation.features.trade.markets.components.previewMarketTickers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TradeMarketsRoute(
    modifier: Modifier = Modifier,
    viewModel: TradeMarketsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppState.current.snackbar
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    var resetScrollAfterClear by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(resetScrollAfterClear, state.searchQuery, state.listStatus) {
        if (resetScrollAfterClear && state.searchQuery.isEmpty() && state.listStatus == ContentStatus.Ready) {
            listState.requestScrollToItem(0)
            resetScrollAfterClear = false
        }
    }

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is TradeMarketsEffect.ShowInfo -> snackbar.showInfo(title = effect.title)
        }
    }

    TradeMarketsScreen(
        state = state,
        onIntent = { intent ->
            if (intent is TradeMarketsIntent.SearchQueryChanged) resetScrollAfterClear = false
            if (intent is TradeMarketsIntent.CategoryTabClick || intent is TradeMarketsIntent.AssetClick ||
                intent == TradeMarketsIntent.FilterClick || intent == TradeMarketsIntent.RetryClick
            ) {
                focusManager.clearFocus()
            }
            viewModel.onIntent(intent)
        },
        modifier = modifier,
        listState = listState,
        onClearQuery = {
            resetScrollAfterClear = true
            viewModel.onIntent(TradeMarketsIntent.SearchQueryChanged(""))
        },
    )
    if (state.isFilterOpen) {
        TradeMarketFilterBottomSheet(
            filter = state.filter,
            sort = state.sort,
            onIntent = viewModel::onIntent
        )
    }
}

@Composable
internal fun TradeMarketsScreen(
    state: TradeMarketsState,
    onIntent: (TradeMarketsIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    onClearQuery: () -> Unit = { onIntent(TradeMarketsIntent.SearchQueryChanged("")) },
) {
    val isInitialLoading = state.listStatus == ContentStatus.InitialLoading
    LoadingContent(modifier, enabled = isInitialLoading) { loadingModifier ->
        Column(
            modifier = loadingModifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppTabLayout(
                isLoading = isInitialLoading,
                items = TradeMarketsState.Category.entries,
                selected = state.selectedCategory,
                onSelect = { onIntent(TradeMarketsIntent.CategoryTabClick(it)) },
                label = { stringResource(it.label) },
            )
            MarketSearchFilter(
                isLoading = isInitialLoading,
                query = state.searchQuery,
                onQueryChanged = { onIntent(TradeMarketsIntent.SearchQueryChanged(it)) },
                onClearQuery = onClearQuery,
                onFilterClick = { onIntent(TradeMarketsIntent.FilterClick) },
            )
            MarketTickerList(state, listState, onIntent)
        }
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
                tickerCache = mapOf(TradeMarketsState.Category.All to mapOf("" to previewMarketTickers)),
            ),
            onIntent = {},
        )
    }
}


@ThemePreviews
@Composable
private fun PreviewTradeMarketsContentLoading() {
    TradingPreview {
        TradeMarketsScreen(
            state = TradeMarketsState(listStatus = ContentStatus.Updating),
            onIntent = {},
        )
    }
}
