package com.upper.trading.presentation.features.trade.home.markets.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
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
import com.upper.trading.R
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.components.layout.SearchFilterSlots
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeIntent
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState

private val marketSearchControlSize = 48.dp
private val marketRowSpacing = 10.dp

@Composable
internal fun ColumnScope.MarketTickerList(
    state: TradeMarketsHomeState,
    listState: LazyListState,
    onIntent: (TradeMarketsHomeIntent) -> Unit,
) {
    val isListLoading = state.listStatus.isLoading()
    when (state.listStatus) {
        ContentStatus.Failed -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.market_list_load_failed),
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = { onIntent(TradeMarketsHomeIntent.RetryClick) }) {
                Text(stringResource(R.string.retry))
            }
        }

        ContentStatus.InitialLoading, ContentStatus.Updating, ContentStatus.Ready -> {
            val assets = state.visibleAssets
            if (!isListLoading && assets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(
                            when {
                                state.searchQuery.isNotBlank() || state.filter != TradeMarketsHomeState.Filter.All ->
                                    R.string.market_no_matches

                                state.selectedCategory == TradeMarketsHomeState.Category.Favorites ->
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
                LoadingContent(enabled = isListLoading) { listModifier ->
                    LazyColumn(
                        modifier = listModifier,
                        state = if (isListLoading) rememberLazyListState() else listState,
                        userScrollEnabled = !isListLoading,
                        contentPadding = PaddingValues(bottom = if (hasImeInset) 0.dp else 8.dp),
                        verticalArrangement = Arrangement.spacedBy(marketRowSpacing),
                    ) {
                        if (isListLoading) {
                            items(8, key = { "markets-placeholder-$it" }) {
                                TradeMarketTickerRow(asset = null, onClick = {})
                            }
                        } else {
                            items(assets, key = { it.symbol }) { asset ->
                                TradeMarketTickerRow(
                                    asset,
                                    onClick = {
                                        onIntent(TradeMarketsHomeIntent.AssetClick(asset.id, asset.symbol))
                                    })
                            }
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
internal fun MarketSearchFilter(
    isLoading: Boolean,
    query: String,
    onQueryChanged: (String) -> Unit,
    onClearQuery: () -> Unit,
    onFilterClick: () -> Unit,
) {
    val shape = RoundedCornerShape(4.dp)
    val colors = MaterialTheme.colorScheme
    val searchLabel = stringResource(R.string.main_search)
    SearchFilterSlots(isLoading, marketSearchControlSize, search = {
        BasicTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier
                .fillMaxSize()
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
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp, end = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                searchLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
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
    }, filter = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .border(1.dp, colors.outline, shape)
                .clickable(role = Role.Button, onClick = onFilterClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_filter_outline),
                contentDescription = stringResource(R.string.main_filter),
                modifier = Modifier.size(20.dp),
            )
        }
    })
}
