@file:OptIn(ExperimentalMaterial3Api::class)

package com.upper.trading.presentation.features.trade.home.services.components

import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.features.trade.home.services.TradeServicesHomeIntent
import com.upper.trading.presentation.components.layout.SectionColumn
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipState
import androidx.compose.material3.TooltipScope
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.TradeDataCoverage
import com.upper.trading.domain.model.TradeMarketBreadth
import com.upper.trading.domain.model.TradePriceReferencePolicy
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.presentation.theme.AppColor
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import com.upper.trading.presentation.theme.green7
import com.upper.trading.presentation.theme.red7

@Composable
internal fun MarketPulseSection(
    breadth: TradeMarketBreadth?,
    tooltipState: TooltipState,
    onIntent: (TradeServicesHomeIntent) -> Unit,
    isLoading: Boolean = false,
) {
    SectionColumn(title = stringResource(R.string.services_market_pulse), isLoading = isLoading) {
        MarketPulseCard(breadth, tooltipState, onIntent, isLoading)
    }
}

@Composable
private fun MarketPulseCard(
    breadth: TradeMarketBreadth?,
    tooltipState: TooltipState,
    onIntent: (TradeServicesHomeIntent) -> Unit,
    isLoading: Boolean = false,
) {
    val advancing = breadth?.advancingPercentage
    val declining = breadth?.decliningPercentage
    val total = ((advancing ?: 0) + (declining ?: 0)).coerceAtLeast(1)
    val advancingWeight = (advancing ?: 0).toFloat() / total
    val infoDescription = stringResource(R.string.services_breadth_info)
    val advancingColor = if (LocalIsDarkTheme.current) {
        lerp(AppColor.bullish, MaterialTheme.colorScheme.onSurface, 0.26f)
    } else {
        green7
    }
    val decliningColor = if (LocalIsDarkTheme.current) {
        lerp(AppColor.bearish, MaterialTheme.colorScheme.onSurface, 0.30f)
    } else {
        red7
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .heightIn(min = 104.dp)
            .padding(top = 6.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerSlotText(
                isLoading,
                text = stringResource(R.string.services_market_breadth),
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(),
                maxLines = 1,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Shimmer(
                isLoading,
                RoundedCornerShape(50),
                Modifier.size(18.dp),
                Modifier.size(32.dp),
                Alignment.Center
            ) {
                TooltipBox(
                    positionProvider = rememberMarketPulseTooltipPosition(),
                    tooltip = {
                        MarketPulseTooltip({ Text(stringResource(R.string.services_breadth_title)) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(stringResource(R.string.services_breadth_description))
                                BreadthTooltipRow(
                                    color = advancingColor,
                                    title = stringResource(R.string.services_advancing),
                                    description = stringResource(R.string.services_breadth_advancing_description),
                                )
                                BreadthTooltipRow(
                                    color = decliningColor,
                                    title = stringResource(R.string.services_declining),
                                    description = stringResource(R.string.services_breadth_declining_description),
                                )
                                Text(stringResource(R.string.services_breadth_note))
                            }
                        }
                    },
                    state = tooltipState,
                    onDismissRequest = tooltipState::dismiss,
                    focusable = true,
                    enableUserInput = false,
                ) {
                    IconButton(
                        onClick = { onIntent(TradeServicesHomeIntent.MarketBreadthInfoClick) },
                        modifier = Modifier
                            .size(32.dp)
                            .semantics { contentDescription = infoDescription },
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.Bottom) {
            ShimmerSlotText(
                isLoading,
                text = advancing?.let { stringResource(R.string.services_percentage_negative, it) }
                    ?: stringResource(R.string.services_value_unavailable),
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                fontWeight = FontWeight.SemiBold,
                color = advancingColor,
                modifier = Modifier.weight(1f),
            )
            ShimmerSlotText(
                isLoading,
                text = declining?.let { stringResource(R.string.services_percentage_negative, it) }
                    ?: stringResource(R.string.services_value_unavailable),
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                fontWeight = FontWeight.SemiBold,
                color = decliningColor,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
            )
        }
        Shimmer(
            isLoading,
            RoundedCornerShape(4.dp),
            Modifier.fillMaxSize(),
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            ) {
                Box(
                    Modifier
                        .weight(advancingWeight.coerceIn(0.01f, 0.99f))
                        .fillMaxSize()
                        .background(advancingColor)
                )
                Box(
                    Modifier
                        .weight((1f - advancingWeight).coerceIn(0.01f, 0.99f))
                        .fillMaxSize()
                        .background(decliningColor)
                )
            }
        }
        Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp)) {
            ShimmerSlotText(
                isLoading,
                stringResource(R.string.services_advancing),
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(),
                maxLines = 1,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ShimmerSlotText(
                isLoading,
                stringResource(R.string.services_declining),
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(),
                maxLines = 1,
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Keeps the popup inside the horizontal screen gutters when the anchor is near an edge. */
@Composable
internal fun rememberMarketPulseTooltipPosition(): PopupPositionProvider {
    val margin = with(LocalDensity.current) { 16.dp.roundToPx() }
    val position = TooltipDefaults.rememberTooltipPositionProvider(
        TooltipAnchorPosition.Below,
        spacingBetweenTooltipAndAnchor = 2.dp,
    )
    return remember(margin, position) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val offset = position.calculatePosition(
                    anchorBounds,
                    windowSize,
                    layoutDirection,
                    popupContentSize
                )
                val maxX =
                    (windowSize.width - popupContentSize.width - margin).coerceAtLeast(margin)
                return offset.copy(x = offset.x.coerceIn(margin, maxX))
            }
        }
    }
}

/** Reusable rich tooltip shell with the Market Pulse anchor arrow and theme colors. */
@Composable
internal fun TooltipScope.MarketPulseTooltip(
    title: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val windowWidth = LocalWindowInfo.current.containerSize.width
    val maxWidth = with(LocalDensity.current) {
        (windowWidth.toDp() - 32.dp).coerceIn(1.dp, 334.dp)
    }
    val colors = MaterialTheme.colorScheme
    val container = if (LocalIsDarkTheme.current) {
        lerp(colors.background, colors.onSurface, 0.09f)
    } else {
        colors.surface
    }
    var anchorCenter by remember { mutableStateOf(Offset.Unspecified) }
    Box(
        Modifier
            .widthIn(max = maxWidth)
            .onGloballyPositioned { popup ->
                val anchor = obtainAnchorBounds()
                if (anchor != null && anchor.isAttached) {
                    anchorCenter = anchor.positionOnScreen() - popup.positionOnScreen() +
                            Offset(anchor.size.width / 2f, anchor.size.height / 2f)
                }
            }
            .drawBehind {
                if (anchorCenter == Offset.Unspecified) return@drawBehind
                val halfWidth = 6.dp.toPx()
                val tipX = anchorCenter.x.coerceIn(
                    halfWidth,
                    (size.width - halfWidth).coerceAtLeast(halfWidth)
                )
                val aboveAnchor = anchorCenter.y > size.height / 2f
                val tipY = if (aboveAnchor) size.height else 0f
                val baseY = if (aboveAnchor) size.height - halfWidth else halfWidth
                drawPath(
                    Path().apply {
                        moveTo(tipX, tipY)
                        lineTo(tipX - halfWidth, baseY)
                        lineTo(tipX + halfWidth, baseY)
                        close()
                    },
                    container,
                )
            }
            .padding(vertical = 6.dp),
    ) {
        RichTooltip(
            shape = RoundedCornerShape(12.dp),
            colors = TooltipDefaults.richTooltipColors(
                containerColor = container,
                titleContentColor = colors.onSurface,
                contentColor = colors.onSurfaceVariant,
            ),
            title = title,
            text = content,
        )
    }
}

@Composable
private fun BreadthTooltipRow(color: Color, title: String, description: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier
                .padding(top = 6.dp)
                .size(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(color)
        )
        Column {
            Text(title, color = color, fontWeight = FontWeight.SemiBold)
            Text(description)
        }
    }
}

@Composable
private fun MarketPulsePreview(tooltipVisible: Boolean, modifier: Modifier = Modifier) {
    TradingPreview(modifier = modifier) {
        MarketPulseSection(
            breadth = TradeMarketBreadth(
                category = TradeTickerCategory.ALL,
                advancingCount = 64,
                decliningCount = 36,
                unchangedCount = 0,
                eligibleInstrumentCount = 100,
                advancingPercentage = 64,
                decliningPercentage = 36,
                referencePolicy = TradePriceReferencePolicy.MIXED_PROVIDER_REFERENCE,
                dataCoverage = TradeDataCoverage.TRACKED_UNIVERSE,
            ),
            tooltipState = rememberTooltipState(
                initialIsVisible = tooltipVisible,
                isPersistent = true,
            ),
            onIntent = {},
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketPulseSection() {
    MarketPulsePreview(tooltipVisible = false)
}

@ThemePreviews
@Composable
private fun PreviewTradeMarketPulseTooltip() {
    MarketPulsePreview(
        tooltipVisible = true,
        modifier = Modifier.heightIn(min = 440.dp),
    )
}
