package com.upper.trading.data.remote.dto.market

import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeActivityHighlight
import com.upper.trading.domain.model.TradeActivityHighlightReason
import com.upper.trading.domain.model.TradeDataCoverage
import com.upper.trading.domain.model.TradeMarketCandle
import com.upper.trading.domain.model.TradeMarketDetail
import com.upper.trading.domain.model.TradeMarketCoverage
import com.upper.trading.domain.model.TradeMarketStats
import com.upper.trading.domain.model.TradeMarketBreadth
import com.upper.trading.domain.model.TradeMarketCapability
import com.upper.trading.domain.model.TradeMarketTrade
import com.upper.trading.domain.model.TradeOrderBookLevel
import com.upper.trading.domain.model.TradeOrderBookSnapshot
import com.upper.trading.domain.model.TradePriceReferencePolicy
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerAssetCategory
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.model.TradingSide
import com.upper.trading.domain.model.TradeTradingSymbolRule
import com.upper.trading.domain.model.TradeTradingSymbolStatus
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
data class TradingSymbolTickerDto(
    @SerialName("id")
    val id: String,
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
    @SerialName("asset_category")
    val assetCategory: String? = null,
)

@Serializable
data class WatchlistSymbolParamsDto(
    val symbol: String,
)

@Serializable
data class TradingSymbolCandleDto(
    val timestamp: Long = 0L,
    val open: String = "",
    val high: String = "",
    val low: String = "",
    val close: String = "",
    val volume: String = "",
)

@Serializable
data class TradingSymbolDetailDto(
    @SerialName("id") val id: String,
    val symbol: String = "",
    @SerialName("base_asset") val baseAsset: String = "",
    @SerialName("base_name") val baseName: String = "",
    @SerialName("quote_asset") val quoteAsset: String = "",
    @SerialName("market_type") val marketType: String = "",
    @SerialName("last_price") val lastPrice: String = "",
    @SerialName("change_24h_amount") val change24HAmount: String = "",
    @SerialName("change_24h_percent") val change24HPercent: String = "",
    @SerialName("high_24h") val high24H: String = "",
    @SerialName("low_24h") val low24H: String = "",
    @SerialName("volume_24h") val volume24H: String = "",
    @SerialName("is_favorite") val isFavorite: Boolean = false,
    @SerialName("can_trade") val canTrade: Boolean = false,
    @SerialName("asset_category") val assetCategory: String = "CRYPTO",
    val capabilities: List<String> = emptyList(),
    @SerialName("price_tick_size") val priceTickSize: String = "",
    @SerialName("price_precision") val pricePrecision: Int = 0,
    @SerialName("quantity_precision") val quantityPrecision: Int = 0,
    @SerialName("daily_base_volume") val dailyBaseVolume: String = "",
    @SerialName("daily_quote_volume") val dailyQuoteVolume: String = "",
    @SerialName("statistics_window") val statisticsWindow: String = "24H",
    @SerialName("statistics_updated_at") val statisticsUpdatedAt: String = "",
    @SerialName("dataset_version") val datasetVersion: String = "",
    @SerialName("as_of") val asOf: String = "",
    val coverage: MarketCoverageDto = MarketCoverageDto(),
    @SerialName("market_stats") val marketStats: MarketStatsDto = MarketStatsDto(),
    val candles: List<TradingSymbolCandleDto> = emptyList(),
    @SerialName("order_book") val orderBook: OrderBookSnapshotDto = OrderBookSnapshotDto(),
    @SerialName("recent_trades") val recentTrades: List<MarketTradeDto> = emptyList(),
)

@Serializable
data class MarketCoverageDto(
    val range: String = "",
    val interval: String = "",
    @SerialName("requested_start") val requestedStart: String = "",
    @SerialName("requested_end") val requestedEnd: String = "",
    @SerialName("actual_start") val actualStart: String = "",
    @SerialName("actual_end") val actualEnd: String = "",
    val timezone: String = "UTC",
    @SerialName("session_calendar") val sessionCalendar: String = "",
    @SerialName("partial_first_bucket") val partialFirstBucket: Boolean = false,
    @SerialName("partial_last_bucket") val partialLastBucket: Boolean = false,
    @SerialName("preceding_observation") val precedingObservation: String = "",
    @SerialName("aggregation_policy") val aggregationPolicy: String = "",
    @SerialName("volume_semantics") val volumeSemantics: String = "UNAVAILABLE",
)

@Serializable
data class MarketStatsDto(
    @SerialName("market_cap") val marketCap: String = "",
    @SerialName("market_cap_currency") val marketCapCurrency: String = "",
    @SerialName("circulating_supply") val circulatingSupply: String = "",
    @SerialName("total_supply") val totalSupply: String = "",
    @SerialName("maximum_supply") val maximumSupply: String = "",
    @SerialName("supply_unit") val supplyUnit: String = "",
    @SerialName("shares_outstanding") val sharesOutstanding: String = "",
    val source: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)

@Serializable
data class OrderBookLevelDto(
    val price: String = "",
    val quantity: String = "",
)

@Serializable
data class OrderBookSnapshotDto(
    val symbol: String = "",
    val venue: String = "",
    @SerialName("snapshot_at") val snapshotAt: String = "",
    @SerialName("last_update_id")
    val lastUpdateId: Long = 0L,
    val asks: List<OrderBookLevelDto> = emptyList(),
    val bids: List<OrderBookLevelDto> = emptyList(),
)

@Serializable
data class MarketTradeDto(
    @SerialName("trade_id")
    val tradeId: String = "",
    @SerialName("instrument_id") val instrumentId: String = "",
    val venue: String = "",
    val price: String = "",
    val quantity: String = "",
    @SerialName("taker_side")
    val takerSide: TradingSideDto = TradingSideDto.UNKNOWN,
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
enum class TradingSideDto {
    BUY,
    SELL,
    UNKNOWN,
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

internal fun TradingSymbolTickerDto.toDomain(): TradeTickerItem = TradeTickerItem(
    id = id,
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
    assetCategory = if (assetCategory == null) {
        TradeTickerAssetCategory.CRYPTO
    } else {
        TradeTickerAssetCategory.entries.firstOrNull { it.name == assetCategory } ?: TradeTickerAssetCategory.UNKNOWN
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

internal fun TradingSymbolCandleDto.toDomain(): TradeMarketCandle = TradeMarketCandle(
    timestamp = timestamp,
    open = open,
    high = high,
    low = low,
    close = close,
    volume = volume
)

internal fun TradingSymbolDetailDto.toDomain(): TradeMarketDetail = TradeMarketDetail(
    id = id,
    symbol = symbol,
    baseAsset = baseAsset,
    baseName = baseName,
    quoteAsset = quoteAsset,
    marketType = marketType,
    lastPrice = lastPrice,
    change24HAmount = change24HAmount,
    change24HPercent = change24HPercent,
    high24H = high24H,
    low24H = low24H,
    volume24H = volume24H,
    isFavorite = isFavorite,
    canTrade = canTrade,
    marketStats = TradeMarketStats(
        marketCap = marketStats.marketCap,
        marketCapCurrency = marketStats.marketCapCurrency,
        circulatingSupply = marketStats.circulatingSupply,
        totalSupply = marketStats.totalSupply,
        maximumSupply = marketStats.maximumSupply,
        supplyUnit = marketStats.supplyUnit,
        sharesOutstanding = marketStats.sharesOutstanding,
        source = marketStats.source,
        updatedAt = marketStats.updatedAt,
    ),
    assetCategory = assetCategory.toEnumOr(TradeTickerAssetCategory.UNKNOWN),
    capabilities = capabilities.mapNotNull { value ->
        TradeMarketCapability.entries.firstOrNull { it.name == value }
    }.toSet(),
    priceTickSize = priceTickSize,
    pricePrecision = pricePrecision,
    quantityPrecision = quantityPrecision,
    dailyBaseVolume = dailyBaseVolume,
    dailyQuoteVolume = dailyQuoteVolume,
    statisticsWindow = statisticsWindow,
    statisticsUpdatedAt = statisticsUpdatedAt,
    datasetVersion = datasetVersion,
    asOf = asOf,
    coverage = TradeMarketCoverage(
        range = coverage.range,
        interval = coverage.interval,
        requestedStart = coverage.requestedStart,
        requestedEnd = coverage.requestedEnd,
        actualStart = coverage.actualStart,
        actualEnd = coverage.actualEnd,
        timezone = coverage.timezone,
        sessionCalendar = coverage.sessionCalendar,
        partialFirstBucket = coverage.partialFirstBucket,
        partialLastBucket = coverage.partialLastBucket,
        precedingObservation = coverage.precedingObservation,
        aggregationPolicy = coverage.aggregationPolicy,
        volumeSemantics = coverage.volumeSemantics,
    ),
    candles = candles.map { it.toDomain() },
    orderBook = orderBook.toDomain(),
    recentTrades = recentTrades.map { it.toDomain() },
)

internal fun OrderBookLevelDto.toDomain(): TradeOrderBookLevel = TradeOrderBookLevel(
    price = price,
    quantity = quantity,
)

internal fun OrderBookSnapshotDto.toDomain(): TradeOrderBookSnapshot = TradeOrderBookSnapshot(
    symbol = symbol,
    venue = venue,
    snapshotAt = snapshotAt,
    lastUpdateId = lastUpdateId,
    asks = asks.map { it.toDomain() },
    bids = bids.map { it.toDomain() }
)

internal fun MarketTradeDto.toDomain(): TradeMarketTrade = TradeMarketTrade(
    tradeId = tradeId,
    price = price,
    quantity = quantity,
    instrumentId = instrumentId,
    venue = venue,
    takerSide = takerSide.toDomain(),
    executedAt = executedAt
)

internal fun TradingSymbolStatusDto.toDomain(): TradeTradingSymbolStatus = TradeTradingSymbolStatus.valueOf(name)

internal fun TradingSideDto.toDomain(): TradingSide = TradingSide.valueOf(name)

internal fun TradingSide.toDto(): TradingSideDto = TradingSideDto.valueOf(name)
