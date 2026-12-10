package com.upper.trading.data.remote.dto.market

import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeActivityHighlight
import com.upper.trading.domain.model.TradeActivityHighlightReason
import com.upper.trading.domain.model.TradeDataCoverage
import com.upper.trading.domain.model.TradeMarketCandle
import com.upper.trading.domain.model.TradeMarketBreadth
import com.upper.trading.domain.model.TradeMarketCapability
import com.upper.trading.domain.model.TradeMarketTrade
import com.upper.trading.domain.model.TradeOrderBookLevel
import com.upper.trading.domain.model.TradeOrderBookSnapshot
import com.upper.trading.domain.model.TradePriceDirection
import com.upper.trading.domain.model.TradePriceReferencePolicy
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerAssetClass
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.model.TradingSide
import com.upper.trading.domain.model.TradeTradingSymbolRule
import com.upper.trading.domain.model.TradeTradingSymbolStatus
import com.upper.trading.domain.model.TradeWatchlistSymbolParams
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
data class ServicesOverviewDto(
    val category: TickerCategoryDto = TickerCategoryDto.ALL,
    @SerialName("updated_at") val updatedAt: String = "",
    val breadth: MarketBreadthDto = MarketBreadthDto(),
    val highlights: List<ActivityHighlightDto> = emptyList(),
    val capabilities: Map<String, List<String>> = emptyMap(),
)

@Serializable
data class MarketBreadthDto(
    @SerialName("advancing_count") val advancingCount: Int = 0,
    @SerialName("declining_count") val decliningCount: Int = 0,
    @SerialName("unchanged_count") val unchangedCount: Int = 0,
    @SerialName("eligible_instrument_count") val eligibleInstrumentCount: Int = 0,
    @SerialName("advancing_percentage") val advancingPercentage: Int? = null,
    @SerialName("declining_percentage") val decliningPercentage: Int? = null,
    @SerialName("reference_policy") val referencePolicy: String = "UNAVAILABLE",
    @SerialName("data_coverage") val dataCoverage: String = "UNAVAILABLE",
)

@Serializable
data class ActivityHighlightDto(
    @SerialName("instrument_id") val instrumentId: String = "",
    val symbol: String = "",
    @SerialName("display_name") val displayName: String = "",
    val category: TickerCategoryDto = TickerCategoryDto.ALL,
    @SerialName("price_change_percent") val priceChangePercent: Double? = null,
    @SerialName("price_change_reference") val priceChangeReference: String = "UNAVAILABLE",
    val reason: String = "SIGNIFICANT_PRICE_MOVEMENT",
    @SerialName("relative_volume") val relativeVolume: Double? = null,
    @SerialName("volatility_metric") val volatilityMetric: Double? = null,
    @SerialName("measurement_period") val measurementPeriod: String? = null,
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("data_source") val dataSource: String = "",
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

internal fun TradingSymbolRuleDto.toDomain(): TradeTradingSymbolRule = TradeTradingSymbolRule(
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

internal fun TickerItemDto.toDomain(): TradeTickerItem = TradeTickerItem(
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
        TradeTickerAssetClass.CRYPTO
    } else {
        TradeTickerAssetClass.entries.firstOrNull { it.name == assetClass } ?: TradeTickerAssetClass.UNKNOWN
    },
)

internal fun ServicesOverviewDto.toDomain(): TradeServicesOverview = TradeServicesOverview(
    category = category.toDomain(),
    updatedAt = updatedAt,
    breadth = TradeMarketBreadth(
        category = category.toDomain(),
        advancingCount = breadth.advancingCount,
        decliningCount = breadth.decliningCount,
        unchangedCount = breadth.unchangedCount,
        eligibleInstrumentCount = breadth.eligibleInstrumentCount,
        advancingPercentage = breadth.advancingPercentage,
        decliningPercentage = breadth.decliningPercentage,
        referencePolicy = breadth.referencePolicy.toEnumOr(TradePriceReferencePolicy.UNAVAILABLE),
        dataCoverage = breadth.dataCoverage.toEnumOr(TradeDataCoverage.UNAVAILABLE),
    ),
    highlights = highlights.map { item ->
        TradeActivityHighlight(
            instrumentId = item.instrumentId,
            symbol = item.symbol,
            displayName = item.displayName,
            category = item.category.toDomain(),
            priceChangePercent = item.priceChangePercent,
            priceChangeReference = item.priceChangeReference.toEnumOr(TradePriceReferencePolicy.UNAVAILABLE),
            reason = item.reason.toEnumOr(TradeActivityHighlightReason.SIGNIFICANT_PRICE_MOVEMENT),
            relativeVolume = item.relativeVolume,
            volatilityMetric = item.volatilityMetric,
            measurementPeriod = item.measurementPeriod,
            updatedAt = item.updatedAt,
            dataSource = item.dataSource,
        )
    },
    capabilities = capabilities.mapNotNull { (categoryName, values) ->
        val category = TradeTickerCategory.entries.firstOrNull { it.name == categoryName }
            ?: return@mapNotNull null
        category to values.mapNotNull { value ->
            TradeMarketCapability.entries.firstOrNull { it.name == value }
        }.toSet()
    }.toMap(),
)

private inline fun <reified T : Enum<T>> String.toEnumOr(default: T): T =
    enumValues<T>().firstOrNull { it.name == this } ?: default

private fun TickerCategoryDto.toDomain(): TradeTickerCategory = TradeTickerCategory.valueOf(name)

internal fun TradeWatchlistSymbolParams.toDto(): WatchlistSymbolParamsDto = WatchlistSymbolParamsDto(
    symbol = symbol
)

internal fun MarketCandleDto.toDomain(): TradeMarketCandle = TradeMarketCandle(
    timestamp = timestamp,
    open = open,
    high = high,
    low = low,
    close = close,
    volume = volume
)

internal fun OrderBookLevelDto.toDomain(): TradeOrderBookLevel = TradeOrderBookLevel(
    price = price,
    quantity = quantity,
    total = total,
    depthRatio = depthRatio
)

internal fun OrderBookSnapshotDto.toDomain(): TradeOrderBookSnapshot = TradeOrderBookSnapshot(
    symbol = symbol,
    lastUpdateId = lastUpdateId,
    lastPrice = lastPrice,
    priceDirection = priceDirection.toDomain(),
    localFiatDisplay = localFiatDisplay,
    asks = asks.map { it.toDomain() },
    bids = bids.map { it.toDomain() }
)

internal fun MarketTradeDto.toDomain(): TradeMarketTrade = TradeMarketTrade(
    tradeId = tradeId,
    price = price,
    quantity = quantity,
    total = total,
    takerSide = takerSide.toDomain(),
    executedAt = executedAt
)

internal fun TradingSymbolStatusDto.toDomain(): TradeTradingSymbolStatus = TradeTradingSymbolStatus.valueOf(name)

internal fun PriceDirectionDto.toDomain(): TradePriceDirection = TradePriceDirection.valueOf(name)

internal fun TradingSideDto.toDomain(): TradingSide = TradingSide.valueOf(name)

internal fun TradingSide.toDto(): TradingSideDto = TradingSideDto.valueOf(name)
