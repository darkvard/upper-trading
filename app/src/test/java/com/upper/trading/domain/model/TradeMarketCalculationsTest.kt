package com.upper.trading.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TradeMarketCalculationsTest {
    @Test
    fun `supply ratio uses decimal arithmetic`() {
        val result = TradeMarketCalculations.supplyRatio("19800000", "21000000")

        assertEquals("0.9428571428571428571428571428571429", result?.fraction?.toString())
        assertEquals(
            0,
            result?.percentage?.compareTo("94.28571428571428571428571428571429".toBigDecimal()),
        )
    }

    @Test
    fun `supply ratio rejects missing or inconsistent supplies`() {
        assertNull(TradeMarketCalculations.supplyRatio(null, "21000000"))
        assertNull(TradeMarketCalculations.supplyRatio("1", "0"))
        assertNull(TradeMarketCalculations.supplyRatio("-1", "10"))
        assertNull(TradeMarketCalculations.supplyRatio("11", "10"))
    }
}
