package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.trade.TradeRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator

fun EntryProviderScope<AppNavKey>.homeGraph(navigator: Navigator<AppNavKey>) {
    entry<MainNavKey.Trade> {
        TradeRoute()
    }
}