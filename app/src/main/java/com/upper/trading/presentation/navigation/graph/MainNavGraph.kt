package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.main.screen.MainRoute
import com.upper.trading.presentation.features.trade.detail.markets.TradeMarketsDetailRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.detailEntry

fun EntryProviderScope<AppNavKey>.mainGraph(navigator: Navigator<AppNavKey>) {
    entry(MainNavKey.Shell, contentKey = "Shell") {
        MainRoute(
            onOpenMarketDetail = { symbol ->
                navigator.push(MainNavKey.MarketDetail(symbol))
            },
        )
    }

    detailEntry<MainNavKey.MarketDetail> { destination ->
        TradeMarketsDetailRoute(
            symbol = destination.symbol,
            onBackClick = { navigator.pop() },
        )
    }
}
