package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.main.screen.MainRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.MainNavKey

fun EntryProviderScope<AppNavKey>.mainGraph() {
    entry(MainNavKey.Shell, contentKey = "Shell") {
        MainRoute()
    }
}
