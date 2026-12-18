package com.upper.trading.data.local.datasource

import com.upper.trading.data.local.db.dao.FavoriteSymbolDao
import com.upper.trading.data.local.db.entity.FavoriteSymbolEntity
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.domain.storage.UserSessionDataStorage
import java.lang.reflect.Proxy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoriteLocalDataSourceImplTest {
    @Test
    fun `favorite rows are scoped by account or device and keyed by symbol id`() = runTest {
        val userId = MutableStateFlow<String?>("user-1")
        val dao = MemoryFavoriteSymbolDao()
        val source = FavoriteLocalDataSourceImpl(dao, userSessionStorage(userId))

        source.setFavorite("id-btc", true)
        assertEquals(mapOf("id-btc" to true), source.getFavorites())

        userId.value = null
        assertTrue(source.getFavorites().isEmpty())
        source.setFavorite("id-eth", true)

        userId.value = "user-1"
        assertEquals(mapOf("id-btc" to true), source.observeFavorites().first())
        assertEquals(setOf("user-1", "device-1"), dao.rows.value.map { it.ownerId }.toSet())
        assertEquals(setOf("id-btc", "id-eth"), dao.rows.value.map { it.symbolId }.toSet())
    }

    @Test
    fun `authoritative watchlist replaces owner favorites and preserves explicit false overrides`() = runTest {
        val dao = MemoryFavoriteSymbolDao()
        val source = FavoriteLocalDataSourceImpl(dao, userSessionStorage(MutableStateFlow("user-1")))
        source.setFavorite("id-old", true)

        source.updateFromServer(
            tickers = listOf(
                TradingSymbolTickerDto(id = "id-btc", symbol = "BTC_USDT", isFavorite = true),
                TradingSymbolTickerDto(id = "id-eth", symbol = "ETH_USDT", isFavorite = false),
            ),
            replaceOwnerFavorites = true,
        )

        assertEquals(mapOf("id-btc" to true, "id-eth" to false), source.getFavorites())
        assertFalse(source.getFavorites().containsKey("id-old"))
    }

    @Test
    fun `partial ticker response does not overwrite an existing local favorite choice`() = runTest {
        val source = FavoriteLocalDataSourceImpl(
            MemoryFavoriteSymbolDao(),
            userSessionStorage(MutableStateFlow("user-1")),
        )
        source.setFavorite("id-btc", true)

        source.updateFromServer(
            tickers = listOf(TradingSymbolTickerDto(id = "id-btc", symbol = "BTC_USDT", isFavorite = false)),
            replaceOwnerFavorites = false,
        )

        assertEquals(mapOf("id-btc" to true), source.getFavorites())
    }

    private fun userSessionStorage(userId: Flow<String?>): UserSessionDataStorage =
        Proxy.newProxyInstance(
            UserSessionDataStorage::class.java.classLoader,
            arrayOf(UserSessionDataStorage::class.java),
        ) { proxy, method, args ->
            when (method.name) {
                "getUserId" -> userId
                "getDeviceId" -> "device-1"
                "toString" -> "FakeUserSessionDataStorage"
                "hashCode" -> System.identityHashCode(proxy)
                "equals" -> proxy === args?.firstOrNull()
                else -> error("Unexpected UserSessionDataStorage call: ${method.name}")
            }
        } as UserSessionDataStorage

    private class MemoryFavoriteSymbolDao : FavoriteSymbolDao {
        val rows = MutableStateFlow<List<FavoriteSymbolEntity>>(emptyList())

        override fun observeOwner(ownerId: String): Flow<List<FavoriteSymbolEntity>> =
            rows.map { entries -> entries.filter { it.ownerId == ownerId } }

        override suspend fun listOwner(ownerId: String): List<FavoriteSymbolEntity> =
            rows.value.filter { it.ownerId == ownerId }

        override suspend fun upsert(favorite: FavoriteSymbolEntity) {
            rows.value = rows.value.filterNot {
                it.ownerId == favorite.ownerId && it.symbolId == favorite.symbolId
            } + favorite
        }

        override suspend fun insertAll(favorites: List<FavoriteSymbolEntity>) {
            favorites.forEach { favorite -> upsert(favorite) }
        }

        override suspend fun deleteOwner(ownerId: String) {
            rows.value = rows.value.filterNot { it.ownerId == ownerId }
        }
    }
}
