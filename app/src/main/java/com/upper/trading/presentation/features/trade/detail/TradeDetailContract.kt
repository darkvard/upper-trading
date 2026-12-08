package com.upper.trading.presentation.features.trade.detail

import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

internal data class TradeDetailState(
    val symbol: String,
    val pairLabel: String,
    val side: Side = Side.Buy,
    val timeZoneId: String? = null,
    val displayedTime: String? = null,
    val isTimeZonePickerOpen: Boolean = false,
    val isChartExpanded: Boolean = false,
    val candles: List<Candle> = emptyList(),
    val orderTypeLabel: String? = null,
    val isOrderTypePickerOpen: Boolean = false,
    val priceInput: String = "",
    val quantityInput: String = "",
    /** The slider thumb position, normalized to 0f..1f. */
    val allocationPosition: Float = 0f,
    val approximateCostDisplay: String? = null,
    val totalDisplay: String? = null,
    val availableFundsDisplay: String? = null,
    val maximumOrderDisplay: String? = null
) : UiState {
    enum class Side { Buy, Sell }

    data class Candle(
        val timeMillis: Long,
        val open: Double,
        val high: Double,
        val low: Double,
        val close: Double
    )
}

internal sealed interface TradeDetailIntent : UiIntent {
    data object BackClick : TradeDetailIntent
    data class SideTabClick(val side: TradeDetailState.Side) : TradeDetailIntent
    data object TimeZoneClick : TradeDetailIntent
    data class TimeZoneSelected(val id: String) : TradeDetailIntent
    data object TimeZonePickerDismiss : TradeDetailIntent
    data object ChartExpandClick : TradeDetailIntent
    data object ChartCollapseClick : TradeDetailIntent
    data object OrderTypeClick : TradeDetailIntent
    data object OrderTypePickerDismiss : TradeDetailIntent
    data class PriceChanged(val value: String) : TradeDetailIntent
    data class QuantityChanged(val value: String) : TradeDetailIntent
    data class AllocationSliderChanged(val position: Float) : TradeDetailIntent
    data object SubmitOrderClick : TradeDetailIntent
}

internal sealed interface TradeDetailEffect : UiEffect {
    data object NavigateBack : TradeDetailEffect
}
