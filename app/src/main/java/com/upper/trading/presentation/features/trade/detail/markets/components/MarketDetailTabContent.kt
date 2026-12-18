@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.upper.trading.presentation.features.trade.detail.markets.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.features.trade.detail.markets.MarketDetailTab
import com.upper.trading.presentation.features.trade.detail.markets.MarketTradeUiModel
import com.upper.trading.presentation.features.trade.detail.markets.OrderBookEntryUiModel
import com.upper.trading.presentation.features.trade.detail.markets.OrderBookSpreadUiModel
import com.upper.trading.presentation.features.trade.detail.markets.OrderSide
import com.upper.trading.presentation.features.trade.detail.markets.OverviewUiModel
import com.upper.trading.presentation.features.trade.detail.markets.MarketOverviewUiModel
import com.upper.trading.presentation.features.trade.detail.markets.MarketOrderBookUiModel
import com.upper.trading.presentation.features.trade.detail.markets.MarketRecentTradesUiModel
import com.upper.trading.presentation.features.trade.detail.markets.TradeMarketsDetailState
import com.upper.trading.presentation.features.trade.detail.markets.MarketInstrumentUiModel
import com.upper.trading.presentation.features.trade.detail.markets.VisibleDepthUiModel
import com.upper.trading.presentation.theme.AppColor
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.green6
import com.upper.trading.presentation.theme.green7
import com.upper.trading.presentation.theme.red3
import com.upper.trading.presentation.theme.red6
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
internal fun MarketDetailTabContent(
    selectedTab: MarketDetailTab,
    overview: MarketOverviewUiModel?,
    orderBook: MarketOrderBookUiModel,
    recentTrades: MarketRecentTradesUiModel,
    quoteAsset: String,
    baseAsset: String,
    isLoading: Boolean,
    hasError: Boolean,
    modifier: Modifier = Modifier,
) {
    when (selectedTab) {
        MarketDetailTab.OVERVIEW -> OverviewTab(overview, isLoading, hasError, modifier)
        MarketDetailTab.ORDER_BOOK -> OrderBookTab(orderBook, quoteAsset, baseAsset, isLoading, hasError, modifier)
        MarketDetailTab.TRADES -> RecentTradesTab(recentTrades, quoteAsset, baseAsset, isLoading, hasError, modifier)
    }
}

@Composable
private fun OverviewTab(
    model: MarketOverviewUiModel?,
    isLoading: Boolean,
    hasError: Boolean,
    modifier: Modifier = Modifier,
) {
    val stats = model?.statistics
    val hasStatistics = model?.hasContent == true
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!stats?.marketCap.isNullOrBlank() || !stats?.turnover24H.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!stats.marketCap.isBlank()) {
                        HighlightMetricCard(
                            icon = {
                                Icon(
                                    Icons.Outlined.BarChart,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = stringResource(R.string.market_cap),
                            value = stats.marketCap,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (!stats.turnover24H.isBlank()) {
                        HighlightMetricCard(
                            icon = {
                                Icon(
                                    Icons.Outlined.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = stringResource(R.string.turnover_24h),
                            value = stats.turnover24H,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (!hasStatistics && isLoading) {
            MarketSectionMessage(
                text = R.string.market_section_loading,
            )
        } else if (!hasStatistics && hasError) {
            MarketSectionMessage(R.string.market_section_error)
        } else if (hasStatistics) {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                stats?.circulatingSupply?.takeIf(String::isNotBlank)?.let { circulatingSupply ->
                    MarketStatisticRow(
                        stringResource(R.string.circulating_supply),
                        circulatingSupply,
                    )
                }
                stats?.sharesOutstanding?.takeIf(String::isNotBlank)?.let { sharesOutstanding ->
                    MarketStatisticRow(
                        stringResource(R.string.shares_outstanding),
                        sharesOutstanding,
                    )
                }
                model.periodVolume.takeIf(String::isNotBlank)?.let { volume ->
                    MarketStatisticRow(
                        stringResource(R.string.period_volume_label_short),
                        volume,
                    )
                }
                stats?.let { marketStats ->
                    marketStats.maximumSupply?.takeIf(String::isNotBlank)?.let { maximumSupply ->
                        MarketStatisticRow(stringResource(R.string.maximum_supply), maximumSupply)
                        marketStats.supplyPercentageText?.let { percentage ->
                            MarketStatisticRow(
                                stringResource(R.string.circulating_max_supply),
                                stringResource(R.string.market_percentage, percentage),
                            )
                        }
                    }
                }
            }
        } else {
            MarketSectionMessage(R.string.market_section_empty)
        }
    }
}

@Composable
private fun HighlightMetricCard(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
                content = icon,
            )
        }
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MarketStatisticRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun OrderBookTab(
    model: MarketOrderBookUiModel,
    quoteAsset: String,
    baseAsset: String,
    isLoading: Boolean,
    hasError: Boolean,
    modifier: Modifier = Modifier,
) {
    val visibleBids = model.entries.filter { it.side == OrderSide.BUY }
    val visibleAsks = model.entries.filter { it.side == OrderSide.SELL }
    val hasRows = visibleBids.isNotEmpty() || visibleAsks.isNotEmpty()

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isLoading && model.entries.isEmpty()) {
            MarketSectionMessage(R.string.market_section_loading)
        } else if (hasError && model.entries.isEmpty()) {
            MarketSectionMessage(R.string.market_section_error)
        } else if (model.isSupported == false) {
            MarketSectionMessage(R.string.market_order_book_unsupported)
        } else {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LegendItem(AppColor.bullish, stringResource(R.string.market_bids))
                    LegendItem(AppColor.bearish, stringResource(R.string.market_asks))
                }
                Text(
                    stringResource(R.string.market_tick_size, model.tickSize.orUnavailable()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OrderBookColumnHeader(quoteAsset, baseAsset)
            if (model.isInvalid) {
                MarketSectionMessage(R.string.market_order_book_invalid)
            } else if (!hasRows) {
                MarketSectionMessage(R.string.market_order_book_empty)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    visibleAsks.forEach { entry ->
                        OrderBookRow(entry)
                    }
                }
                SpreadRow(model.spread, quoteAsset)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    visibleBids.forEach { entry ->
                        OrderBookRow(entry)
                    }
                }
                VisibleDepth(model.visibleDepth)
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OrderBookColumnHeader(quoteAsset: String, baseAsset: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 32.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.market_price_unit, quoteAsset),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(R.string.market_amount_unit, baseAsset),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun OrderBookRow(entry: OrderBookEntryUiModel) {
    val isBid = entry.side == OrderSide.BUY
    val priceColor = MaterialTheme.colorScheme.onBackground
    Box(
        Modifier.fillMaxWidth().height(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxWidth(entry.depthFraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background((if (isBid) AppColor.bullish else AppColor.bearish).copy(alpha = 0.15f)),
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                entry.priceText,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = priceColor,
            )
            Text(
                entry.amountText,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun SpreadRow(spread: OrderBookSpreadUiModel?, quoteAsset: String) {
    val spreadValue = if (spread?.percentageText != null) {
        stringResource(
            R.string.market_spread_value,
            spread.absoluteText,
            quoteAsset,
            spread.percentageText,
        )
    } else if (spread != null) {
        stringResource(R.string.market_spread_absolute_value, spread.absoluteText, quoteAsset)
    } else {
        stringResource(R.string.market_value_unavailable)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            stringResource(R.string.market_spread),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            spreadValue,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun VisibleDepth(depth: VisibleDepthUiModel?) {
    if (depth == null) {
        MarketSectionMessage(R.string.market_depth_unavailable)
        return
    }
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.market_buy_percent, depth.buyPercentageText),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            color = AppColor.bullish,
        )
        Text(
            stringResource(R.string.market_visible_depth),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.market_sell_percent, depth.sellPercentageText),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            color = if (LocalIsDarkTheme.current) red3 else red6,
            textAlign = TextAlign.End,
        )
    }
    Column(
        modifier = Modifier.padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(5.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                Modifier
                    .weight(depth.buyFraction.coerceAtLeast(0.001f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(AppColor.bullish),
            )
            Box(
                Modifier
                    .weight(depth.sellFraction.coerceAtLeast(0.001f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(AppColor.bearish),
            )
        }
    }
}

@Composable
private fun RecentTradesTab(
    model: MarketRecentTradesUiModel,
    quoteAsset: String,
    baseAsset: String,
    isLoading: Boolean,
    hasError: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isLoading && model.trades.isEmpty()) {
            MarketSectionMessage(R.string.market_section_loading)
        } else if (hasError && model.trades.isEmpty()) {
            MarketSectionMessage(R.string.market_section_error)
        } else if (model.isSupported == false) {
            MarketSectionMessage(R.string.market_trades_unsupported)
        } else {
            RecentTradesHeader(quoteAsset, baseAsset)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            if (model.trades.isEmpty()) {
                MarketSectionMessage(R.string.market_trades_empty)
            } else {
                Column {
                    model.trades.forEachIndexed { index, trade ->
                        val itemKey = trade.tradeId.ifBlank {
                            "${trade.executedAt}-${trade.executedPrice}-${trade.amount}-$index"
                        }
                        key(itemKey) {
                            RecentTradeRow(trade)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTradesHeader(quoteAsset: String, baseAsset: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 32.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.market_time),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Start,
        )
        Text(
            stringResource(R.string.market_price_unit, quoteAsset),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.market_amount_unit, baseAsset),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun RecentTradeRow(trade: MarketTradeUiModel) {
    val sideColor = when (trade.side) {
        OrderSide.BUY -> if (LocalIsDarkTheme.current) green6 else green7
        OrderSide.SELL -> if (LocalIsDarkTheme.current) red3 else red6
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            trade.executedTimeText ?: stringResource(R.string.market_value_unavailable),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            textAlign = TextAlign.Start,
        )
        Text(
            trade.executedPriceText,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = sideColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Text(
            trade.amountText,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End,
            maxLines = 1,
        )
    }
}

@Composable
private fun MarketSectionMessage(text: Int) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(text),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun String?.orUnavailable(): String =
    this?.takeIf(String::isNotBlank) ?: stringResource(R.string.market_value_unavailable)

private fun previewMarketDetailState(tab: MarketDetailTab) = TradeMarketsDetailState(
    instrument = MarketInstrumentUiModel(baseAsset = "BTC", quoteAsset = "USDT"),
    preferredTab = tab,
    overview = MarketOverviewUiModel(
        statistics = OverviewUiModel("$721.8B", "19.8M BTC", "1.69B USDT", "21M BTC"),
        periodVolume = "24.8K BTC",
    ),
    orderBook = MarketOrderBookUiModel(
        entries = persistentListOf(
            OrderBookEntryUiModel("36,454.2", "0.065", OrderSide.SELL, "BTC:SELL:36454.2", 0.65f),
            OrderBookEntryUiModel("36,454.1", "0.075", OrderSide.SELL, "BTC:SELL:36454.1", 0.75f),
            OrderBookEntryUiModel("36,454.0", "0.065", OrderSide.SELL, "BTC:SELL:36454.0", 0.65f),
            OrderBookEntryUiModel("36,453.8", "0.060", OrderSide.BUY, "BTC:BUY:36453.8", 0.60f),
            OrderBookEntryUiModel("36,453.7", "0.090", OrderSide.BUY, "BTC:BUY:36453.7", 0.90f),
            OrderBookEntryUiModel("36,453.6", "0.100", OrderSide.BUY, "BTC:BUY:36453.6", 1f),
        ),
        tickSize = "0.1",
        isSupported = true,
        spread = OrderBookSpreadUiModel("0.20", "0.00055"),
        visibleDepth = VisibleDepthUiModel("54.9", "45.1", 0.54945f, 0.45055f),
    ),
    recentTrades = MarketRecentTradesUiModel(
        isSupported = true,
        trades = persistentListOf(
            previewTrade(
                "DEMO-7",
                "2025-01-15T12:00:28Z",
                "36,454.0",
                "0.067",
                OrderSide.BUY,
                "12:00:28",
            ),
            previewTrade(
                "DEMO-6",
                "2025-01-15T12:00:27Z",
                "36,453.8",
                "0.120",
                OrderSide.SELL,
                "12:00:27",
            ),
            previewTrade(
                "DEMO-5",
                "2025-01-15T12:00:25Z",
                "36,453.8",
                "0.032",
                OrderSide.SELL,
                "12:00:25",
            ),
            previewTrade(
                "DEMO-4",
                "2025-01-15T12:00:23Z",
                "36,454.1",
                "0.085",
                OrderSide.BUY,
                "12:00:23",
            ),
            previewTrade(
                "DEMO-3",
                "2025-01-15T12:00:21Z",
                "36,454.0",
                "0.014",
                OrderSide.SELL,
                "12:00:21",
            ),
            previewTrade(
                "DEMO-2",
                "2025-01-15T12:00:20Z",
                "36,454.0",
                "0.050",
                OrderSide.BUY,
                "12:00:20",
            ),
            previewTrade(
                "DEMO-1",
                "2025-01-15T12:00:18Z",
                "36,453.9",
                "0.108",
                null,
                "12:00:18",
            ),
        ),
    ),
)

private fun previewTrade(
    tradeId: String,
    executedAt: String,
    executedPrice: String,
    amount: String,
    side: OrderSide?,
    executedTimeText: String,
) = MarketTradeUiModel(
    tradeId = tradeId,
    executedAt = executedAt,
    executedPrice = executedPrice,
    amount = amount,
    side = side,
    executedTimeText = executedTimeText,
    executedPriceText = executedPrice,
    amountText = amount,
)

@Composable
private fun PreviewMarketDetailTabContent(state: TradeMarketsDetailState, modifier: Modifier = Modifier) {
    MarketDetailTabContent(
        selectedTab = state.selectedTab ?: MarketDetailTab.OVERVIEW,
        overview = state.overview,
        orderBook = state.orderBook,
        recentTrades = state.recentTrades,
        quoteAsset = state.instrument.quoteAsset,
        baseAsset = state.instrument.baseAsset,
        isLoading = state.isLoading,
        hasError = state.errorMessage != null,
        modifier = modifier,
    )
}

@ThemePreviews
@Composable
private fun PreviewMarketDetailOverviewTab() {
    TradingPreview {
        PreviewMarketDetailTabContent(
            previewMarketDetailState(MarketDetailTab.OVERVIEW),
            Modifier.padding(horizontal = 16.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketDetailOrderBookTab() {
    TradingPreview {
        PreviewMarketDetailTabContent(
            previewMarketDetailState(MarketDetailTab.ORDER_BOOK),
            Modifier.padding(horizontal = 16.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketDetailTradesTab() {
    TradingPreview {
        PreviewMarketDetailTabContent(
            previewMarketDetailState(MarketDetailTab.TRADES),
            Modifier.padding(horizontal = 16.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketDetailOrderBookEmpty() {
    TradingPreview {
        PreviewMarketDetailTabContent(
            previewMarketDetailState(MarketDetailTab.ORDER_BOOK).copy(
                isLoading = false,
                orderBook = MarketOrderBookUiModel(isSupported = true),
            ),
            Modifier.padding(horizontal = 16.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketDetailOrderBookUnsupported() {
    TradingPreview {
        PreviewMarketDetailTabContent(
            previewMarketDetailState(MarketDetailTab.ORDER_BOOK).copy(
                isLoading = false,
                orderBook = MarketOrderBookUiModel(isSupported = false),
            ),
            Modifier.padding(horizontal = 16.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewMarketDetailTradesUnsupported() {
    TradingPreview {
        PreviewMarketDetailTabContent(
            previewMarketDetailState(MarketDetailTab.TRADES).copy(
                isLoading = false,
                recentTrades = MarketRecentTradesUiModel(isSupported = false),
            ),
            Modifier.padding(horizontal = 16.dp),
        )
    }
}
