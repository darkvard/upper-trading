package com.upper.trading.data.local.datasource

import androidx.annotation.DrawableRes
import com.upper.trading.R
import java.util.Locale

data class MarketTickerVisual(
    @param:DrawableRes val iconRes: Int? = null,
    val fallbackColorArgb: Long,
)

object MarketLocalDataSource {

    private val tickerIconResources = mapOf(
        "BTC" to R.drawable.img_crypto_btc_filled,
        "ETH" to R.drawable.img_article_ethereum_filled,
        "MATIC" to R.drawable.img_crypto_matic_filled,
        "XMY" to R.drawable.img_crypto_xmy_filled,
        "XRP" to R.drawable.img_crypto_xrp_filled,
        "BCH" to R.drawable.img_crypto_bch_filled,
        "DOGE" to R.drawable.img_crypto_doge_filled,
        "LTC" to R.drawable.img_crypto_ltc_filled,
    )

    private val fallbackColorPalette = longArrayOf(
        0xFF8164E9,
        0xFF613DE4,
        0xFF3A2589,
        0xFF566FAE,
        0xFF425EA5,
        0xFF2C854D,
        0xFF1E5933,
        0xFF935F07,
        0xFF623F04,
        0xFFC13737,
        0xFF932929,
        0xFF661C1C,
        0xFF967A0D,
        0xFF645208,
        0xFF4E31B6,
        0xFF2E4D9B,
        0xFF3BB266,
    )

    fun visualFor(asset: String): MarketTickerVisual {
        val normalizedAsset = asset.uppercase(Locale.ROOT)
        return MarketTickerVisual(
            iconRes = tickerIconResources[normalizedAsset],
            fallbackColorArgb = fallbackColorPalette[
                Math.floorMod(normalizedAsset.hashCode(), fallbackColorPalette.size)
            ],
        )
    }
}
