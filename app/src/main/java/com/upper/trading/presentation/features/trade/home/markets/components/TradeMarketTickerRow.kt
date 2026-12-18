package com.upper.trading.presentation.features.trade.home.markets.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.data.local.datasource.MarketLocalDataSource
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.Shimmer
import com.upper.trading.presentation.components.shimmer.ShimmerSlotText
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState.ChangeDirection
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState.TickerIcon
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState.TickerRow
import com.upper.trading.presentation.theme.AppColor
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

private val tickerRowShape = RoundedCornerShape(4.dp)

internal fun TradeTickerItem.toTradeMarketTickerRowModel(): TickerRow {
    val asset = baseAsset.ifBlank { symbol.substringBefore('_') }
    val normalizedAsset = asset.uppercase(Locale.ROOT)
    val visual = MarketLocalDataSource.visualFor(normalizedAsset)
    return TickerRow(
        id = id,
        symbol = symbol,
        baseAsset = asset,
        name = baseName.ifBlank { asset },
        localFiatDisplay = localFiatDisplay,
        lastPrice = lastPrice,
        quoteAsset = quoteAsset,
        change24HPercent = change24HPercent,
        isHot = isHot,
        isFavorite = isFavorite,
        icon = visual.iconRes?.let(TickerIcon::Resource)
            ?: TickerIcon.Letter(
                value = normalizedAsset.firstOrNull()?.toString() ?: "?",
                colorArgb = visual.fallbackColorArgb,
            ),
    )
}

@Composable
internal fun TradeMarketTickerRow(asset: TickerRow?, onClick: () -> Unit) {
    val isLoading = asset == null
    val locale = LocalConfiguration.current.locales[0]
    val changeText = if (asset == null) "" else remember(locale, asset.change24HPercent) {
        NumberFormat.getPercentInstance(locale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
            if (this is DecimalFormat && asset.changeDirection == ChangeDirection.Up) {
                positivePrefix = "+$positivePrefix"
            }
        }.format(if (asset.change24HPercent == 0.0) 0.0 else asset.change24HPercent / 100.0)
    }

    TradeMarketTickerRowLayout(
        modifier = if (isLoading) Modifier else Modifier.clickable(
            role = Role.Button,
            onClick = onClick
        ),
        icon = {
            Shimmer(isLoading, tickerRowShape, Modifier.fillMaxSize(), Modifier.size(40.dp)) {
                when (val icon = checkNotNull(asset).icon) {
                    is TickerIcon.Resource -> Image(
                        painter = painterResource(icon.id),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(tickerRowShape),
                    )

                    is TickerIcon.Letter -> Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(tickerRowShape)
                            .background(Color(icon.colorArgb)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = icon.value,
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        },
        name = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShimmerSlotText(
                    isLoading, asset?.baseAsset.orEmpty(), MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f, fill = false), placeholderWidth = 42.dp,
                )
                if (asset?.isHot == true) {
                    Icon(
                        painterResource(R.drawable.ic_fire),
                        contentDescription = stringResource(R.string.market_filter_hot),
                        modifier = Modifier.size(16.dp),
                        tint = AppColor.warning,
                    )
                }
            }
            ShimmerSlotText(
                isLoading,
                asset?.name.orEmpty(),
                MaterialTheme.typography.bodySmall,
                placeholderWidth = 60.dp
            )
        },
        quote = {
            ShimmerSlotText(
                isLoading, changeText, MaterialTheme.typography.bodySmall,
                placeholderWidth = 40.dp,
                textAlign = TextAlign.End,
                color = when (asset?.changeDirection) {
                    ChangeDirection.Up -> AppColor.bullish
                    ChangeDirection.Down -> AppColor.bearish
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            ShimmerSlotText(
                isLoading,
                text = when {
                    asset == null -> ""
                    asset.localFiatDisplay.isNotBlank() -> asset.localFiatDisplay
                    asset.lastPrice.isBlank() -> stringResource(R.string.market_price_unavailable)
                    asset.quoteAsset.isBlank() -> asset.lastPrice
                    else -> stringResource(
                        R.string.market_price_with_quote,
                        asset.lastPrice,
                        asset.quoteAsset
                    )
                },
                style = MaterialTheme.typography.titleSmall,
                placeholderWidth = 72.dp,
                textAlign = TextAlign.End,
            )
        },
    )
}

@Composable
private fun TradeMarketTickerRowLayout(
    icon: @Composable () -> Unit,
    name: @Composable () -> Unit,
    quote: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tickerRowShape)
            .background(MaterialTheme.colorScheme.surface)
            .then(modifier)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            name()
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            quote()
        }
    }
}

internal val previewMarketTickers = listOf(
    TradeTickerItem(
        "BTC_USDT",
        "BTC",
        "Bitcoin",
        localFiatDisplay = "₽ 3 425 524,0",
        change24HPercent = 3.25,
        isHot = true
    ),
    TradeTickerItem(
        "SOL_USDT",
        "SOL",
        "Solana",
        localFiatDisplay = "₽ 13 648,8",
        change24HPercent = 4.28
    ),
    TradeTickerItem(
        "XRP_USDT",
        "XRP",
        "Ripple",
        localFiatDisplay = "₽ 61,9",
        change24HPercent = -4.31
    ),
    TradeTickerItem("LTC_USDT", "LTC", "Litecoin", localFiatDisplay = "₽ 6 882,0"),
).map(TradeTickerItem::toTradeMarketTickerRowModel)

@ThemePreviews
@Composable
private fun PreviewTradeMarketsContentReady() {
    TradingPreview {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TradeMarketTickerRow(previewMarketTickers.first(), onClick = {})
            TradeMarketTickerRow(previewMarketTickers[1], onClick = {})
            LoadingContent {
                TradeMarketTickerRow(asset = null, onClick = {})
            }
        }
    }
}
