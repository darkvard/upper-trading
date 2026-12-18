package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.main.screen.MainRoute
import com.upper.trading.presentation.features.trade.detail.markets.TradeMarketsDetailRoute
import com.upper.trading.presentation.features.trade.terminal.TradingTerminalScreen
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.detailEntry

fun EntryProviderScope<AppNavKey>.mainGraph(navigator: Navigator<AppNavKey>) {
    entry(MainNavKey.Shell, contentKey = "Shell") {
        MainRoute(
            onOpenMarketDetail = { symbolId, symbol, isFavorite ->
                navigator.push(MainNavKey.MarketDetail(symbolId, symbol, isFavorite))
            },
        )
    }

    detailEntry<MainNavKey.MarketDetail> { destination ->
        TradeMarketsDetailRoute(
            symbolId = destination.symbolId,
            symbol = destination.symbol,
            initialIsFavorite = destination.isFavorite,
            onBackClick = { navigator.pop() },
            onExpandChartClick = { _, _, _ -> },
            onTransactionClick = { symbol ->
                navigator.push(MainNavKey.TradingTerminal(symbol))
            },
        )
    }

    detailEntry<MainNavKey.TradingTerminal> { destination ->
        TradingTerminalScreen(
            symbol = destination.symbol,
            onBackClick = { navigator.pop() },
        )
    }
}
