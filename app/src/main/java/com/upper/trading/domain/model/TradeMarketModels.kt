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
    val id: String = "",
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
    val assetCategory: TradeTickerAssetCategory = TradeTickerAssetCategory.CRYPTO,
)

data class TradeMarketCandle(
    val timestamp: Long = 0L,
    val open: String = "",
    val high: String = "",
    val low: String = "",
    val close: String = "",
    val volume: String = "",
)

data class TradeMarketDetail(
    val id: String = "",
    val symbol: String,
    val baseAsset: String,
    val baseName: String,
    val quoteAsset: String,
    val marketType: String,
    val lastPrice: String,
    val change24HAmount: String,
    val change24HPercent: String,
    val high24H: String,
    val low24H: String,
    val volume24H: String,
    val isFavorite: Boolean,
    val canTrade: Boolean = false,
    val marketStats: TradeMarketStats,
    val candles: List<TradeMarketCandle>,
    val orderBook: TradeOrderBookSnapshot,
    val recentTrades: List<TradeMarketTrade>,
    val assetCategory: TradeTickerAssetCategory = TradeTickerAssetCategory.UNKNOWN,
    val capabilities: Set<TradeMarketCapability> = emptySet(),
    val priceTickSize: String = "",
    val pricePrecision: Int = 0,
    val quantityPrecision: Int = 0,
    val dailyBaseVolume: String = "",
    val dailyQuoteVolume: String = "",
    val statisticsWindow: String = "24H",
    val statisticsUpdatedAt: String = "",
    val datasetVersion: String = "",
    val asOf: String = "",
    val coverage: TradeMarketCoverage = TradeMarketCoverage(),
)

data class TradeMarketCoverage(
    val range: String = "",
    val interval: String = "",
    val requestedStart: String = "",
    val requestedEnd: String = "",
    val actualStart: String = "",
    val actualEnd: String = "",
    val timezone: String = "UTC",
    val sessionCalendar: String = "",
    val partialFirstBucket: Boolean = false,
    val partialLastBucket: Boolean = false,
    val precedingObservation: String = "",
    val aggregationPolicy: String = "",
    val volumeSemantics: String = "UNAVAILABLE",
)

data class TradeMarketStats(
    val marketCap: String,
    val circulatingSupply: String,
    val marketCapCurrency: String = "",
    val totalSupply: String = "",
    val maximumSupply: String = "",
    val supplyUnit: String = "",
    val sharesOutstanding: String = "",
    val source: String = "",
    val updatedAt: String = "",
)

data class TradeOrderBookLevel(
    val price: String = "",
    val quantity: String = "",
)

data class TradeOrderBookSnapshot(
    val symbol: String = "",
    val venue: String = "",
    val snapshotAt: String = "",
    val lastUpdateId: Long = 0L,
    val asks: List<TradeOrderBookLevel> = emptyList(),
    val bids: List<TradeOrderBookLevel> = emptyList(),
)

data class TradeMarketTrade(
    val tradeId: String = "",
    val instrumentId: String = "",
    val venue: String = "",
    val price: String = "",
    val quantity: String = "",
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

enum class TradeTickerAssetCategory {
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
    MONTH_1,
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
    UNKNOWN,
}
