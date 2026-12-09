package com.upper.trading.domain.model

data class TradingSymbolRule(
    val symbol: String = "",
    val baseAsset: String = "",
    val quoteAsset: String = "",
    val status: TradingSymbolStatus,
    val minOrderQty: String = "",
    val maxOrderQty: String = "",
    val minNotionalQuote: String = "",
    val priceTickSize: String = "",
    val qtyStepSize: String = "",
    val makerFeeRate: String = "",
    val takerFeeRate: String = "",
)

data class TickerItem(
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
    val assetClass: TickerAssetClass = TickerAssetClass.CRYPTO,
)

data class WatchlistSymbolParams(
    val symbol: String,
)

data class MarketCandle(
    val timestamp: Long = 0L,
    val open: String = "",
    val high: String = "",
    val low: String = "",
    val close: String = "",
    val volume: String = "",
)

data class OrderBookLevel(
    val price: String = "",
    val quantity: String = "",
    val total: String = "",
    val depthRatio: Double = 0.0,
)

data class OrderBookSnapshot(
    val symbol: String = "",
    val lastUpdateId: Long = 0L,
    val lastPrice: String = "",
    val priceDirection: PriceDirection,
    val localFiatDisplay: String = "",
    val asks: List<OrderBookLevel> = emptyList(),
    val bids: List<OrderBookLevel> = emptyList(),
)

data class MarketTrade(
    val tradeId: String = "",
    val price: String = "",
    val quantity: String = "",
    val total: String = "",
    val takerSide: TradingSide,
    val executedAt: String = "",
)

enum class TradingSymbolStatus {
    TRADING,
    HALTED,
}

enum class TickerCategory {
    ALL,
    CRYPTO,
    STOCKS,
    FOREX,
    INDICES,
    COMMODITIES,
    FAVORITES,
}

enum class TickerAssetClass {
    CRYPTO,
    STOCKS,
    FOREX,
    INDICES,
    COMMODITIES,
    UNKNOWN,
}

enum class CandleInterval {
    MINUTE_1,
    MINUTE_5,
    MINUTE_15,
    HOUR_1,
    HOUR_4,
    DAY_1,
    WEEK_1,
}

enum class PriceDirection {
    UP,
    DOWN,
    FLAT,
}

enum class TradingSide {
    BUY,
    SELL,
}
