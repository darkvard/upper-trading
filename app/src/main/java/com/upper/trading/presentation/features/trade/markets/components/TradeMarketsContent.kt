package com.upper.trading.presentation.features.trade.markets.components

import com.upper.trading.presentation.components.tab.AppTabLayout

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.presentation.base.ContentStatus
import com.upper.trading.R
import com.upper.trading.presentation.components.layout.SkeletonSearchFilter
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.features.trade.markets.TradeMarketsIntent
import com.upper.trading.presentation.features.trade.markets.TradeMarketsState

private val marketSearchControlSize = 48.dp
private val marketRowSpacing = 10.dp

@Composable
internal fun TradeMarketsContent(
    state: TradeMarketsState,
    onIntent: (TradeMarketsIntent) -> Unit,
    modifier: Modifier,
) {
    val listState = rememberLazyListState()
    var resetScrollAfterClear by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(resetScrollAfterClear, state.searchQuery, state.listStatus) {
        if (resetScrollAfterClear && state.searchQuery.isEmpty() && state.listStatus == ContentStatus.Ready) {
            listState.requestScrollToItem(0)
            resetScrollAfterClear = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppTabLayout(
            items = TradeMarketsState.Category.entries,
            selected = state.selectedCategory,
            onSelect = { onIntent(TradeMarketsIntent.CategoryTabClick(it)) },
            label = { stringResource(it.label) },
        )
        MarketSearchFilter(
            query = state.searchQuery,
            onQueryChanged = {
                resetScrollAfterClear = false
                onIntent(TradeMarketsIntent.SearchQueryChanged(it))
            },
            onClearQuery = {
                resetScrollAfterClear = true
                onIntent(TradeMarketsIntent.SearchQueryChanged(""))
            },
            onFilterClick = { onIntent(TradeMarketsIntent.FilterClick) },
        )
        when (state.listStatus) {
            ContentStatus.InitialLoading -> Unit
            ContentStatus.Updating -> LoadingContent { shimmer, loadingModifier ->
                MarketLoadingRows(shimmer, loadingModifier)
            }
            ContentStatus.Failed -> Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.market_list_load_failed), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { onIntent(TradeMarketsIntent.RetryClick) }) {
                    Text(stringResource(R.string.retry))
                }
            }
            ContentStatus.Ready -> {
                val assets = state.visibleAssets
                if (assets.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(
                                when {
                                    state.searchQuery.isNotBlank() || state.filter != TradeMarketsState.Filter.All ->
                                        R.string.market_no_matches
                                    state.selectedCategory == TradeMarketsState.Category.Favorites ->
                                        R.string.market_no_favorites
                                    else -> R.string.market_no_tickers
                                }
                            ),
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                } else {
                    val imeInsets = WindowInsets.ime
                    val hasImeInset = imeInsets.getBottom(LocalDensity.current) > 0
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(bottom = if (hasImeInset) 0.dp else 8.dp),
                        verticalArrangement = Arrangement.spacedBy(marketRowSpacing),
                    ) {
                        items(assets, key = { it.symbol }) { asset ->
                            TradeMarketTickerRow(asset, onClick = { onIntent(TradeMarketsIntent.AssetClick(asset.symbol)) })
                        }
                        if (hasImeInset) {
                            item(key = "markets-ime-spacing") {
                                // Extend the scroll range by the part of the IME that overlaps the list.
                                Spacer(Modifier.windowInsetsBottomHeight(imeInsets))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TradeMarketsLoadingContent(modifier: Modifier = Modifier) {
    LoadingContent(modifier) { shimmer, loadingModifier ->
        Column(
            modifier = loadingModifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppTabLayout(
                items = TradeMarketsState.Category.entries,
                selected = TradeMarketsState.Category.Crypto,
                onSelect = {},
                label = { stringResource(it.label) },
                shimmer = shimmer,
            )
            SkeletonSearchFilter(shimmer, controlHeight = marketSearchControlSize)
            MarketLoadingRows(shimmer)
        }
    }
}

@Composable
private fun MarketLoadingRows(shimmer: SharedShimmer, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(marketRowSpacing)) {
        items(8) { TradeMarketTickerRowSkeleton(shimmer) }
    }
}

@Composable
private fun MarketSearchFilter(
    query: String,
    onQueryChanged: (String) -> Unit,
    onClearQuery: () -> Unit,
    onFilterClick: () -> Unit,
) {
    val shape = RoundedCornerShape(4.dp)
    val colors = MaterialTheme.colorScheme
    val searchLabel = stringResource(R.string.main_search)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier.weight(1f).height(marketSearchControlSize)
                .border(1.dp, colors.outline, shape)
                .semantics { contentDescription = searchLabel },
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier.padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = colors.onSurfaceVariant,
                    )
                    Box(modifier = Modifier.weight(1f).padding(start = 8.dp, end = 8.dp), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(searchLabel, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                        innerTextField()
                    }
                    if (query.isNotEmpty()) {
                        IconButton(onClick = onClearQuery) {
                            Icon(
                                painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.market_clear_search),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            },
        )
        Box(
            modifier = Modifier.size(marketSearchControlSize).clip(shape).border(1.dp, colors.outline, shape)
                .clickable(role = Role.Button, onClick = onFilterClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_filter_outline),
                contentDescription = stringResource(R.string.main_filter),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketsContentReady() {
    TradingPreview {
        TradeMarketsContent(
            state = TradeMarketsState(
                listStatus = ContentStatus.Ready,
                tickerCache = mapOf(
                    TradeMarketsState.Category.Crypto to mapOf("" to previewMarketTickers),
                ),
            ),
            onIntent = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketsContentLoading() {
    TradingPreview {
        TradeMarketsContent(
            state = TradeMarketsState(
                listStatus = ContentStatus.Updating,
                tickerCache = mapOf(
                    TradeMarketsState.Category.Crypto to mapOf("" to previewMarketTickers),
                ),
            ),
            onIntent = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
