package com.upper.trading.presentation.features.trade.services.components

import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.features.trade.services.TradeServicesIntent
import com.upper.trading.presentation.components.layout.SectionColumn
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.features.trade.services.categoryLabel
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import com.upper.trading.data.local.datasource.MarketLocalDataSource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.TradeActivityHighlight
import com.upper.trading.domain.model.TradeActivityHighlightReason
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.presentation.theme.AppColor

@Composable
internal fun ActivityHighlightsSection(
    highlights: List<TradeActivityHighlight>,
    onIntent: (TradeServicesIntent) -> Unit,
    isLoading: Boolean = false,
) {
    SectionColumn(
        title = stringResource(R.string.services_activity_highlights),
        isLoading = isLoading,
        action = {
            ShimmerSlotText(
                isLoading, text = stringResource(R.string.see_all),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = if (isLoading) Modifier else Modifier
                    .clickable {
                        onIntent(
                            TradeServicesIntent.SeeAllHighlightsClick
                        )
                    }
                    .basicMarquee(),
                maxLines = 1,
            )
        },
    ) {
        if (!isLoading && highlights.isEmpty()) {
            Text(
                stringResource(R.string.services_empty),
                modifier = Modifier.padding(16.dp)
            )
        } else {
            BoxWithConstraints {
                val pages: List<List<TradeActivityHighlight?>> =
                    if (isLoading) List(2) { List(3) { null } } else highlights.chunked(3)
                val pagerState = rememberPagerState(pageCount = { pages.size })
                HorizontalPager(
                    state = pagerState,
                    pageSize = PageSize.Fixed(maxWidth * 0.8f),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp,
                    verticalAlignment = Alignment.Top,
                    userScrollEnabled = !isLoading,
                    key = { pages[it].firstOrNull()?.instrumentId ?: it },
                ) { page ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        pages[page].forEach { highlight ->
                            ActivityHighlightRow(highlight) {
                                highlight?.let { onIntent(TradeServicesIntent.HighlightClick(it.instrumentId)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityHighlightRow(highlight: TradeActivityHighlight?, onClick: () -> Unit) {
    val positive = (highlight?.priceChangePercent ?: 0.0) >= 0.0
    val symbol = highlight?.symbol.orEmpty()
    val visual = remember(symbol) { MarketLocalDataSource.visualFor(symbol) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .then(
                if (highlight == null) Modifier else Modifier.clickable(
                    role = Role.Button,
                    onClick = onClick
                )
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Shimmer(
            highlight == null,
            RoundedCornerShape(10.dp),
            Modifier.fillMaxSize(),
            Modifier.size(36.dp)
        ) {
            if (visual.iconRes != null) {
                Image(
                    painter = painterResource(visual.iconRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(visual.fallbackColorArgb)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(symbol.take(1), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ShimmerSlotText(
                highlight == null,
                symbol,
                modifier = Modifier.basicMarquee(),
                maxLines = 1,
                style = MaterialTheme.typography.titleSmall,
            )
            ShimmerSlotText(
                highlight == null,
                highlight?.let { categoryLabel(it.category) }.orEmpty(),
                modifier = Modifier.basicMarquee(),
                maxLines = 1,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(
            modifier = Modifier.weight(1.5f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ShimmerSlotText(
                highlight == null,
                text = highlight?.priceChangePercent?.let {
                    stringResource(
                        if (positive) R.string.services_highlight_percentage_positive
                        else R.string.services_highlight_percentage_negative,
                        it,
                    )
                } ?: stringResource(R.string.services_value_unavailable),
                modifier = Modifier.basicMarquee(),
                maxLines = 1,
                color = if (positive) AppColor.bullish else AppColor.bearish,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            ShimmerSlotText(
                highlight == null,
                highlight?.let { highlightReason(it) }.orEmpty(),
                modifier = Modifier.basicMarquee(),
                maxLines = 1,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun highlightReason(highlight: TradeActivityHighlight): String = when (highlight.reason) {
    TradeActivityHighlightReason.RELATIVE_VOLUME_SURGE -> highlight.relativeVolume?.let {
        stringResource(R.string.services_highlight_relative_volume, it)
    } ?: stringResource(R.string.services_highlight_price_movement)

    TradeActivityHighlightReason.SIGNIFICANT_PRICE_MOVEMENT -> stringResource(R.string.services_highlight_price_movement)
    TradeActivityHighlightReason.HIGH_VOLATILITY -> stringResource(R.string.services_highlight_volatility)
}

internal fun previewHighlights() = listOf(
    TradeActivityHighlight(
        "BTC_USDT",
        "BTC",
        "Bitcoin",
        TradeTickerCategory.CRYPTO,
        3.25,
        com.upper.trading.domain.model.TradePriceReferencePolicy.ROLLING_24_HOURS,
        TradeActivityHighlightReason.RELATIVE_VOLUME_SURGE,
        2.4,
        null,
        "24H",
        "2026-12-10T09:06:00Z",
        "preview"
    ),
    TradeActivityHighlight(
        "AAPL",
        "AAPL",
        "Apple",
        TradeTickerCategory.STOCKS,
        1.82,
        com.upper.trading.domain.model.TradePriceReferencePolicy.PREVIOUS_SESSION_CLOSE,
        TradeActivityHighlightReason.RELATIVE_VOLUME_SURGE,
        3.1,
        null,
        "1D",
        "2026-12-10T09:06:00Z",
        "preview"
    ),
    TradeActivityHighlight(
        "EUR_USD",
        "EUR/USD",
        "Euro / US Dollar",
        TradeTickerCategory.FOREX,
        -0.85,
        com.upper.trading.domain.model.TradePriceReferencePolicy.PREVIOUS_SESSION_CLOSE,
        TradeActivityHighlightReason.SIGNIFICANT_PRICE_MOVEMENT,
        null,
        null,
        "24H",
        "2026-12-10T09:06:00Z",
        "preview"
    ),
    TradeActivityHighlight(
        "NVDA",
        "NVDA",
        "NVIDIA",
        TradeTickerCategory.STOCKS,
        4.82,
        com.upper.trading.domain.model.TradePriceReferencePolicy.PREVIOUS_SESSION_CLOSE,
        TradeActivityHighlightReason.RELATIVE_VOLUME_SURGE,
        3.1,
        null,
        "1D",
        "2026-12-10T09:06:00Z",
        "preview"
    ),
    TradeActivityHighlight(
        "MSFT",
        "MSFT",
        "Microsoft",
        TradeTickerCategory.STOCKS,
        -1.42,
        com.upper.trading.domain.model.TradePriceReferencePolicy.PREVIOUS_SESSION_CLOSE,
        TradeActivityHighlightReason.SIGNIFICANT_PRICE_MOVEMENT,
        null,
        null,
        "1D",
        "2026-12-10T09:06:00Z",
        "preview"
    ),
    TradeActivityHighlight(
        "GBP_USD",
        "GBP/USD",
        "British Pound / US Dollar",
        TradeTickerCategory.FOREX,
        0.62,
        com.upper.trading.domain.model.TradePriceReferencePolicy.PREVIOUS_SESSION_CLOSE,
        TradeActivityHighlightReason.SIGNIFICANT_PRICE_MOVEMENT,
        null,
        null,
        "1D",
        "2026-12-10T09:06:00Z",
        "preview"
    ),
)

@ThemePreviews
@Composable
private fun PreviewActivityHighlights() {
    TradingPreview {
        ActivityHighlightsSection(
            highlights = previewHighlights(),
            onIntent = {},
        )
    }
}
