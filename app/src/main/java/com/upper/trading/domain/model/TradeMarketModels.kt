package com.upper.trading.domain.model

data class TradeTradingSymbolRule(
    val symbol: String = "",
    val baseAsset: String = "",
    val quoteAsset: String = "",
    val status: TradeTradingSymbolStatus,
    val minOrderQty: String = "",
    val maxOrderQty: String = "",
    val minNotionalQuote: String = "",
    val priceTickSize: String = "",
    val qtyStepSize: String = "",
    val makerFeeRate: String = "",
    val takerFeeRate: String = "",
)

data class TradeTickerItem(
    val symbol: String = "",
    val baseAsset: String = "",
    val baseName: String = "",
    val quoteAsset: String = "",
    val lastPrice: String = "",
    val localFiatDisplay: String = "",
    val change24HPercent: Double = 0.0,
    val high24H: String = "",
    val low24H: String = "",
    val volume24HQuote: String = "",
    val isHot: Boolean = false,
    val isFavorite: Boolean = false,
    val assetClass: TradeTickerAssetClass = TradeTickerAssetClass.CRYPTO,
)

data class TradeWatchlistSymbolParams(
    val symbol: String,
)

data class TradeMarketCandle(
    val timestamp: Long = 0L,
    val open: String = "",
    val high: String = "",
    val low: String = "",
    val close: String = "",
    val volume: String = "",
)

data class TradeOrderBookLevel(
    val price: String = "",
    val quantity: String = "",
    val total: String = "",
    val depthRatio: Double = 0.0,
)

data class TradeOrderBookSnapshot(
    val symbol: String = "",
    val lastUpdateId: Long = 0L,
    val lastPrice: String = "",
    val priceDirection: TradePriceDirection,
    val localFiatDisplay: String = "",
    val asks: List<TradeOrderBookLevel> = emptyList(),
    val bids: List<TradeOrderBookLevel> = emptyList(),
)

data class TradeMarketTrade(
    val tradeId: String = "",
    val price: String = "",
    val quantity: String = "",
    val total: String = "",
    val takerSide: TradingSide,
    val executedAt: String = "",
)

enum class TradeTradingSymbolStatus {
    TRADING,
    HALTED,
}

enum class TradeTickerCategory {
    ALL,
    CRYPTO,
    STOCKS,
    FOREX,
    INDICES,
    COMMODITIES,
    FAVORITES,
}

enum class TradeTickerAssetClass {
    CRYPTO,
    STOCKS,
    FOREX,
    INDICES,
    COMMODITIES,
    UNKNOWN,
}

enum class TradeCandleInterval {
    MINUTE_1,
    MINUTE_5,
    MINUTE_15,
    HOUR_1,
    HOUR_4,
    DAY_1,
    WEEK_1,
}

enum class TradePriceDirection {
    UP,
    DOWN,
    FLAT,
}

data class TradeServicesOverview(
    val category: TradeTickerCategory,
    val updatedAt: String,
    val breadth: TradeMarketBreadth,
    val highlights: List<TradeActivityHighlight>,
    val capabilities: Map<TradeTickerCategory, Set<TradeMarketCapability>>,
)

data class TradeMarketBreadth(
    val category: TradeTickerCategory,
    val advancingCount: Int,
    val decliningCount: Int,
    val unchangedCount: Int,
    val eligibleInstrumentCount: Int,
    val advancingPercentage: Int?,
    val decliningPercentage: Int?,
    val referencePolicy: TradePriceReferencePolicy,
    val dataCoverage: TradeDataCoverage,
)

data class TradeActivityHighlight(
    val instrumentId: String,
    val symbol: String,
    val displayName: String,
    val category: TradeTickerCategory,
    val priceChangePercent: Double?,
    val priceChangeReference: TradePriceReferencePolicy,
    val reason: TradeActivityHighlightReason,
    val relativeVolume: Double?,
    val volatilityMetric: Double?,
    val measurementPeriod: String?,
    val updatedAt: String,
    val dataSource: String,
)

enum class TradePriceReferencePolicy {
    MIXED_PROVIDER_REFERENCE,
    PREVIOUS_SESSION_CLOSE,
    ROLLING_24_HOURS,
    UNAVAILABLE,
}

enum class TradeDataCoverage {
    TRACKED_UNIVERSE,
    PARTIAL,
    UNAVAILABLE,
}

enum class TradeActivityHighlightReason {
    RELATIVE_VOLUME_SURGE,
    SIGNIFICANT_PRICE_MOVEMENT,
    HIGH_VOLATILITY,
}

enum class TradeMarketCapability {
    PRICE_QUOTE,
    PRICE_CHANGE,
    CANDLES,
    VOLUME,
    HISTORICAL_VOLUME,
    ORDER_BOOK,
    RECENT_TRADES,
    MARKET_SESSIONS,
}

enum class TradingSide {
    BUY,
    SELL,
}
