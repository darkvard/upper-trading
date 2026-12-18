package com.upper.trading.data.local.db.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.upper.trading.data.local.db.AppDatabase
import com.upper.trading.data.local.db.entity.FavoriteSymbolEntity
import com.upper.trading.data.local.db.entity.SymbolEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoriteSymbolDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var favorites: FavoriteSymbolDao
    private lateinit var symbols: TradingSymbolDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        favorites = database.favoriteSymbolDao()
        symbols = database.tradingSymbolDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun favoritesAreOwnerScopedAndCascadeWhenSymbolIsRemoved() = runBlocking {
        symbols.upsertAll(listOf(symbol("symbol-btc", "BTC_USDT")))
        favorites.upsert(favorite("account-a", "symbol-btc"))

        assertEquals(listOf("symbol-btc"), favorites.listOwner("account-a").map { it.symbolId })
        assertTrue(favorites.listOwner("account-b").isEmpty())
        assertEquals(true, favorites.observeOwner("account-a").first().single().isFavorite)

        symbols.replaceAll(emptyList())

        assertTrue(favorites.listOwner("account-a").isEmpty())
    }

    private fun favorite(ownerId: String, symbolId: String) = FavoriteSymbolEntity(
        ownerId = ownerId,
        symbolId = symbolId,
        isFavorite = true,
        updatedAtMillis = 1L,
    )

    private fun symbol(id: String, symbol: String) = SymbolEntity(
        id = id,
        symbol = symbol,
        baseAsset = "BTC",
        baseName = "Bitcoin",
        quoteAsset = "USDT",
        lastPrice = "1",
        localFiatDisplay = "",
        change24HPercent = 0.0,
        high24H = "1",
        low24H = "1",
        volume24HQuote = "1",
        isHot = false,
        assetCategory = "CRYPTO",
        cachedAtMillis = 1L,
    )
}
