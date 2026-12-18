package com.upper.trading.presentation.features.trade.detail.markets

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.upper.trading.R
import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class TradeMarketsDetailState(
    val instrument: MarketInstrumentUiModel = MarketInstrumentUiModel(),
    val price: MarketPriceUiModel = MarketPriceUiModel(),
    val chart: MarketChartUiModel = MarketChartUiModel(),
    val overview: MarketOverviewUiModel? = null,
    val orderBook: MarketOrderBookUiModel = MarketOrderBookUiModel(),
    val recentTrades: MarketRecentTradesUiModel = MarketRecentTradesUiModel(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val preferredTab: MarketDetailTab = MarketDetailTab.OVERVIEW,
) : UiState {
    val hasOverview = overview?.hasContent == true

    val visibleTabs = buildList {
        if (hasOverview) add(MarketDetailTab.OVERVIEW)
        if (orderBook.entries.isNotEmpty() && !orderBook.isInvalid) add(MarketDetailTab.ORDER_BOOK)
        if (recentTrades.trades.isNotEmpty()) add(MarketDetailTab.TRADES)
    }

    val selectedTab = preferredTab.takeIf { it in visibleTabs } ?: visibleTabs.firstOrNull()

    val chartPerformanceDirection: ChartPerformanceDirection
        get() = when {
            chart.candles.isEmpty() -> ChartPerformanceDirection.NEUTRAL
            chart.candles.last().close > chart.candles.first().close -> ChartPerformanceDirection.POSITIVE
            chart.candles.last().close < chart.candles.first().close -> ChartPerformanceDirection.NEGATIVE
            else -> ChartPerformanceDirection.NEUTRAL
        }
}

@Immutable
data class MarketInstrumentUiModel(
    val id: String = "",
    val symbol: String = "",
    val baseAsset: String = "",
    val quoteAsset: String = "",
    val marketTypeLabel: String = "",
    val pricePrecision: Int = 2,
    val isFavorite: Boolean = false,
    val canTrade: Boolean = false,
)

@Immutable
data class MarketPriceUiModel(
    val lastPrice: String = "",
    val changeAmount: String = "",
    val changePercent: String = "",
    val isPositiveChange: Boolean = true,
    val periodChangeAmount: String = "",
    val periodChangePercent: String = "",
    val periodHigh: String = "",
    val periodLow: String = "",
    val periodVolume: String = "",
)

@Immutable
data class MarketChartUiModel(
    val candles: ImmutableList<CandleUiModel> = persistentListOf(),
    val chartType: ChartType = ChartType.AREA,
    val chartScale: ChartScale = ChartScale.LINEAR,
    val periodSelected: ChartRange = ChartRange.ONE_DAY,
    val pricePrecision: Int = 2,
    val symbol: String = "",
) {
    val performanceDirection: ChartPerformanceDirection
        get() = when {
            candles.isEmpty() -> ChartPerformanceDirection.NEUTRAL
            candles.last().close > candles.first().close -> ChartPerformanceDirection.POSITIVE
            candles.last().close < candles.first().close -> ChartPerformanceDirection.NEGATIVE
            else -> ChartPerformanceDirection.NEUTRAL
        }
}

@Immutable
data class CandleUiModel(
    val timestampMillis: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double,
)

@Immutable
data class OverviewUiModel(
    val marketCap: String,
    val circulatingSupply: String,
    val turnover24H: String,
    val maximumSupply: String? = null,
    val supplyProgressFraction: Float? = null,
    val supplyPercentageText: String? = null,
    val sharesOutstanding: String = "",
)

@Immutable
data class MarketOverviewUiModel(
    val statistics: OverviewUiModel? = null,
    val periodVolume: String = "",
) {
    val hasContent: Boolean
        get() = periodVolume.isNotBlank() || statistics?.run {
            marketCap.isNotBlank() || turnover24H.isNotBlank() || circulatingSupply.isNotBlank() ||
                sharesOutstanding.isNotBlank() || !maximumSupply.isNullOrBlank()
        } == true
}

@Immutable
data class MarketOrderBookUiModel(
    val entries: ImmutableList<OrderBookEntryUiModel> = persistentListOf(),
    val tickSize: String? = null,
    val isSupported: Boolean? = null,
    val isInvalid: Boolean = false,
    val spread: OrderBookSpreadUiModel? = null,
    val visibleDepth: VisibleDepthUiModel? = null,
)

@Immutable
data class MarketRecentTradesUiModel(
    val trades: ImmutableList<MarketTradeUiModel> = persistentListOf(),
    val isSupported: Boolean? = null,
)

@Immutable
data class OrderBookEntryUiModel(
    val price: String,
    val amount: String,
    val side: OrderSide,
    val stableId: String = "",
    val depthFraction: Float = 0f,
    val priceText: String = price,
    val amountText: String = amount,
)

@Immutable
data class OrderBookSpreadUiModel(
    val absoluteText: String,
    val percentageText: String?,
)

@Immutable
data class VisibleDepthUiModel(
    val buyPercentageText: String,
    val sellPercentageText: String,
    val buyFraction: Float,
    val sellFraction: Float,
)

@Immutable
data class MarketTradeUiModel(
    val tradeId: String,
    val executedAt: String,
    val executedPrice: String,
    val amount: String,
    val side: OrderSide?,
    val executedTimeText: String? = null,
    val executedPriceText: String = executedPrice,
    val amountText: String = amount,
)

enum class ChartType { AREA, CANDLESTICK }

enum class ChartScale { LINEAR, LOGARITHMIC }

enum class ChartPerformanceDirection { POSITIVE, NEGATIVE, NEUTRAL }

enum class ChartRange(
    @param:StringRes val label: Int,
    val interval: TradeCandleInterval,
    val candleCount: Int,
) {
    ONE_DAY(R.string.range_1d, TradeCandleInterval.MINUTE_15, 96),
    FIVE_DAYS(R.string.range_5d, TradeCandleInterval.HOUR_1, 120),
    ONE_MONTH(R.string.range_1m, TradeCandleInterval.DAY_1, 30),
    THREE_MONTHS(R.string.range_3m, TradeCandleInterval.DAY_1, 90),
    YEAR_TO_DATE(R.string.range_ytd, TradeCandleInterval.WEEK_1, 50),
    ONE_YEAR(R.string.range_1y, TradeCandleInterval.WEEK_1, 52),
    FIVE_YEARS(R.string.range_5y, TradeCandleInterval.MONTH_1, 60),
    ALL(R.string.range_all, TradeCandleInterval.MONTH_1, 132);

    val defaultScale: ChartScale
        get() = if (this >= ONE_YEAR) ChartScale.LOGARITHMIC else ChartScale.LINEAR
}

enum class MarketDetailTab(@param:StringRes val label: Int) {
    OVERVIEW(R.string.overview),
    ORDER_BOOK(R.string.order_book),
    TRADES(R.string.market_recent_trades),
}

enum class OrderSide { BUY, SELL }

sealed interface TradeMarketsDetailIntent : UiIntent {
    data object OnToggleFavoriteClick : TradeMarketsDetailIntent
    data class OnPeriodSelected(val range: ChartRange) : TradeMarketsDetailIntent
    data class OnChartTypeSelected(val type: ChartType) : TradeMarketsDetailIntent
    data class OnTabSelected(val tab: MarketDetailTab) : TradeMarketsDetailIntent
    data class OnOrderBookPriceClick(val price: String) : TradeMarketsDetailIntent
    data object OnExpandChartClick : TradeMarketsDetailIntent
    data object OnRetryClick : TradeMarketsDetailIntent
    data object OnTradeClick : TradeMarketsDetailIntent
}

sealed interface TradeMarketsDetailEffect : UiEffect {
    data object NavigateToBack : TradeMarketsDetailEffect
    data class NavigateToCandleChartDetail(
        val symbol: String,
        val range: ChartRange,
        val chartType: ChartType,
    ) : TradeMarketsDetailEffect

    data class NavigateToTradingTerminal(val symbol: String) : TradeMarketsDetailEffect
}
