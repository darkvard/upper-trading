package com.upper.trading.domain.model

import java.math.BigDecimal
import java.math.MathContext

data class TradeSupplyRatio(
    val fraction: BigDecimal,
    val percentage: BigDecimal,
)

object TradeMarketCalculations {
    fun supplyRatio(circulatingSupply: String?, maximumSupply: String?): TradeSupplyRatio? {
        val circulating = circulatingSupply?.toBigDecimalOrNull() ?: return null
        val maximum = maximumSupply?.toBigDecimalOrNull() ?: return null
        if (circulating < BigDecimal.ZERO || maximum <= BigDecimal.ZERO || circulating > maximum) {
            return null
        }
        val fraction = circulating.divide(maximum, MathContext.DECIMAL128)
        return TradeSupplyRatio(
            fraction = fraction,
            percentage = fraction.multiply(BigDecimal(100)),
        )
    }
}
