package com.upper.trading.data.remote.dto.market

import com.upper.trading.core.network.mock.MockMarketData
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ServicesOverviewMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun mapsDeterministicAllCategoryOverviewAndKeepsBreadthInvariant() {
        val overview = json.decodeFromString<ServicesOverviewDto>(MockMarketData.servicesOverview("ALL")).toDomain()
        val breadth = overview.breadth

        assertEquals(breadth.eligibleInstrumentCount, breadth.advancingCount + breadth.decliningCount + breadth.unchangedCount)
        assertEquals(overview.highlights.size, 9)
        assertFalse(overview.highlights.any { it.instrumentId.isBlank() })
        assertEquals(100, breadth.advancingPercentage?.plus(breadth.decliningPercentage ?: 0))
    }
}
