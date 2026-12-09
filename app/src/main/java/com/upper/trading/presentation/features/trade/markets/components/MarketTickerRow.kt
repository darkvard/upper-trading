package com.upper.trading.presentation.features.trade.markets.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.TickerAssetClass
import com.upper.trading.domain.model.TickerItem
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.shimmer.SharedShimmer
import com.upper.trading.presentation.components.shimmer.ShimmerShapeSlot
import com.upper.trading.presentation.components.shimmer.ShimmerTextSlot
import com.upper.trading.presentation.features.trade.markets.MarketsState.ChangeDirection
import com.upper.trading.presentation.features.trade.markets.MarketsState.TickerRow
import com.upper.trading.presentation.theme.AppColor
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

private val tickerRowShape = RoundedCornerShape(4.dp)

internal fun TickerItem.toMarketTickerRowModel(): TickerRow {
    val asset = baseAsset.ifBlank { symbol.substringBefore('_') }
    return TickerRow(
        symbol = symbol,
        baseAsset = asset,
        name = baseName.ifBlank { asset },
        localFiatDisplay = localFiatDisplay,
        lastPrice = lastPrice,
        quoteAsset = quoteAsset,
        change24HPercent = change24HPercent,
        isHot = isHot,
        icon = when (assetClass) {
            TickerAssetClass.CRYPTO -> when (asset.uppercase(Locale.ROOT)) {
                "BTC" -> R.drawable.img_crypto_btc_filled
                "ETH" -> R.drawable.img_article_ethereum_filled
                "MATIC" -> R.drawable.img_crypto_matic_filled
                "XMY" -> R.drawable.img_crypto_xmy_filled
                "XRP" -> R.drawable.img_crypto_xrp_filled
                "BCH" -> R.drawable.img_crypto_bch_filled
                "DOGE" -> R.drawable.img_crypto_doge_filled
                "LTC" -> R.drawable.img_crypto_ltc_filled
                else -> R.drawable.ic_wallet_outline
            }
            TickerAssetClass.STOCKS, TickerAssetClass.INDICES -> R.drawable.ic_chart_linear
            TickerAssetClass.FOREX -> R.drawable.ic_exchange
            TickerAssetClass.COMMODITIES -> R.drawable.ic_markets_outline
            TickerAssetClass.UNKNOWN -> R.drawable.ic_wallet_outline
        },
    )
}

@Composable
internal fun MarketTickerRow(asset: TickerRow, onClick: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val changeText = remember(locale, asset.change24HPercent) {
        NumberFormat.getPercentInstance(locale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
            if (this is DecimalFormat && asset.changeDirection == ChangeDirection.Up) {
                positivePrefix = "+$positivePrefix"
            }
        }.format(if (asset.change24HPercent == 0.0) 0.0 else asset.change24HPercent / 100.0)
    }

    MarketTickerRowLayout(
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        icon = {
            if (asset.icon == R.drawable.ic_wallet_outline || asset.icon == R.drawable.ic_chart_linear ||
                asset.icon == R.drawable.ic_exchange || asset.icon == R.drawable.ic_markets_outline
            ) {
                Icon(painterResource(asset.icon), contentDescription = null, modifier = Modifier.size(40.dp))
            } else {
                Image(
                    painter = painterResource(asset.icon),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(tickerRowShape),
                )
            }
        },
        name = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    asset.baseAsset,
                    modifier = Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (asset.isHot) {
                    Icon(
                        painterResource(R.drawable.ic_fire),
                        contentDescription = stringResource(R.string.market_filter_hot),
                        modifier = Modifier.size(16.dp),
                        tint = AppColor.warning,
                    )
                }
            }
            Text(
                asset.name,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        quote = {
            Text(
                text = changeText,
                style = MaterialTheme.typography.bodySmall,
                color = when (asset.changeDirection) {
                    ChangeDirection.Up -> AppColor.bullish
                    ChangeDirection.Down -> AppColor.bearish
                    ChangeDirection.Flat -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Text(
                text = when {
                    asset.localFiatDisplay.isNotBlank() -> asset.localFiatDisplay
                    asset.lastPrice.isBlank() -> stringResource(R.string.market_price_unavailable)
                    asset.quoteAsset.isBlank() -> asset.lastPrice
                    else -> stringResource(R.string.market_price_with_quote, asset.lastPrice, asset.quoteAsset)
                },
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Composable
internal fun MarketTickerRowSkeleton(shimmer: SharedShimmer) {
    MarketTickerRowLayout(
        icon = { ShimmerShapeSlot(shimmer, Modifier.size(40.dp), tickerRowShape) },
        name = {
            ShimmerTextSlot(R.string.main_preview_asset_symbol, shimmer, MaterialTheme.typography.titleSmall, 42.dp)
            ShimmerTextSlot(R.string.main_preview_asset_name, shimmer, MaterialTheme.typography.bodySmall, 60.dp)
        },
        quote = {
            ShimmerTextSlot(R.string.main_preview_change, shimmer, MaterialTheme.typography.bodySmall, 40.dp)
            ShimmerTextSlot(R.string.main_preview_price, shimmer, MaterialTheme.typography.titleSmall, 72.dp)
        },
    )
}

@Composable
private fun MarketTickerRowLayout(
    icon: @Composable () -> Unit,
    name: @Composable () -> Unit,
    quote: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tickerRowShape)
            .background(
                if (LocalIsDarkTheme.current) {
                    MaterialTheme.colorScheme.surface
                } else lerp(
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.outline,
                    0.06f
                )
            )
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
    TickerItem("BTC_USDT", "BTC", "Bitcoin", localFiatDisplay = "₽ 3 425 524,0", change24HPercent = 3.25, isHot = true),
    TickerItem("XRP_USDT", "XRP", "Ripple", localFiatDisplay = "₽ 61,9", change24HPercent = -4.31),
    TickerItem("LTC_USDT", "LTC", "Litecoin", localFiatDisplay = "₽ 6 882,0"),
).map(TickerItem::toMarketTickerRowModel)

@ThemePreviews
@Composable
private fun PreviewMarketsContentReady() {
    TradingPreview {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MarketTickerRow(previewMarketTickers.first(), onClick = {})
            LoadingContent { shimmer, _ ->
                MarketTickerRowSkeleton(shimmer)
            }
        }
    }
}
