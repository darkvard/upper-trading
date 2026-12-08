package com.upper.trading.presentation.navigation

import androidx.navigation3.runtime.entryProvider
import com.upper.trading.presentation.navigation.graph.mainGraph
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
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
        val provideEntry = entryProvider<AppNavKey> { mainGraph() }

        assertEquals("Shell", provideEntry(MainNavKey.Shell).contentKey)
    }
}
