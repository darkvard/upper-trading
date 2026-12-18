package com.upper.trading.domain.model

import java.math.BigDecimal
import java.math.MathContext
import java.time.Instant

data class TradeOrderBookDerived(
    val isValid: Boolean,
    val visibleAsksNearestFirst: List<TradeOrderBookLevel>,
    val visibleBidsNearestFirst: List<TradeOrderBookLevel>,
    val spread: BigDecimal?,
    val midPrice: BigDecimal?,
    val spreadPercentage: BigDecimal?,
    val bidQuantity: BigDecimal,
    val askQuantity: BigDecimal,
    val totalQuantity: BigDecimal,
    val maximumLevelQuantity: BigDecimal?,
) {
    val buyFraction: BigDecimal?
        get() = bidQuantity.divideOrNull(totalQuantity)

    val sellFraction: BigDecimal?
        get() = askQuantity.divideOrNull(totalQuantity)
}

object TradeOrderBookCalculations {
    fun calculate(
        snapshot: TradeOrderBookSnapshot,
        expectedInstrumentId: String,
        visibleLevelCount: Int,
    ): TradeOrderBookDerived {
        if (visibleLevelCount <= 0 || snapshot.symbol != expectedInstrumentId ||
            snapshot.snapshotAt.isBlank() || runCatching { Instant.parse(snapshot.snapshotAt) }.isFailure
        ) return invalidResult()

        val bids = snapshot.bids.toValidatedSortedLevels(descending = true) ?: return invalidResult()
        val asks = snapshot.asks.toValidatedSortedLevels(descending = false) ?: return invalidResult()
        val bestBid = bids.firstOrNull()?.price?.toBigDecimalOrNull()
        val bestAsk = asks.firstOrNull()?.price?.toBigDecimalOrNull()
        if (bestBid != null && bestAsk != null && bestAsk < bestBid) return invalidResult()

        val visibleBids = bids.take(visibleLevelCount)
        val visibleAsks = asks.take(visibleLevelCount)
        val bidQuantity = visibleBids.sumQuantities()
        val askQuantity = visibleAsks.sumQuantities()
        val totalQuantity = bidQuantity + askQuantity
        val spread = if (bestBid != null && bestAsk != null) bestAsk - bestBid else null
        val midPrice = if (bestBid != null && bestAsk != null) {
            (bestBid + bestAsk).divide(BigDecimal(2), MathContext.DECIMAL128)
        } else {
            null
        }

        return TradeOrderBookDerived(
            isValid = true,
            visibleAsksNearestFirst = visibleAsks,
            visibleBidsNearestFirst = visibleBids,
            spread = spread,
            midPrice = midPrice,
            spreadPercentage = if (spread != null && midPrice != null && midPrice > BigDecimal.ZERO) {
                spread.multiply(BigDecimal(100)).divide(midPrice, MathContext.DECIMAL128)
            } else {
                null
            },
            bidQuantity = bidQuantity,
            askQuantity = askQuantity,
            totalQuantity = totalQuantity,
            maximumLevelQuantity = (visibleBids + visibleAsks)
                .mapNotNull { it.quantity.toBigDecimalOrNull() }
                .maxOrNull(),
        )
    }

    private fun List<TradeOrderBookLevel>.toValidatedSortedLevels(
        descending: Boolean,
    ): List<TradeOrderBookLevel>? {
        val parsed = map { level ->
            val price = level.price.toBigDecimalOrNull() ?: return null
            val quantity = level.quantity.toBigDecimalOrNull() ?: return null
            if (price <= BigDecimal.ZERO || quantity <= BigDecimal.ZERO) return null
            Triple(level, price, quantity)
        }
        if (parsed.map { it.second.stripTrailingZeros() }.distinct().size != parsed.size) return null
        val comparator = compareBy<Triple<TradeOrderBookLevel, BigDecimal, BigDecimal>> { it.second }
        return parsed.sortedWith(if (descending) comparator.reversed() else comparator).map { it.first }
    }

    private fun List<TradeOrderBookLevel>.sumQuantities(): BigDecimal =
        fold(BigDecimal.ZERO) { total, level -> total + level.quantity.toBigDecimal() }

    private fun invalidResult() = TradeOrderBookDerived(
        isValid = false,
        visibleAsksNearestFirst = emptyList(),
        visibleBidsNearestFirst = emptyList(),
        spread = null,
        midPrice = null,
        spreadPercentage = null,
        bidQuantity = BigDecimal.ZERO,
        askQuantity = BigDecimal.ZERO,
        totalQuantity = BigDecimal.ZERO,
        maximumLevelQuantity = null,
    )
}

private fun BigDecimal.divideOrNull(divisor: BigDecimal): BigDecimal? =
    takeIf { divisor > BigDecimal.ZERO }
        ?.divide(divisor, MathContext.DECIMAL128)
