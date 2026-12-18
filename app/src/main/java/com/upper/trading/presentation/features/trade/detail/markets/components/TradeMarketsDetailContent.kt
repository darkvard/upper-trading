@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.upper.trading.presentation.features.trade.detail.markets.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.components.tab.AppTabLayout
import com.upper.trading.presentation.components.tab.AppTabLayoutMode
import com.upper.trading.presentation.features.trade.detail.markets.ChartRange
import com.upper.trading.presentation.features.trade.detail.markets.ChartType
import com.upper.trading.presentation.features.trade.detail.markets.MarketPriceUiModel
import com.upper.trading.presentation.features.trade.detail.markets.MarketChartUiModel
import com.upper.trading.presentation.features.trade.detail.markets.TradeMarketsDetailIntent
import com.upper.trading.presentation.features.trade.detail.markets.TradeMarketsDetailState
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.green6
import com.upper.trading.presentation.theme.green7
import com.upper.trading.presentation.theme.purple2
import com.upper.trading.presentation.theme.red3
import com.upper.trading.presentation.theme.red6
import kotlinx.collections.immutable.toPersistentList

@Composable
internal fun TradeMarketsDetailContent(
    state: TradeMarketsDetailState,
    onIntent: (TradeMarketsDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    parentScrollInProgress: Boolean = false,
) {
    val initialLoading = state.isLoading && state.chart.candles.isEmpty()
    val visibleTabs = remember(state.overview, state.orderBook, state.recentTrades) {
        state.visibleTabs.toPersistentList()
    }
    LoadingContent(modifier = modifier, enabled = initialLoading) { loadingModifier ->
        Column(
            modifier = loadingModifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PriceSection(
                model = state.price,
                quoteAsset = state.instrument.quoteAsset,
                periodSelected = state.chart.periodSelected,
                isLoading = state.isLoading,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            ChartSection(
                model = state.chart,
                isLoading = state.isLoading || (state.isRefreshing && state.chart.candles.isEmpty()),
                isError = state.errorMessage != null,
                onIntent = onIntent,
                parentScrollInProgress = parentScrollInProgress,
            )
            state.selectedTab?.let { selected ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (visibleTabs.size > 1) {
                        AppTabLayout(
                            selected = selected,
                            isLoading = initialLoading,
                            mode = AppTabLayoutMode.Fixed,
                            textStyle = MaterialTheme.typography.labelLarge,
                            selectedColor = MaterialTheme.colorScheme.onBackground,
                            indicatorColor = if (LocalIsDarkTheme.current) purple2 else MaterialTheme.colorScheme.primary,
                            unselectedColor = MaterialTheme.colorScheme.onBackground,
                            minimumHeight = 48.dp,
                            items = visibleTabs,
                            label = { stringResource(it.label) },
                            onSelect = { onIntent(TradeMarketsDetailIntent.OnTabSelected(it)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        )
                    }
                    MarketDetailTabContent(
                        selectedTab = selected,
                        overview = state.overview,
                        orderBook = state.orderBook,
                        recentTrades = state.recentTrades,
                        quoteAsset = state.instrument.quoteAsset,
                        baseAsset = state.instrument.baseAsset,
                        isLoading = state.isLoading,
                        hasError = state.errorMessage != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceSection(
    model: MarketPriceUiModel,
    quoteAsset: String,
    periodSelected: ChartRange,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ShimmerSlotText(
            isLoading = isLoading,
            text = stringResource(R.string.last_price),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.Bottom) {
            ShimmerSlotText(
                isLoading = isLoading,
                text = model.lastPrice,
                style = MaterialTheme.typography.headlineLarge,
                placeholderWidth = 180.dp,
                modifier = Modifier.alignByBaseline(),
            )
            Spacer(Modifier.width(8.dp))
            ShimmerSlotText(
                isLoading = isLoading,
                text = quoteAsset,
                modifier = Modifier.alignByBaseline(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            ShimmerSlotText(
                isLoading = isLoading,
                text = "${model.changeAmount} (${model.changePercent})",
                color = if (model.isPositiveChange) {
                    if (LocalIsDarkTheme.current) green6 else green7
                } else {
                    if (LocalIsDarkTheme.current) red3 else red6
                },
                style = MaterialTheme.typography.labelLarge,
                placeholderWidth = 140.dp,
            )
            ShimmerSlotText(
                isLoading = isLoading,
                text = stringResource(R.string.period_24h),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Keep a stable slot so switching between 1D and longer ranges never moves the chart.
        Box(Modifier
            .fillMaxWidth()
            .height(20.dp)) {
            if (periodSelected != ChartRange.ONE_DAY && model.periodChangeAmount.isNotEmpty()) {
                Text(
                    text = stringResource(
                        R.string.market_period_performance,
                        model.periodChangeAmount,
                        model.periodChangePercent,
                        stringResource(periodSelected.label),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        model.periodChangeAmount.startsWith("-") -> if (LocalIsDarkTheme.current) red3 else red6
                        model.periodChangeAmount.startsWith("+") -> if (LocalIsDarkTheme.current) green6 else green7
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (model.periodHigh.isNotBlank() || isLoading) {
                PeriodItem(
                    stringResource(R.string.period_high_label_short),
                    model.periodHigh,
                    isLoading,
                    Modifier.weight(1f)
                )
            }
            if (model.periodLow.isNotBlank() || isLoading) {
                PeriodItem(
                    stringResource(R.string.period_low_label_short),
                    model.periodLow,
                    isLoading,
                    Modifier.weight(1f)
                )
            }
            if (model.periodVolume.isNotBlank() || isLoading) {
                PeriodItem(
                    stringResource(R.string.period_volume_label_short),
                    model.periodVolume,
                    isLoading,
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PeriodItem(title: String, value: String, isLoading: Boolean, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ShimmerSlotText(
            isLoading,
            title,
            MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ShimmerSlotText(
            isLoading,
            value.ifBlank { stringResource(R.string.market_value_unavailable) },
            MaterialTheme.typography.titleSmall,
            placeholderWidth = 82.dp
        )
    }
}

@Composable
private fun ChartSection(
    model: MarketChartUiModel,
    isLoading: Boolean,
    isError: Boolean,
    onIntent: (TradeMarketsDetailIntent) -> Unit,
    parentScrollInProgress: Boolean,
) {
    val onChartTypeSelected = remember(onIntent) {
        { type: ChartType -> onIntent(TradeMarketsDetailIntent.OnChartTypeSelected(type)) }
    }
    val onRetryClick = remember(onIntent) {
        { onIntent(TradeMarketsDetailIntent.OnRetryClick) }
    }
    val onTimeframeSelected = remember(onIntent) {
        { range: ChartRange -> onIntent(TradeMarketsDetailIntent.OnPeriodSelected(range)) }
    }
    val onExpandClick = remember(onIntent) {
        { onIntent(TradeMarketsDetailIntent.OnExpandChartClick) }
    }
    TradeMarketDetailChart(
        symbol = model.symbol,
        candles = model.candles,
        chartType = model.chartType,
        chartScale = model.chartScale,
        pricePrecision = model.pricePrecision,
        direction = model.performanceDirection,
        parentScrollInProgress = parentScrollInProgress,
        onChartTypeSelected = onChartTypeSelected,
        timeframes = marketChartTimeframes,
        selectedTimeframe = model.periodSelected,
        isLoading = isLoading,
        isError = isError,
        onRetryClick = onRetryClick,
        onTimeframeSelected = onTimeframeSelected,
        onExpandClick = onExpandClick,
    )
}
