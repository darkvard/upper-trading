package com.upper.trading.presentation.features.trade.home.markets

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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.tab.AppTabLayout
import com.upper.trading.presentation.features.trade.home.markets.components.MarketSearchFilter
import com.upper.trading.presentation.features.trade.home.markets.components.MarketTickerList
import com.upper.trading.presentation.features.trade.home.markets.components.bottomsheet.TradeMarketFilterBottomSheet
import com.upper.trading.presentation.features.trade.home.markets.components.previewMarketTickers
import kotlinx.collections.immutable.toPersistentList

private val marketCategoryTabs = TradeMarketsHomeState.Category.entries.toPersistentList()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TradeMarketsHomeRoute(
    onOpenMarketDetail: (symbolId: String, symbol: String, isFavorite: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TradeMarketsHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onScreenResumed()
    }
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
            is TradeMarketsHomeEffect.OpenMarketDetail ->
                onOpenMarketDetail(effect.symbolId, effect.symbol, effect.isFavorite)
        }
    }

    TradeMarketsScreen(
        state = state,
        onIntent = { intent ->
            if (intent is TradeMarketsHomeIntent.SearchQueryChanged) resetScrollAfterClear = false
            if (intent is TradeMarketsHomeIntent.CategoryTabClick || intent is TradeMarketsHomeIntent.AssetClick ||
                intent == TradeMarketsHomeIntent.FilterClick || intent == TradeMarketsHomeIntent.RetryClick
            ) {
                focusManager.clearFocus()
            }
            viewModel.onIntent(intent)
        },
        modifier = modifier,
        listState = listState,
        onClearQuery = {
            resetScrollAfterClear = true
            viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged(""))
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
    state: TradeMarketsHomeState,
    onIntent: (TradeMarketsHomeIntent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    onClearQuery: () -> Unit = { onIntent(TradeMarketsHomeIntent.SearchQueryChanged("")) },
) {
    val isInitialLoading = state.listStatus == ContentStatus.InitialLoading
    LoadingContent(modifier, enabled = isInitialLoading) { loadingModifier ->
        Column(
            modifier = loadingModifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppTabLayout(
                isLoading = isInitialLoading,
                items = marketCategoryTabs,
                selected = state.selectedCategory,
                onSelect = { onIntent(TradeMarketsHomeIntent.CategoryTabClick(it)) },
                label = { stringResource(it.label) },
            )
            MarketSearchFilter(
                isLoading = isInitialLoading,
                query = state.searchQuery,
                onQueryChanged = { onIntent(TradeMarketsHomeIntent.SearchQueryChanged(it)) },
                onClearQuery = onClearQuery,
                onFilterClick = { onIntent(TradeMarketsHomeIntent.FilterClick) },
            )
            MarketTickerList(state, listState, onIntent)
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketsLoading() {
    TradingPreview {
        TradeMarketsScreen(state = TradeMarketsHomeState(), onIntent = {})
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketsContent() {
    TradingPreview {
        TradeMarketsScreen(
            state = TradeMarketsHomeState(
                listStatus = ContentStatus.Ready,
                tickerCache = mapOf(TradeMarketsHomeState.Category.All to mapOf("" to previewMarketTickers)),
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
            state = TradeMarketsHomeState(listStatus = ContentStatus.Updating),
            onIntent = {},
        )
    }
}
