package com.upper.trading.data.local.datasource

import com.upper.trading.data.local.db.dao.TradingSymbolDao
import com.upper.trading.data.local.db.entity.SymbolEntity
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.domain.model.TradeTickerCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradingSymbolLocalDataSourceImplTest {
    @Test
    fun `ticker cache uses stable ids and returns a fresh category snapshot`() = runTest {
        val dao = MemoryTradingSymbolDao()
        val source = TradingSymbolLocalDataSourceImpl(dao)
        val tickers = listOf(
            ticker("stable-eth", "ETH_USDT", "CRYPTO"),
            ticker("stable-btc", "BTC_USDT", "CRYPTO"),
        )
        val sortedTickers = tickers.sortedBy { it.symbol }

        source.saveTickers(TradeTickerCategory.CRYPTO, tickers, isCompleteSnapshot = true)

        assertEquals(sortedTickers, source.getFreshTickers(TradeTickerCategory.CRYPTO, null))
        assertEquals(setOf("stable-btc", "stable-eth"), dao.rows.value.map { it.id }.toSet())
        assertNull(source.getFreshTickers(TradeTickerCategory.FAVORITES, null))
        assertNull(source.getFreshTickers(TradeTickerCategory.CRYPTO, "btc"))
        assertEquals(
            sortedTickers,
            source.observeSymbols().first(),
        )
    }

    @Test
    fun `partial favorite response cannot delete shared symbol rows`() = runTest {
        val dao = MemoryTradingSymbolDao()
        val source = TradingSymbolLocalDataSourceImpl(dao)
        val initial = listOf(
            ticker("stable-btc", "BTC_USDT", "CRYPTO"),
            ticker("stable-eth", "ETH_USDT", "CRYPTO"),
        )
        source.saveTickers(TradeTickerCategory.CRYPTO, initial, isCompleteSnapshot = true)

        source.saveTickers(
            TradeTickerCategory.FAVORITES,
            listOf(ticker("stable-eth", "ETH_USDT", "CRYPTO")),
            isCompleteSnapshot = false,
        )

        assertEquals(setOf("stable-btc", "stable-eth"), dao.rows.value.map { it.id }.toSet())
        assertTrue(source.getFreshTickers(TradeTickerCategory.CRYPTO, null).orEmpty().isNotEmpty())
    }

    @Test
    fun `saving a detail ticker preserves the shared list cache timestamp`() = runTest {
        val dao = MemoryTradingSymbolDao()
        val source = TradingSymbolLocalDataSourceImpl(dao)
        val initial = listOf(
            ticker("stable-btc", "BTC_USDT", "CRYPTO"),
            ticker("stable-eth", "ETH_USDT", "CRYPTO"),
        )
        source.saveTickers(TradeTickerCategory.CRYPTO, initial, isCompleteSnapshot = true)
        val sharedSnapshotTime = System.currentTimeMillis() - 5_000L
        dao.rows.value = dao.rows.value.map { it.copy(cachedAtMillis = sharedSnapshotTime) }

        source.saveTickers(
            TradeTickerCategory.FAVORITES,
            listOf(ticker("stable-eth", "ETH_USDT", "CRYPTO")),
            isCompleteSnapshot = false,
        )

        assertEquals(
            sharedSnapshotTime,
            dao.rows.value.single { it.id == "stable-eth" }.cachedAtMillis,
        )
        assertNotNull(source.getFreshTickers(TradeTickerCategory.CRYPTO, null))
    }

    private fun ticker(id: String, symbol: String, assetCategory: String) =
        TradingSymbolTickerDto(
            id = id,
            symbol = symbol,
            baseAsset = symbol.substringBefore('_'),
            assetCategory = assetCategory,
        )

    private class MemoryTradingSymbolDao : TradingSymbolDao {
        val rows = MutableStateFlow<List<SymbolEntity>>(emptyList())

        override suspend fun list(assetCategory: String?): List<SymbolEntity> =
            rows.value.filter { assetCategory == null || it.assetCategory == assetCategory }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.symbol })

        override fun observeAll(assetCategory: String?): Flow<List<SymbolEntity>> = rows.map { symbols ->
            symbols.filter { assetCategory == null || it.assetCategory == assetCategory }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.symbol })
        }

        override suspend fun upsertAll(symbols: List<SymbolEntity>) {
            val next = rows.value.toMutableList()
            symbols.forEach { symbol ->
                val index = next.indexOfFirst { it.id == symbol.id }
                if (index >= 0) next[index] = symbol else next += symbol
            }
            rows.value = next
        }

        override suspend fun deleteMissingFromAll(ids: List<String>) {
            rows.value = rows.value.filter { it.id in ids }
        }

        override suspend fun deleteAll() {
            rows.value = emptyList()
        }

        override suspend fun deleteMissingFromAssetCategory(assetCategory: String, ids: List<String>) {
            rows.value = rows.value.filterNot { it.assetCategory == assetCategory && it.id !in ids }
        }

        override suspend fun deleteAssetCategory(assetCategory: String) {
            rows.value = rows.value.filterNot { it.assetCategory == assetCategory }
        }
    }
}
