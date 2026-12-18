package com.upper.trading.presentation.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.contains
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.upper.trading.presentation.navigation.graph.mainGraph
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MainNavGraphTest {

    @Test
    fun mainShellSerializesWithItsOwnName() {
        val savedRoute = """{"type":"com.upper.trading.presentation.navigation.MainNavKey.Shell"}"""

        assertEquals(savedRoute, Json.encodeToString<AppNavKey>(MainNavKey.Shell))
        assertEquals(MainNavKey.Shell, Json.decodeFromString<AppNavKey>(savedRoute))
    }

    @Test
    fun mainShellUsesShellContentKey() {
        val navigator = NavigatorImpl(NavBackStack<AppNavKey>(MainNavKey.Shell))
        val provideEntry = entryProvider<AppNavKey> { mainGraph(navigator) }

        assertEquals("Shell", provideEntry(MainNavKey.Shell).contentKey)
    }

    @Test
    fun marketDetailRestoresSymbolAndPopsToCaller() {
        val caller = CardNavKey.List()
        val detail = MainNavKey.MarketDetail(
            symbolId = "symbol-crypto-btc-usdt",
            symbol = "BTC_USDT",
            isFavorite = true,
        )
        val navigator = NavigatorImpl(NavBackStack<AppNavKey>(MainNavKey.Shell, caller))
        val provideEntry = entryProvider<AppNavKey> { mainGraph(navigator) }
        val restoredDetail = Json.decodeFromString<AppNavKey>(Json.encodeToString<AppNavKey>(detail))

        assertEquals(detail, restoredDetail)
        assertEquals(provideEntry(detail).contentKey, provideEntry(restoredDetail).contentKey)
        navigator.push(restoredDetail)
        navigator.pop()
        assertEquals(caller, navigator.backStack.last())
    }

    @Test
    fun marketDetailDefinesMotionForEveryBackPath() {
        val navigator = NavigatorImpl(NavBackStack<AppNavKey>(MainNavKey.Shell))
        val provideEntry = entryProvider<AppNavKey> { mainGraph(navigator) }
        val metadata = provideEntry(
            MainNavKey.MarketDetail(
                symbolId = "symbol-crypto-btc-usdt",
                symbol = "BTC_USDT",
            ),
        ).metadata

        assertTrue(NavDisplay.TransitionKey in metadata)
        assertTrue(NavDisplay.PopTransitionKey in metadata)
        assertTrue(NavDisplay.PredictivePopTransitionKey in metadata)
    }
}
