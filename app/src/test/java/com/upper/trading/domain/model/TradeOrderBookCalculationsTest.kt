package com.upper.trading.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeOrderBookCalculationsTest {
    @Test
    fun `selects nearest levels before ordering the ask presentation`() {
        val result = TradeOrderBookCalculations.calculate(snapshot(), "BTC_USDT", visibleLevelCount = 3)

        assertTrue(result.isValid)
        assertEquals(listOf("36454.0", "36454.1", "36454.2"), result.visibleAsksNearestFirst.map { it.price })
        assertEquals(listOf("36453.8", "36453.7", "36453.6"), result.visibleBidsNearestFirst.map { it.price })
        assertEquals("0.2", result.spread?.toPlainString())
        assertEquals("36453.9", result.midPrice?.stripTrailingZeros()?.toPlainString())
        assertEquals(0, result.spreadPercentage?.compareTo("0.0005486381429696136764516279465297266".toBigDecimal()))
    }

    @Test
    fun `visible depth totals use only selected levels and a shared maximum`() {
        val result = TradeOrderBookCalculations.calculate(snapshot(), "BTC_USDT", visibleLevelCount = 3)

        assertEquals("0.250", result.bidQuantity.toPlainString())
        assertEquals("0.205", result.askQuantity.toPlainString())
        assertEquals("0.455", result.totalQuantity.toPlainString())
        assertEquals(0, result.buyFraction?.compareTo("0.250".toBigDecimal().divide("0.455".toBigDecimal(), 34, java.math.RoundingMode.HALF_UP)))
        assertEquals("0.100", result.maximumLevelQuantity?.toPlainString())
    }

    @Test
    fun `rejects crossed books and instrument identity mismatch`() {
        assertFalse(
            TradeOrderBookCalculations.calculate(
                snapshot().copy(asks = listOf(TradeOrderBookLevel("36453.7", "0.1"))),
                "BTC_USDT",
                3,
            ).isValid,
        )
        assertFalse(TradeOrderBookCalculations.calculate(snapshot(), "ETH_USDT", 3).isValid)
    }

    @Test
    fun `missing market side leaves spread unavailable while valid visible ratio remains`() {
        val result = TradeOrderBookCalculations.calculate(
            snapshot().copy(asks = emptyList()),
            "BTC_USDT",
            3,
        )

        assertTrue(result.isValid)
        assertNull(result.spread)
        assertNull(result.midPrice)
        assertNull(result.spreadPercentage)
        assertEquals("1", result.buyFraction?.stripTrailingZeros()?.toPlainString())
        assertEquals("0", result.sellFraction?.stripTrailingZeros()?.toPlainString())
    }

    private fun snapshot() = TradeOrderBookSnapshot(
        symbol = "BTC_USDT",
        venue = "UPPER_DEMO",
        snapshotAt = "2026-12-14T16:15:00Z",
        lastUpdateId = 1,
        asks = listOf(
            TradeOrderBookLevel("36454.0", "0.065"),
            TradeOrderBookLevel("36454.1", "0.075"),
            TradeOrderBookLevel("36454.2", "0.065"),
            TradeOrderBookLevel("36455.0", "9.0"),
        ),
        bids = listOf(
            TradeOrderBookLevel("36453.8", "0.060"),
            TradeOrderBookLevel("36453.7", "0.090"),
            TradeOrderBookLevel("36453.6", "0.100"),
        ),
    )
}
