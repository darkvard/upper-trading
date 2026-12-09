package com.upper.trading.data.remote.dto.market

import com.upper.trading.domain.model.CandleInterval
import com.upper.trading.domain.model.MarketCandle
import com.upper.trading.domain.model.MarketTrade
import com.upper.trading.domain.model.OrderBookLevel
import com.upper.trading.domain.model.OrderBookSnapshot
import com.upper.trading.domain.model.PriceDirection
import com.upper.trading.domain.model.TickerAssetClass
import com.upper.trading.domain.model.TickerItem
import com.upper.trading.domain.model.TradingSide
import com.upper.trading.domain.model.TradingSymbolRule
import com.upper.trading.domain.model.TradingSymbolStatus
import com.upper.trading.domain.model.WatchlistSymbolParams
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TradingSymbolRuleDto(
    val symbol: String = "",
    @SerialName("base_asset")
    val baseAsset: String = "",
    @SerialName("quote_asset")
    val quoteAsset: String = "",
    val status: TradingSymbolStatusDto,
    @SerialName("min_order_qty")
    val minOrderQty: String = "",
    @SerialName("max_order_qty")
    val maxOrderQty: String = "",
    @SerialName("min_notional_quote")
    val minNotionalQuote: String = "",
    @SerialName("price_tick_size")
    val priceTickSize: String = "",
    @SerialName("qty_step_size")
    val qtyStepSize: String = "",
    @SerialName("maker_fee_rate")
    val makerFeeRate: String = "",
    @SerialName("taker_fee_rate")
    val takerFeeRate: String = "",
)

@Serializable
data class TickerItemDto(
    val symbol: String = "",
    @SerialName("base_asset")
    val baseAsset: String = "",
    @SerialName("base_name")
    val baseName: String = "",
    @SerialName("quote_asset")
    val quoteAsset: String = "",
    @SerialName("last_price")
    val lastPrice: String = "",
    @SerialName("local_fiat_display")
    val localFiatDisplay: String = "",
    @SerialName("change_24h_percent")
    val change24HPercent: Double = 0.0,
    @SerialName("high_24h")
    val high24H: String = "",
    @SerialName("low_24h")
    val low24H: String = "",
    @SerialName("volume_24h_quote")
    val volume24HQuote: String = "",
    @SerialName("is_hot")
    val isHot: Boolean = false,
    @SerialName("is_favorite")
    val isFavorite: Boolean = false,
    @SerialName("asset_class")
    val assetClass: String? = null,
)

@Serializable
data class WatchlistSymbolParamsDto(
    val symbol: String,
)

@Serializable
data class MarketCandleDto(
    val timestamp: Long = 0L,
    val open: String = "",
    val high: String = "",
    val low: String = "",
    val close: String = "",
    val volume: String = "",
)

@Serializable
data class OrderBookLevelDto(
    val price: String = "",
    val quantity: String = "",
    val total: String = "",
    @SerialName("depth_ratio")
    val depthRatio: Double = 0.0,
)

@Serializable
data class OrderBookSnapshotDto(
    val symbol: String = "",
    @SerialName("last_update_id")
    val lastUpdateId: Long = 0L,
    @SerialName("last_price")
    val lastPrice: String = "",
    @SerialName("price_direction")
    val priceDirection: PriceDirectionDto,
    @SerialName("local_fiat_display")
    val localFiatDisplay: String = "",
    val asks: List<OrderBookLevelDto> = emptyList(),
    val bids: List<OrderBookLevelDto> = emptyList(),
)

@Serializable
data class MarketTradeDto(
    @SerialName("trade_id")
    val tradeId: String = "",
    val price: String = "",
    val quantity: String = "",
    val total: String = "",
    @SerialName("taker_side")
    val takerSide: TradingSideDto,
    @SerialName("executed_at")
    val executedAt: String = "",
)

@Serializable
enum class TradingSymbolStatusDto {
    TRADING,
    HALTED,
}

@Serializable
enum class TickerCategoryDto {
    ALL,
    CRYPTO,
    STOCKS,
    FOREX,
    INDICES,
    COMMODITIES,
    FAVORITES,
}

@Serializable
enum class CandleIntervalDto {
    @SerialName("1m")
    MINUTE_1,
    @SerialName("5m")
    MINUTE_5,
    @SerialName("15m")
    MINUTE_15,
    @SerialName("1h")
    HOUR_1,
    @SerialName("4h")
    HOUR_4,
    @SerialName("1d")
    DAY_1,
    @SerialName("1w")
    WEEK_1,
}

@Serializable
enum class PriceDirectionDto {
    UP,
    DOWN,
    FLAT,
}

@Serializable
enum class TradingSideDto {
    BUY,
    SELL,
}

internal fun TradingSymbolRuleDto.toDomain(): TradingSymbolRule = TradingSymbolRule(
    symbol = symbol,
    baseAsset = baseAsset,
    quoteAsset = quoteAsset,
    status = status.toDomain(),
    minOrderQty = minOrderQty,
    maxOrderQty = maxOrderQty,
    minNotionalQuote = minNotionalQuote,
    priceTickSize = priceTickSize,
    qtyStepSize = qtyStepSize,
    makerFeeRate = makerFeeRate,
    takerFeeRate = takerFeeRate
)

internal fun TickerItemDto.toDomain(): TickerItem = TickerItem(
    symbol = symbol,
    baseAsset = baseAsset,
    baseName = baseName,
    quoteAsset = quoteAsset,
    lastPrice = lastPrice,
    localFiatDisplay = localFiatDisplay,
    change24HPercent = change24HPercent,
    high24H = high24H,
    low24H = low24H,
    volume24HQuote = volume24HQuote,
    isHot = isHot,
    isFavorite = isFavorite,
    assetClass = if (assetClass == null) {
        TickerAssetClass.CRYPTO
    } else {
        TickerAssetClass.entries.firstOrNull { it.name == assetClass } ?: TickerAssetClass.UNKNOWN
    },
)

internal fun WatchlistSymbolParams.toDto(): WatchlistSymbolParamsDto = WatchlistSymbolParamsDto(
    symbol = symbol
)

internal fun MarketCandleDto.toDomain(): MarketCandle = MarketCandle(
    timestamp = timestamp,
    open = open,
    high = high,
    low = low,
    close = close,
    volume = volume
)

internal fun OrderBookLevelDto.toDomain(): OrderBookLevel = OrderBookLevel(
    price = price,
    quantity = quantity,
    total = total,
    depthRatio = depthRatio
)

internal fun OrderBookSnapshotDto.toDomain(): OrderBookSnapshot = OrderBookSnapshot(
    symbol = symbol,
    lastUpdateId = lastUpdateId,
    lastPrice = lastPrice,
    priceDirection = priceDirection.toDomain(),
    localFiatDisplay = localFiatDisplay,
    asks = asks.map { it.toDomain() },
    bids = bids.map { it.toDomain() }
)

internal fun MarketTradeDto.toDomain(): MarketTrade = MarketTrade(
    tradeId = tradeId,
    price = price,
    quantity = quantity,
    total = total,
    takerSide = takerSide.toDomain(),
    executedAt = executedAt
)

internal fun TradingSymbolStatusDto.toDomain(): TradingSymbolStatus = TradingSymbolStatus.valueOf(name)

internal fun PriceDirectionDto.toDomain(): PriceDirection = PriceDirection.valueOf(name)

internal fun TradingSideDto.toDomain(): TradingSide = TradingSide.valueOf(name)

internal fun TradingSide.toDto(): TradingSideDto = TradingSideDto.valueOf(name)
