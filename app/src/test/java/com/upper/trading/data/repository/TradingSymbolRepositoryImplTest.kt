package com.upper.trading.data.repository

import com.upper.trading.data.local.datasource.FavoriteLocalDataSource
import com.upper.trading.data.local.datasource.TradingSymbolLocalDataSource
import com.upper.trading.data.remote.datasource.TradingSymbolRemoteDataSource
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.data.remote.dto.market.TradingSymbolRuleDto
import com.upper.trading.data.remote.dto.market.WatchlistSymbolParamsDto
import com.upper.trading.domain.model.TradeTickerCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradingSymbolRepositoryImplTest {
    @Test
    fun `empty remote favorites fall back to current local favorites`() = runTest {
        val localTicker = ticker(id = "symbol-btc", symbol = "BTC_USDT", favorite = true)
        val symbols = FakeTradingSymbolLocalDataSource(listOf(localTicker))
        val favorites = FakeFavoriteLocalDataSource(mapOf(localTicker.id to true))
        val repository = repository(
            remoteTickers = emptyList(),
            symbols = symbols,
            favorites = favorites,
        )

        val result = repository.listMarketTickers(TradeTickerCategory.FAVORITES).getOrThrow()

        assertEquals(listOf("symbol-btc"), result.map { it.id })
        assertTrue(result.single().isFavorite)
        assertEquals(0, favorites.remoteUpdateCount)
    }

    @Test
    fun `non-empty remote response is returned and saved locally`() = runTest {
        val remoteTicker = ticker(id = "symbol-eth", symbol = "ETH_USDT", favorite = true)
        val symbols = FakeTradingSymbolLocalDataSource()
        val favorites = FakeFavoriteLocalDataSource()
        val repository = repository(
            remoteTickers = listOf(remoteTicker),
            symbols = symbols,
            favorites = favorites,
        )

        val result = repository.listMarketTickers(TradeTickerCategory.FAVORITES).getOrThrow()

        assertEquals(listOf("symbol-eth"), result.map { it.id })
        assertEquals(listOf(remoteTicker), symbols.savedTickers)
        assertEquals(1, favorites.remoteUpdateCount)
        assertEquals(mapOf("symbol-eth" to true), favorites.getFavorites())
    }

    private fun repository(
        remoteTickers: List<TradingSymbolTickerDto>,
        symbols: FakeTradingSymbolLocalDataSource,
        favorites: FakeFavoriteLocalDataSource,
    ): TradingSymbolRepositoryImpl {
        return TradingSymbolRepositoryImpl(
            symbolRemote = FakeTradingSymbolRemoteDataSource(remoteTickers),
            symbolLocal = symbols,
            favoriteLocal = favorites,
        )
    }

    private fun ticker(id: String, symbol: String, favorite: Boolean) = TradingSymbolTickerDto(
        id = id,
        symbol = symbol,
        baseAsset = symbol.substringBefore('_'),
        baseName = symbol.substringBefore('_'),
        isFavorite = favorite,
        assetCategory = "CRYPTO",
    )

    private class FakeTradingSymbolLocalDataSource(
        private val initialTickers: List<TradingSymbolTickerDto> = emptyList(),
    ) : TradingSymbolLocalDataSource {
        val savedTickers = mutableListOf<TradingSymbolTickerDto>()
        private val rows = MutableStateFlow(initialTickers)

        override fun observeSymbols(
            assetCategory: String?,
        ): Flow<List<TradingSymbolTickerDto>> = rows.map { tickers ->
            tickers.filter { assetCategory == null || it.assetCategory == assetCategory }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.symbol })
        }

        override suspend fun getFreshTickers(
            category: TradeTickerCategory,
            search: String?,
        ): List<TradingSymbolTickerDto>? = null

        override suspend fun saveTickers(
            category: TradeTickerCategory,
            tickers: List<TradingSymbolTickerDto>,
            isCompleteSnapshot: Boolean,
        ) {
            savedTickers += tickers
            rows.value = (rows.value + tickers).distinctBy(TradingSymbolTickerDto::id)
        }
    }

    private class FakeFavoriteLocalDataSource(
        initialFavorites: Map<String, Boolean> = emptyMap(),
    ) : FavoriteLocalDataSource {
        private val states = MutableStateFlow(initialFavorites)
        var remoteUpdateCount = 0
            private set

        override fun observeFavorites(): Flow<Map<String, Boolean>> = states

        override suspend fun getFavorites(): Map<String, Boolean> = states.value

        override suspend fun updateFromServer(
            tickers: List<TradingSymbolTickerDto>,
            replaceOwnerFavorites: Boolean,
        ) {
            remoteUpdateCount++
            if (replaceOwnerFavorites) states.value = emptyMap()
            states.value = states.value + tickers.associate { it.id to it.isFavorite }
        }

        override suspend fun setFavorite(symbolId: String, isFavorite: Boolean) {
            states.value = states.value + (symbolId to isFavorite)
        }
    }

    private class FakeTradingSymbolRemoteDataSource(
        private val tickers: List<TradingSymbolTickerDto>,
    ) : TradingSymbolRemoteDataSource {
        override suspend fun listTradingSymbolRules(): List<TradingSymbolRuleDto> =
            error("Not used in this test")

        override suspend fun listMarketTickers(
            category: TradeTickerCategory,
            search: String?,
        ): List<TradingSymbolTickerDto> = tickers

        override suspend fun addWatchlistSymbol(params: WatchlistSymbolParamsDto) =
            error("Not used in this test")

        override suspend fun removeWatchlistSymbol(symbol: String) =
            error("Not used in this test")
    }
}
