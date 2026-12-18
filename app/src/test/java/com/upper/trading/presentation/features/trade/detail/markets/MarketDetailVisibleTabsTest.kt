package com.upper.trading.presentation.features.trade.detail.markets

import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MarketDetailVisibleTabsTest {
    @Test
    fun emptySnapshotsHideTabsEvenWhenTheFeedSupportsThem() {
        val state = TradeMarketsDetailState(
            orderBook = MarketOrderBookUiModel(isSupported = true),
            recentTrades = MarketRecentTradesUiModel(isSupported = true),
        )
        assertEquals(emptyList<MarketDetailTab>(), state.visibleTabs)
        assertNull(state.selectedTab)
    }

    @Test
    fun zeroTurnoverKeepsOverviewVisibleWhenTheSelectedTradeDisappears() {
        val state = TradeMarketsDetailState(
            preferredTab = MarketDetailTab.TRADES,
            overview = MarketOverviewUiModel(statistics = OverviewUiModel("", "", "0 USD")),
            orderBook = MarketOrderBookUiModel(
                entries = persistentListOf(OrderBookEntryUiModel("188.41", "10", OrderSide.BUY)),
            ),
            recentTrades = MarketRecentTradesUiModel(
                trades = persistentListOf(MarketTradeUiModel("1", "", "188.42", "10", null)),
            ),
        )
        assertEquals(MarketDetailTab.entries, state.visibleTabs)
        assertEquals(MarketDetailTab.TRADES, state.selectedTab)

        val refreshed = state.copy(
            recentTrades = MarketRecentTradesUiModel(),
            orderBook = state.orderBook.copy(isInvalid = true),
        )
        assertEquals(listOf(MarketDetailTab.OVERVIEW), refreshed.visibleTabs)
        assertEquals(MarketDetailTab.OVERVIEW, refreshed.selectedTab)
    }
}
