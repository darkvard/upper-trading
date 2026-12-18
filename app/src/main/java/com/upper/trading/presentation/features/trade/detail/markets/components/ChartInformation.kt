package com.upper.trading.presentation.features.trade.detail.markets.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.features.trade.detail.markets.CandleUiModel
import com.upper.trading.presentation.features.trade.detail.markets.ChartType
import com.upper.trading.presentation.theme.AppColor
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.green6
import com.upper.trading.presentation.theme.green7
import com.upper.trading.presentation.theme.red3
import com.upper.trading.presentation.theme.red6
import kotlinx.collections.immutable.ImmutableList
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Renders fixed-size inspection slots above the renderer without changing plot geometry. */
@Composable
internal fun ChartInformation(
    state: ChartInteractionState,
    candles: ImmutableList<CandleUiModel>,
    type: ChartType,
    modifier: Modifier = Modifier,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        when (val selection = state.interaction) {
            ChartInteraction.Idle -> Unit
            is ChartInteraction.InspectingPoint -> candles.getOrNull(selection.index)
                ?.let { point ->
                    Layout(
                        content = {
                            if (type == ChartType.CANDLESTICK) {
                                CandlePointCard(point, candles.getOrNull(selection.index - 1))
                            } else {
                                PointCard(point, candles.getOrNull(selection.index - 1))
                            }
                        },
                    ) { measurables, constraints ->
                        val horizontalMargin = 16.dp.roundToPx()
                        val availableWidth =
                            (constraints.maxWidth - horizontalMargin * 2).coerceAtLeast(0)
                        val card = measurables.single().measure(
                            constraints.copy(
                                minWidth = 0,
                                maxWidth = availableWidth,
                                minHeight = 0,
                            ),
                        )
                        layout(constraints.maxWidth, constraints.maxHeight) {
                            card.placeRelative(
                                (horizontalMargin + availableWidth * state.anchorFraction - card.width / 2)
                                    .toInt()
                                    .coerceIn(
                                        horizontalMargin,
                                        (constraints.maxWidth - horizontalMargin - card.width).coerceAtLeast(
                                            horizontalMargin
                                        ),
                                    ),
                                (constraints.maxHeight - card.height) / 2,
                            )
                        }
                    }
                }

            is ChartInteraction.ComparingRange -> {
                val selected = candles.slice(selection.start..selection.end)
                val start = selected.minByOrNull { it.timestampMillis }
                val end = selected.maxByOrNull { it.timestampMillis }
                if (start != null && end != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (type == ChartType.CANDLESTICK) {
                            EndpointCard("O", start.open, start, Modifier.weight(1.17f))
                            DifferenceCard(start.open, end.close, Modifier.weight(1f))
                            EndpointCard("C", end.close, end, Modifier.weight(1.17f))
                        } else {
                            EndpointCard("C", start.close, start, Modifier.weight(1.17f))
                            DifferenceCard(start.close, end.close, Modifier.weight(1f))
                            EndpointCard("C", end.close, end, Modifier.weight(1.17f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PointCard(point: CandleUiModel, previous: CandleUiModel?) {
    val change = previous?.let { point.close - it.close }
    val percent = previous?.close?.takeIf { it != 0.0 }?.let { change!! / it * 100 }
    InspectionCard {
        BoxWithConstraints {
            if (maxWidth < 220.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(formatChartPrice(point.close), style = MaterialTheme.typography.titleSmall)
                    if (change != null && percent != null) ChangeText(change, percent)
                }
            } else {
                Row {
                    Text(formatChartPrice(point.close), style = MaterialTheme.typography.titleSmall)
                    if (change != null && percent != null) {
                        Text("  ", style = MaterialTheme.typography.titleSmall)
                        ChangeText(change, percent)
                    }
                }
            }
        }
        Text(
            formatTimestamp(point.timestampMillis),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CandlePointCard(point: CandleUiModel, previous: CandleUiModel?) {
    val closeChange = previous?.let { point.close - it.close }
    val closePercent = previous?.close?.takeIf { it != 0.0 }?.let { closeChange!! / it * 100 }
    val candleColor = if (point.close >= point.open) AppColor.bullish else AppColor.bearish
    InspectionCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OhlcValue("O", point.open, candleColor)
            OhlcValue("H", point.high, candleColor)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OhlcValue("L", point.low, candleColor)
            OhlcValue("C", point.close, candleColor)
        }
        if (closeChange != null && closePercent != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                ChangeText(closeChange, closePercent)
            }
        }
        Text(
            formatTimestamp(point.timestampMillis),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun EndpointCard(prefix: String, price: Double, point: CandleUiModel, modifier: Modifier) {
    InspectionCard(modifier) {
        Text(
            "$prefix ${formatChartPrice(price)}",
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            formatTimestamp(point.timestampMillis),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DifferenceCard(start: Double, end: Double, modifier: Modifier) {
    val change = end - start
    val percent = start.takeIf { it != 0.0 }?.let { change / it * 100 }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = when {
            change > 0 -> AppColor.bullishSurface
            change < 0 -> AppColor.bearishSurface
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                formatChartPrice(change, signed = true),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                color = directionColor(change)
            )
            Text(percent?.let { formatChartPrice(it, signed = true) + "%" }
                ?: stringResource(R.string.market_chart_change_unavailable),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                color = directionColor(change))
        }
    }
}

@Composable
private fun InspectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = content
        )
    }
}

@Composable
private fun OhlcValue(label: String, value: Double, color: androidx.compose.ui.graphics.Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(formatChartPrice(value), style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun ChangeText(change: Double, percent: Double) {
    Text(
        "${formatChartPrice(change, signed = true)} (${
            formatChartPrice(
                percent,
                signed = true
            )
        }%)", style = MaterialTheme.typography.labelMedium, color = directionColor(change)
    )
}

@Composable
private fun directionColor(value: Double) = when {
    value > 0 -> if (LocalIsDarkTheme.current) green6 else green7
    value < 0 -> if (LocalIsDarkTheme.current) red3 else red6
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

internal fun formatChartPrice(value: Double, signed: Boolean = false): String =
    (if (signed && value > 0) "+" else "") + String.format(Locale.US, "%,.2f", value)

private fun formatTimestamp(timestampMillis: Long): String =
    SimpleDateFormat("dd MMM · HH:mm", Locale.US).format(Date(timestampMillis))

@ThemePreviews
@Composable
private fun PreviewChartInformation() {
    TradingPreview {
        ChartInformation(
            ChartInteractionState().apply { update(listOf(1 to 0, 2 to 12), 30) },
            previewChartCandles,
            ChartType.AREA,
            Modifier
                .fillMaxWidth()
                .padding(8.dp),
        )
    }
}
