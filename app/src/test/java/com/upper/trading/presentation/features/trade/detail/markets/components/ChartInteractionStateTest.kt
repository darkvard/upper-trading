package com.upper.trading.presentation.features.trade.detail.markets.components

import com.upper.trading.presentation.features.trade.detail.markets.CandleUiModel
import com.upper.trading.presentation.features.trade.detail.markets.ChartPerformanceDirection
import com.upper.trading.presentation.features.trade.detail.markets.MarketChartUiModel
import com.upper.trading.presentation.features.trade.detail.markets.TradeMarketsDetailState
import kotlinx.collections.immutable.toPersistentList
import org.junit.Assert.assertEquals
import org.junit.Test

class ChartInteractionStateTest {
    @Test
    fun `one then two then one then zero pointers follow state transitions`() {
        val state = ChartInteractionState()
        assertEquals(ChartInteraction.Idle, state.interaction)
        state.update(listOf(7 to 2), 10)
        assertEquals(ChartInteraction.InspectingPoint(2), state.interaction)
        state.update(listOf(7 to 2, 42 to 8), 10)
        assertEquals(ChartInteraction.ComparingRange(2, 8), state.interaction)
        state.update(listOf(42 to 8), 10)
        assertEquals(ChartInteraction.InspectingPoint(8), state.interaction)
        state.update(emptyList(), 10)
        assertEquals(ChartInteraction.Idle, state.interaction)
    }

    @Test
    fun `crossing and pointer array reorder keep chronological endpoints`() {
        val state = ChartInteractionState()
        state.update(listOf(7 to 2, 42 to 8), 10)
        state.update(listOf(42 to 1, 7 to 9), 10)
        assertEquals(ChartInteraction.ComparingRange(1, 9), state.interaction)
    }

    @Test
    fun `same point remains a comparison and bounds clamp to first and last`() {
        val state = ChartInteractionState()
        state.update(listOf(1 to 3, 2 to 3), 10)
        assertEquals(ChartInteraction.ComparingRange(3, 3), state.interaction)
        state.update(listOf(1 to -8, 2 to 99), 10)
        assertEquals(ChartInteraction.ComparingRange(0, 9), state.interaction)
    }

    @Test
    fun `third pointer does not replace stable active pair`() {
        val state = ChartInteractionState()
        state.update(listOf(7 to 2, 42 to 8), 10)
        state.update(listOf(99 to 1, 42 to 8, 7 to 2), 10)
        assertEquals(ChartInteraction.ComparingRange(2, 8), state.interaction)
    }

    @Test
    fun `cancel and dataset replacement clear both pointers`() {
        val state = ChartInteractionState()
        state.update(listOf(7 to 2, 42 to 8), 10)
        state.clear()
        assertEquals(ChartInteraction.Idle, state.interaction)
        state.update(listOf(42 to 6), 10)
        assertEquals(ChartInteraction.InspectingPoint(6), state.interaction)
        state.update(listOf(42 to 6), 0)
        assertEquals(ChartInteraction.Idle, state.interaction)
    }

    @Test
    fun `chart direction stays independent of selected comparison`() {
        listOf(
            listOf(100.0, 120.0, 110.0, 130.0) to ChartPerformanceDirection.POSITIVE,
            listOf(130.0, 100.0, 110.0, 90.0) to ChartPerformanceDirection.NEGATIVE,
            listOf(100.0, 120.0, 110.0, 100.0) to ChartPerformanceDirection.NEUTRAL,
            listOf(100.0, 100.0, 100.0, 110.0) to ChartPerformanceDirection.POSITIVE,
            listOf(110.0, 100.0, 100.0, 90.0) to ChartPerformanceDirection.NEGATIVE,
        ).forEach { (prices, direction) ->
            val screen = TradeMarketsDetailState(
                chart = MarketChartUiModel(candles = prices.mapIndexed { index, price ->
                    CandleUiModel(index.toLong(), price, price, price, price, 0.0)
                }.toPersistentList()),
            )
            val selection = ChartInteractionState()
            selection.update(listOf(7 to 1, 42 to 2), prices.size)
            assertEquals(direction, screen.chartPerformanceDirection)
            assertEquals(ChartInteraction.ComparingRange(1, 2), selection.interaction)
        }
    }
}
