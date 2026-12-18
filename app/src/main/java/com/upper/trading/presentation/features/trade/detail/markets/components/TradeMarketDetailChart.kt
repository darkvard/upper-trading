package com.upper.trading.presentation.features.trade.detail.markets.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.features.trade.detail.markets.CandleUiModel
import com.upper.trading.presentation.features.trade.detail.markets.ChartPerformanceDirection
import com.upper.trading.presentation.features.trade.detail.markets.ChartRange
import com.upper.trading.presentation.features.trade.detail.markets.ChartScale
import com.upper.trading.presentation.features.trade.detail.markets.ChartType
import com.upper.trading.presentation.theme.AppColor
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toPersistentList

private data class ChartRenderKey(
    val symbol: String,
    val candlesIdentity: Int,
    val candlesSize: Int,
    val chartType: ChartType,
    val chartScale: ChartScale,
    val range: ChartRange,
    val palette: ChartPalette,
)

internal val marketChartTimeframes = ChartRange.entries.toPersistentList()

private val loadingTimeLabelsByRange: ImmutableMap<ChartRange, ImmutableList<String>> =
    persistentMapOf(
        ChartRange.ONE_DAY to persistentListOf("07:15", "13:00", "19:00", "01:00", "12"),
        ChartRange.FIVE_DAYS to persistentListOf("Tue", "Wed", "Thu", "Fri", "Sat"),
        ChartRange.ONE_MONTH to persistentListOf("Nov 13", "20", "27", "Dec 4", "12"),
        ChartRange.THREE_MONTHS to persistentListOf("Sep", "Oct", "Nov", "Dec"),
        ChartRange.YEAR_TO_DATE to persistentListOf("Jan", "Mar", "Jun", "Sep", "Dec"),
        ChartRange.ONE_YEAR to persistentListOf("Jan", "Mar", "Jun", "Sep", "Dec"),
        ChartRange.FIVE_YEARS to persistentListOf("2016", "2018", "2021", "2024", "2026"),
        ChartRange.ALL to persistentListOf("2016", "2018", "2021", "2024", "2026"),
    )

/** Keeps gestures and high-frequency selection updates within the chart subtree. */
@Composable
internal fun TradeMarketDetailChart(
    candles: ImmutableList<CandleUiModel>,
    timeframes: ImmutableList<ChartRange>,
    selectedTimeframe: ChartRange,
    isLoading: Boolean,
    onTimeframeSelected: (ChartRange) -> Unit,
    onExpandClick: () -> Unit,
    modifier: Modifier = Modifier,
    chartType: ChartType = ChartType.AREA,
    chartScale: ChartScale = ChartScale.LINEAR,
    pricePrecision: Int = 2,
    direction: ChartPerformanceDirection = ChartPerformanceDirection.NEUTRAL,
    parentScrollInProgress: Boolean = false,
    onChartTypeSelected: (ChartType) -> Unit = {},
    isError: Boolean = false,
    onRetryClick: () -> Unit = {},
    symbol: String = "",
) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    var rendererCreated by remember { mutableStateOf(false) }
    val interaction = remember { ChartInteractionState() }
    val inspectionRegionHeight = maxOf(88f, 72f * LocalDensity.current.fontScale + 16f).dp
    var rendererReady by remember { mutableStateOf(false) }
    var priceAxisLabels by remember { mutableStateOf(persistentListOf<ChartPriceAxisLabel>()) }
    var timeAxisLabels by remember { mutableStateOf(persistentListOf<ChartTimeAxisLabel>()) }
    var lastChartRenderKey by remember { mutableStateOf<ChartRenderKey?>(null) }
    LaunchedEffect(candles, chartType, chartScale, selectedTimeframe) {
        rendererReady = false
        priceAxisLabels = persistentListOf()
        timeAxisLabels = persistentListOf()
    }
    val palette = ChartPalette(
        surface = MaterialTheme.colorScheme.background.toArgb(),
        text = MaterialTheme.colorScheme.onSurfaceVariant.toArgb(),
        outline = MaterialTheme.colorScheme.outline.toArgb(),
        chart = when (direction) {
            ChartPerformanceDirection.POSITIVE -> AppColor.bullish
            ChartPerformanceDirection.NEGATIVE -> AppColor.bearish
            ChartPerformanceDirection.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
        }.toArgb(),
        bullish = AppColor.bullish.toArgb(),
        bearish = AppColor.bearish.toArgb(),
    )
    LoadingContent(enabled = isLoading && candles.isEmpty()) { loadingModifier ->
        Column(
            modifier.then(loadingModifier).fillMaxWidth(),
        ) {
            if (isLoading && candles.isEmpty()) {
                Spacer(Modifier.height(inspectionRegionHeight))
                ChartLoadingPlaceholder(
                    selectedTimeframe = selectedTimeframe,
                    modifier = Modifier.fillMaxWidth().height(294.dp),
                )
                ChartRangeControls(
                    interaction, timeframes, selectedTimeframe, onTimeframeSelected, onExpandClick,
                )
            } else if (candles.isEmpty()) {
                Spacer(Modifier.height(inspectionRegionHeight))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(294.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            stringResource(
                                if (isError) R.string.market_chart_error else R.string.market_chart_empty
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (isError) {
                            TextButton(onClick = onRetryClick) {
                                Text(stringResource(R.string.market_detail_retry))
                            }
                        }
                    }
                }
                ChartRangeControls(
                    interaction, timeframes, selectedTimeframe, onTimeframeSelected, onExpandClick,
                )
            } else {
                ChartInformation(
                    interaction, candles, chartType,
                    Modifier.fillMaxWidth().height(inspectionRegionHeight),
                )
                LoadingContent(enabled = !rendererReady) {
                    Box(Modifier.fillMaxWidth().height(294.dp)) {
                        Column(Modifier.fillMaxSize()) {
                            Box(Modifier.fillMaxWidth().height(270.dp)) {
                                // Navigation entries reach RESUMED after their transition completes.
                                // Delay expensive WebView construction on a returning destination.
                                if (rendererCreated || lifecycleState == Lifecycle.State.RESUMED) {
                                AndroidView(
                                    factory = {
                                        rendererCreated = true
                                        MarketChartView(
                                            context = it,
                                            initialSymbol = symbol,
                                            interactionState = interaction,
                                            pricePrecision = pricePrecision,
                                            onPriceAxisLabelsChanged = {
                                                priceAxisLabels = it.toPersistentList()
                                            },
                                            onTimeAxisLabelsChanged = {
                                                timeAxisLabels = it.toPersistentList()
                                            },
                                            onRendererReady = { rendererReady = true },
                                        )
                                    },
                                    update = {
                                        it.setSymbol(symbol)
                                        val renderKey = ChartRenderKey(
                                            symbol = symbol,
                                            candlesIdentity = System.identityHashCode(candles),
                                            candlesSize = candles.size,
                                            chartType = chartType,
                                            chartScale = chartScale,
                                            range = selectedTimeframe,
                                            palette = palette,
                                        )
                                        if (lastChartRenderKey != renderKey) {
                                            lastChartRenderKey = renderKey
                                            it.render(candles, chartType, chartScale, selectedTimeframe, palette)
                                        }
                                        it.setParentScrollInProgress(parentScrollInProgress)
                                    },
                                    onRelease = { it.release() },
                                    modifier = Modifier.fillMaxSize(),
                                )
                                }
                                DashedGridPlaceholder(
                                    isLoading = !rendererReady,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                PriceAxisOverlay(
                                    labels = priceAxisLabels,
                                    isLoading = !rendererReady,
                                    modifier = Modifier.fillMaxSize().padding(start = 12.dp),
                                )
                            }
                            TimeAxisOverlay(
                                labels = timeAxisLabels,
                                isLoading = !rendererReady,
                                selectedTimeframe = selectedTimeframe,
                                modifier = Modifier.fillMaxWidth().height(24.dp),
                            )
                        }
                        ChartTypeControl(
                            interaction, chartType, onChartTypeSelected,
                            Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 32.dp),
                        )
                    }
                }
                ChartRangeControls(
                    interaction, timeframes, selectedTimeframe, onTimeframeSelected,
                    onExpandClick,
                )
            }
        }
    }
}

@Composable
private fun PriceAxisOverlay(
    labels: ImmutableList<ChartPriceAxisLabel>,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val plotHeight = maxHeight
        val labelStyle = MaterialTheme.typography.labelSmall
        val textMeasurer = rememberTextMeasurer()
        val displayLabels = remember(labels, density, plotHeight) {
            if (labels.isNotEmpty()) {
                labels
            } else {
                persistentListOf(0, 1, 2, 3, 4).map { index ->
                    ChartPriceAxisLabel(
                        text = "",
                        yPx = with(density) {
                            plotHeight.toPx() * (index + 0.5f) / 5f
                        },
                    )
                }.toPersistentList()
            }
        }
        displayLabels.forEach { label ->
            val y = with(density) { label.yPx.toDp() }
            val widthSample = label.text.ifEmpty { "68,942" }
            val placeholderWidth = with(density) {
                textMeasurer.measure(widthSample, labelStyle).size.width.toDp()
            }
            ShimmerSlotText(
                isLoading = isLoading,
                text = label.text,
                style = labelStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                placeholderWidth = placeholderWidth,
                modifier = Modifier
                    .offset(y = y - 8.dp)
                    .background(
                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                        RoundedCornerShape(4.dp),
                    )
                    .padding(start = 4.dp),
            )
        }
    }
}

@Composable
private fun ChartLoadingPlaceholder(
    selectedTimeframe: ChartRange,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Box(Modifier.fillMaxWidth().height(270.dp)) {
            DashedGridPlaceholder(isLoading = true, modifier = Modifier.fillMaxSize())
            PriceAxisOverlay(
                labels = persistentListOf(),
                isLoading = true,
                modifier = Modifier.fillMaxSize().padding(start = 12.dp),
            )
        }
        TimeAxisOverlay(
            labels = persistentListOf(),
            isLoading = true,
            selectedTimeframe = selectedTimeframe,
            modifier = Modifier.fillMaxWidth().height(24.dp),
        )
    }
}

@Composable
private fun DashedGridPlaceholder(isLoading: Boolean, modifier: Modifier = Modifier) {
    if (!isLoading) return
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    Canvas(modifier) {
        val dashEffect = PathEffect.dashPathEffect(
            floatArrayOf(4.dp.toPx(), 5.dp.toPx()),
        )
        for (index in 0..4) {
            val y = size.height * (index + 0.5f) / 5f
            drawLine(
                color = gridColor,
                start = Offset(x = 0f, y = y),
                end = Offset(x = size.width, y = y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect,
            )
        }
    }
}

@Composable
private fun TimeAxisOverlay(
    labels: ImmutableList<ChartTimeAxisLabel>,
    isLoading: Boolean,
    selectedTimeframe: ChartRange,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val labelStyle = MaterialTheme.typography.labelSmall
        val textMeasurer = rememberTextMeasurer()
        val displayLabels = remember(labels, density, maxWidth, selectedTimeframe) {
            if (labels.isNotEmpty()) {
                labels
            } else {
                selectedTimeframe.loadingTimeLabels().mapIndexed { index, text ->
                    ChartTimeAxisLabel(
                        text = text,
                        xPx = with(density) { maxWidth.toPx() * index / 4f },
                    )
                }.toPersistentList()
            }
        }
        displayLabels.forEachIndexed { index, label ->
            val center = with(density) { label.xPx.toDp() }
            val widthSample = label.text.ifEmpty { "00:00" }
            val textWidth = with(density) {
                textMeasurer.measure(widthSample, labelStyle).size.width.toDp()
            }
            val x = when (index) {
                0 -> 16.dp
                displayLabels.lastIndex -> (maxWidth - 16.dp - textWidth).coerceAtLeast(16.dp)
                else -> (center - textWidth / 2).coerceIn(
                    16.dp,
                    (maxWidth - 16.dp - textWidth).coerceAtLeast(16.dp),
                )
            }
            ShimmerSlotText(
                isLoading = isLoading,
                text = label.text,
                style = labelStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                placeholderWidth = textWidth,
                textAlign = when (index) {
                    0 -> TextAlign.Start
                    displayLabels.lastIndex -> TextAlign.End
                    else -> TextAlign.Center
                },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = x),
            )
        }
    }
}

private fun ChartRange.loadingTimeLabels(): ImmutableList<String> =
    loadingTimeLabelsByRange.getValue(this)

/** Range changes cannot invalidate data underneath active pointers. */
@Composable
private fun ChartRangeControls(
    interaction: ChartInteractionState,
    timeframes: ImmutableList<ChartRange>,
    selectedTimeframe: ChartRange,
    onTimeframeSelected: (ChartRange) -> Unit,
    onExpandClick: () -> Unit,
) {
    val rangeScrollState = rememberScrollState()
    Row(
        Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(Modifier.weight(1f)) {
            val itemWidth = (maxWidth / timeframes.size.coerceAtLeast(1))
                .coerceIn(32.dp, 44.dp)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rangeScrollState),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                timeframes.forEach { timeframe ->
                    Box(
                        Modifier.size(width = itemWidth, height = 48.dp)
                            .clickable(enabled = interaction.interaction == ChartInteraction.Idle) {
                                onTimeframeSelected(timeframe)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            stringResource(timeframe.label),
                            modifier = Modifier
                                .width(itemWidth)
                                .height(32.dp)
                                .background(
                                    if (timeframe == selectedTimeframe) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        androidx.compose.ui.graphics.Color.Transparent
                                    },
                                    RoundedCornerShape(8.dp),
                                )
                                .padding(horizontal = 2.dp, vertical = 7.dp),
                            color = if (timeframe == selectedTimeframe) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
            }
        }
        IconButton(
            onClick = onExpandClick,
            enabled = interaction.interaction == ChartInteraction.Idle,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                Icons.Outlined.Fullscreen,
                stringResource(R.string.market_chart_fullscreen),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.offset(y = (-1).dp),
            )
        }
    }
}

/** Only this control group observes active gesture state. */
@Composable
private fun ChartTypeControl(
    state: ChartInteractionState,
    chartType: ChartType,
    onChartTypeSelected: (ChartType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(48.dp).clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button,
            enabled = state.interaction == ChartInteraction.Idle,
            onClick = {
                onChartTypeSelected(
                    if (chartType == ChartType.AREA) ChartType.CANDLESTICK else ChartType.AREA
                )
            },
        ),
        contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(36.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                    .alpha(if (state.interaction == ChartInteraction.Idle) 1f else 0.3f),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (chartType == ChartType.AREA) Icons.Outlined.CandlestickChart
                    else Icons.AutoMirrored.Outlined.ShowChart,
                    stringResource(
                        if (chartType == ChartType.AREA) R.string.market_chart_candles
                        else R.string.market_chart_area
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
}

internal val previewChartCandles = List(30) { index ->
    CandleUiModel(
        1735689600000L + index * 86400000L, 100.0 + index,
        108.0 + index, 96.0 + index, 102.0 + index + kotlin.math.sin(index.toDouble()) * 4, 1000.0
    )
}.toPersistentList()

@ThemePreviews
@Composable
private fun PreviewTradeMarketDetailChart() {
    TradingPreview {
        TradeMarketDetailChart(
            previewChartCandles, marketChartTimeframes, ChartRange.ONE_DAY,
            false, {}, {}, direction = ChartPerformanceDirection.POSITIVE
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketDetailChartLoading() {
    TradingPreview {
        TradeMarketDetailChart(
            kotlinx.collections.immutable.persistentListOf(),
            marketChartTimeframes, ChartRange.ONE_DAY, true, {}, {})
    }
}
