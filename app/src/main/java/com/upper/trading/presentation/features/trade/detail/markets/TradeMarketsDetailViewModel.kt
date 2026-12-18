package com.upper.trading.presentation.features.trade.detail.markets

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.model.TradeMarketDetail
import com.upper.trading.domain.model.TradeMarketCalculations
import com.upper.trading.domain.model.TradeMarketCapability
import com.upper.trading.domain.model.TradeOrderBookCalculations
import com.upper.trading.domain.model.TradeOrderBookLevel
import com.upper.trading.domain.model.TradingSide
import com.upper.trading.domain.usecase.market.GetMarketDetailUseCase
import com.upper.trading.domain.usecase.symbol.SetFavoriteUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val ASSISTED_SYMBOL_ID_KEY = "symbolId"
private const val ASSISTED_SYMBOL_KEY = "symbol"

@HiltViewModel(assistedFactory = TradeMarketsDetailViewModel.Factory::class)
class TradeMarketsDetailViewModel @AssistedInject constructor(
    @Assisted(ASSISTED_SYMBOL_ID_KEY) private val symbolId: String,
    @Assisted(ASSISTED_SYMBOL_KEY) private val symbol: String,
    @Assisted private val initialIsFavorite: Boolean,
    private val getMarketDetail: GetMarketDetailUseCase,
    private val setFavorite: SetFavoriteUseCase,
) : BaseViewModel<TradeMarketsDetailState, TradeMarketsDetailIntent, TradeMarketsDetailEffect>(
    initialState = TradeMarketsDetailState(
        instrument = MarketInstrumentUiModel(
            id = symbolId,
            symbol = symbol,
            isFavorite = initialIsFavorite,
        ),
    ),
) {
    private var loadJob: Job? = null

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted(ASSISTED_SYMBOL_ID_KEY) symbolId: String,
            @Assisted(ASSISTED_SYMBOL_KEY) symbol: String,
            @Assisted initialIsFavorite: Boolean,
        ): TradeMarketsDetailViewModel
    }

    init {
        loadDetail(isInitialLoad = true)
    }

    override fun onIntent(intent: TradeMarketsDetailIntent) {
        when (intent) {
            TradeMarketsDetailIntent.OnToggleFavoriteClick -> toggleFavorite()
            is TradeMarketsDetailIntent.OnPeriodSelected -> {
                if (intent.range != currentState.chart.periodSelected) {
                    setState {
                        copy(
                            chart = chart.copy(
                                periodSelected = intent.range,
                                chartScale = intent.range.defaultScale,
                                candles = persistentListOf(),
                            ),
                            price = price.copy(
                                periodChangeAmount = "",
                                periodChangePercent = "",
                            ),
                        )
                    }
                    loadDetail(isInitialLoad = false)
                }
            }

            is TradeMarketsDetailIntent.OnChartTypeSelected -> setState {
                copy(chart = chart.copy(chartType = intent.type))
            }
            is TradeMarketsDetailIntent.OnTabSelected -> setState { copy(preferredTab = intent.tab) }
            is TradeMarketsDetailIntent.OnOrderBookPriceClick -> Unit
            TradeMarketsDetailIntent.OnExpandChartClick -> sendEffect(
                TradeMarketsDetailEffect.NavigateToCandleChartDetail(
                    symbol,
                    currentState.chart.periodSelected,
                    currentState.chart.chartType,
                )
            )

            TradeMarketsDetailIntent.OnRetryClick ->
                loadDetail(isInitialLoad = currentState.chart.candles.isEmpty())
            TradeMarketsDetailIntent.OnTradeClick -> sendEffect(
                TradeMarketsDetailEffect.NavigateToTradingTerminal(symbol)
            )
        }
    }

    private fun loadDetail(isInitialLoad: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            setState {
                copy(
                    isLoading = isInitialLoad && chart.candles.isEmpty(),
                    isRefreshing = !isInitialLoad || chart.candles.isNotEmpty(),
                    errorMessage = null,
                )
            }
            val selectedRange = currentState.chart.periodSelected
            getMarketDetail(symbol, selectedRange.interval, limit = selectedRange.candleCount).fold(
                onSuccess = { detail ->
                    setState {
                        val loadedState = detail.toUiState(
                            isLoading = false,
                            range = chart.periodSelected,
                        )
                        loadedState.copy(
                            chart = loadedState.chart.copy(
                                chartType = chart.chartType,
                                chartScale = chart.chartScale,
                            ),
                            preferredTab = selectedTab ?: MarketDetailTab.OVERVIEW,
                        )
                    }
                },
                onFailure = { error ->
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = error.message,
                        )
                    }
                },
            )
        }
    }

    private fun toggleFavorite() {
        viewModelScope.launch {
            val shouldAdd = !currentState.instrument.isFavorite
            setFavorite(symbolId, symbol, shouldAdd).onSuccess {
                setState { copy(instrument = instrument.copy(isFavorite = shouldAdd)) }
            }
        }
    }
}

private fun TradeMarketDetail.toUiState(
    isLoading: Boolean,
    range: ChartRange,
): TradeMarketsDetailState {
    val candlesUi = candles.map { candle ->
        CandleUiModel(
            timestampMillis = candle.timestamp * 1000,
            open = candle.open.toDoubleOrNull() ?: 0.0,
            high = candle.high.toDoubleOrNull() ?: 0.0,
            low = candle.low.toDoubleOrNull() ?: 0.0,
            close = candle.close.toDoubleOrNull() ?: 0.0,
            volume = candle.volume.toDoubleOrNull() ?: 0.0,
        )
    }
    val firstClose = candlesUi.firstOrNull()?.close
    val lastClose = candlesUi.lastOrNull()?.close
    val periodDifference = if (firstClose != null && lastClose != null) lastClose - firstClose else null
    val supplyRatio = TradeMarketCalculations.supplyRatio(
        marketStats.circulatingSupply,
        marketStats.maximumSupply,
    )
    val orderBookDerived = TradeOrderBookCalculations.calculate(orderBook, symbol, visibleLevelCount = 3)
    val maximumVisibleQuantity = orderBookDerived.maximumLevelQuantity
    fun TradeOrderBookLevel.toUi(side: OrderSide): OrderBookEntryUiModel {
        val quantity = quantity.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val fraction = if (maximumVisibleQuantity != null && maximumVisibleQuantity > BigDecimal.ZERO) {
            quantity.divide(maximumVisibleQuantity, java.math.MathContext.DECIMAL128).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
        return OrderBookEntryUiModel(
            price = price,
            amount = this.quantity,
            side = side,
            stableId = "$symbol:${side.name}:${price.toBigDecimalOrNull()?.stripTrailingZeros()?.toPlainString()}",
            depthFraction = fraction,
            priceText = price.formatTradeNumber(),
            amountText = this.quantity.formatTradeNumber(minimumFractionDigits = 3),
        )
    }
    val visibleDepth = if (orderBookDerived.isValid && orderBookDerived.totalQuantity > BigDecimal.ZERO) {
        VisibleDepthUiModel(
            buyPercentageText = orderBookDerived.bidQuantity.multiply(BigDecimal(100))
                .divide(orderBookDerived.totalQuantity, 1, RoundingMode.HALF_UP).toPlainString(),
            sellPercentageText = orderBookDerived.askQuantity.multiply(BigDecimal(100))
                .divide(orderBookDerived.totalQuantity, 1, RoundingMode.HALF_UP).toPlainString(),
            buyFraction = orderBookDerived.buyFraction?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
            sellFraction = orderBookDerived.sellFraction?.toFloat()?.coerceIn(0f, 1f) ?: 0f,
        )
    } else {
        null
    }
    val tradeTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.getDefault())
        .withZone(ZoneId.systemDefault())
    return TradeMarketsDetailState(
        instrument = MarketInstrumentUiModel(
            id = id,
            symbol = symbol,
            baseAsset = baseAsset,
            quoteAsset = quoteAsset,
            marketTypeLabel = "$baseName · $marketType",
            pricePrecision = pricePrecision.coerceIn(0, 8),
            isFavorite = isFavorite,
            canTrade = canTrade,
        ),
        isLoading = isLoading,
        isRefreshing = false,
        price = MarketPriceUiModel(
            lastPrice = lastPrice,
            changeAmount = change24HAmount,
            changePercent = change24HPercent,
            isPositiveChange = !change24HAmount.startsWith("-"),
            periodChangeAmount = periodDifference?.let { value ->
                (if (value > 0) "+" else "") + "%,.2f".format(Locale.getDefault(), value)
            }.orEmpty(),
            periodChangePercent = if (firstClose != null && firstClose > 0 && periodDifference != null) {
                val percentage = periodDifference / firstClose * 100
                (if (percentage > 0) "+" else "") + "%,.2f%%".format(Locale.getDefault(), percentage)
            } else "",
            periodHigh = high24H,
            periodLow = low24H,
            periodVolume = dailyBaseVolume.toCompactAmount(baseAsset),
        ),
        chart = MarketChartUiModel(
            candles = candlesUi.toPersistentList(),
            periodSelected = range,
            pricePrecision = pricePrecision.coerceIn(0, 8),
            symbol = symbol,
        ),
        overview = MarketOverviewUiModel(
            statistics = OverviewUiModel(
                marketCap = marketStats.marketCap.toCompactAmount(marketStats.marketCapCurrency),
                circulatingSupply = marketStats.circulatingSupply.toCompactAmount(marketStats.supplyUnit),
                sharesOutstanding = marketStats.sharesOutstanding.toCompactAmount("SHARES"),
                turnover24H = dailyQuoteVolume.toCompactAmount(quoteAsset),
                maximumSupply = marketStats.maximumSupply
                    .takeIf(String::isNotBlank)
                    ?.toCompactAmount(marketStats.supplyUnit),
                supplyProgressFraction = supplyRatio?.fraction?.toFloat(),
                supplyPercentageText = supplyRatio?.percentage
                    ?.setScale(1, RoundingMode.HALF_UP)?.toPlainString(),
            ),
            periodVolume = dailyBaseVolume.toCompactAmount(baseAsset),
        ),
        orderBook = MarketOrderBookUiModel(
            entries = (
                orderBookDerived.visibleAsksNearestFirst.asReversed().map { it.toUi(OrderSide.SELL) } +
                    orderBookDerived.visibleBidsNearestFirst.map { it.toUi(OrderSide.BUY) }
                ).toPersistentList(),
            tickSize = priceTickSize.takeIf(String::isNotBlank),
            isSupported = TradeMarketCapability.ORDER_BOOK in capabilities ||
                orderBook.asks.isNotEmpty() || orderBook.bids.isNotEmpty(),
            isInvalid = !orderBookDerived.isValid,
            spread = orderBookDerived.spread?.let { spread ->
                OrderBookSpreadUiModel(
                    absoluteText = formatSpreadAmount(spread),
                    percentageText = orderBookDerived.spreadPercentage?.let(::formatAdaptivePercent),
                )
            },
            visibleDepth = visibleDepth,
        ),
        recentTrades = MarketRecentTradesUiModel(
            trades = recentTrades
                .map { trade ->
                    val instant = runCatching { Instant.parse(trade.executedAt) }.getOrNull()
                    instant to MarketTradeUiModel(
                        tradeId = trade.tradeId,
                        executedAt = trade.executedAt,
                        executedPrice = trade.price,
                        amount = trade.quantity,
                        side = when (trade.takerSide) {
                            TradingSide.BUY -> OrderSide.BUY
                            TradingSide.SELL -> OrderSide.SELL
                            TradingSide.UNKNOWN -> null
                        },
                        executedTimeText = instant?.let {
                            tradeTimeFormatter.format(it)
                        },
                        executedPriceText = trade.price.formatTradeNumber(),
                        amountText = trade.quantity.formatTradeNumber(minimumFractionDigits = 3),
                    )
                }
                .sortedWith(
                    compareByDescending<Pair<Instant?, MarketTradeUiModel>> {
                        it.first?.toEpochMilli() ?: Long.MIN_VALUE
                    }.thenBy { it.second.tradeId },
                )
                .map { it.second }
                .toPersistentList(),
            isSupported = TradeMarketCapability.RECENT_TRADES in capabilities || recentTrades.isNotEmpty(),
        ),
    )
}

private fun String.formatTradeNumber(minimumFractionDigits: Int = 0): String {
    val value = replace(",", "").trim().toBigDecimalOrNull() ?: return this
    val formatter = NumberFormat.getNumberInstance(Locale.US) as? DecimalFormat ?: return this
    val fractionDigits = maxOf(minimumFractionDigits, value.scale().coerceAtLeast(0))
    formatter.minimumFractionDigits = fractionDigits
    formatter.maximumFractionDigits = fractionDigits
    return formatter.format(value)
}

private fun formatSpreadAmount(value: BigDecimal): String =
    value.setScale(maxOf(2, value.scale()).coerceAtMost(8), RoundingMode.HALF_UP).toPlainString()

private fun formatAdaptivePercent(value: BigDecimal): String {
    val exponent = value.precision() - value.scale() - 1
    val scale = if (value.abs() >= BigDecimal.ONE) 2 else maxOf(2, 1 - exponent)
    return value.setScale(scale, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
}

private fun String.toCompactAmount(unit: String): String {
    val value = toBigDecimalOrNull() ?: return if (isBlank()) "" else this
    val (divisor, suffix) = when {
        value.abs() >= BigDecimal("1000000000") -> BigDecimal("1000000000") to "B"
        value.abs() >= BigDecimal("1000000") -> BigDecimal("1000000") to "M"
        value.abs() >= BigDecimal("1000") -> BigDecimal("1000") to "K"
        else -> BigDecimal.ONE to ""
    }
    val amount = value.divide(divisor, 2, RoundingMode.HALF_UP).stripTrailingZeros()
        .toPlainString()
    return listOf(amount + suffix, unit).filter(String::isNotBlank).joinToString(" ")
}
