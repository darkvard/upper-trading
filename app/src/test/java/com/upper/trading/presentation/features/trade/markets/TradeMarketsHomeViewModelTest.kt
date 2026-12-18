package com.upper.trading.presentation.features.trade.markets

import app.cash.turbine.test
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.model.TradeTradingSymbolRule
import com.upper.trading.domain.repository.TradingSymbolRepository
import com.upper.trading.domain.usecase.symbol.ListMarketTickersUseCase
import com.upper.trading.domain.usecase.symbol.ObserveFavoriteStatesUseCase
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeEffect
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeIntent
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeViewModel
import com.upper.trading.presentation.model.ContentStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TradeMarketsHomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeTradingSymbolRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun changingTabKeepsThePreviousRequestAndCachesItsResult() = runTest(dispatcher) {
        val viewModel = createViewModel()
        assertEquals(ContentStatus.InitialLoading, viewModel.state.value.listStatus)
        runCurrent()
        assertEquals(listOf(TradeTickerCategory.ALL to null), repository.calls)

        repository.response = { category, _ ->
            if (category == TradeTickerCategory.ALL) {
                delay(1_000)
                Result.success(listOf(ticker("ETH", "Ethereum", 6.66)))
            } else {
                Result.success(listOf(ticker("BTC", "Bitcoin", 3.25)))
            }
        }
        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged("b"))
        advanceTimeBy(150)
        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged("  btc  "))
        advanceTimeBy(299)
        assertEquals(1, repository.calls.size)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(TradeTickerCategory.ALL to "btc", repository.calls.last())

        viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Favorites))
        runCurrent()
        advanceTimeBy(1_001)
        assertEquals(TradeTickerCategory.FAVORITES to "btc", repository.calls.last())
        assertEquals("  btc  ", viewModel.state.value.searchQuery)
        assertEquals(listOf("BTC_USDT"), viewModel.state.value.assets.map { it.symbol })
        assertEquals(
            setOf("", "btc"),
            viewModel.state.value.tickerCache[TradeMarketsHomeState.Category.All]?.keys,
        )

        val callCount = repository.calls.size
        viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.All))
        assertEquals(listOf("ETH_USDT"), viewModel.state.value.assets.map { it.symbol })
        assertEquals(callCount, repository.calls.size)
    }

    @Test
    fun switchingBackToAnInFlightCategoryReusesItsRequest() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        val initialCallCount = repository.calls.size
        repository.response = { category, _ ->
            if (category == TradeTickerCategory.CRYPTO) {
                delay(1_000)
                Result.success(listOf(ticker("ETH", "Ethereum", 6.66)))
            } else {
                Result.success(listOf(ticker("BTC", "Bitcoin", 3.25)))
            }
        }

        viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Crypto))
        runCurrent()
        viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.All))
        viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Crypto))
        runCurrent()

        assertEquals(
            1,
            repository.calls.drop(initialCallCount)
                .count { it.first == TradeTickerCategory.CRYPTO },
        )
        advanceTimeBy(1_000)
        runCurrent()

        assertEquals(TradeMarketsHomeState.Category.Crypto, viewModel.state.value.selectedCategory)
        assertEquals(listOf("ETH_USDT"), viewModel.state.value.assets.map { it.symbol })
    }

    @Test
    fun changingSearchQueryCancelsThePreviousQueryRequest() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        var previousQueryCancelled = false
        repository.response = { _, query ->
            if (query == "eth") {
                try {
                    delay(1_000)
                    Result.success(listOf(ticker("ETH", "Ethereum", 6.66)))
                } finally {
                    previousQueryCancelled = !currentCoroutineContext().isActive
                }
            } else {
                Result.success(listOf(ticker("BTC", "Bitcoin", 3.25)))
            }
        }

        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged("eth"))
        advanceTimeBy(300)
        runCurrent()
        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged("btc"))
        runCurrent()
        assertTrue(previousQueryCancelled)
        advanceTimeBy(300)
        runCurrent()

        assertEquals(listOf("BTC_USDT"), viewModel.state.value.assets.map { it.symbol })
        assertEquals(TradeMarketsHomeState.Category.All, viewModel.state.value.selectedCategory)
        assertEquals("btc", viewModel.state.value.searchQuery.trim())
    }

    @Test
    fun restoresCachedTabAndEmptyResultsImmediately() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        val allAssets = viewModel.state.value.assets
        repository.response = { _, _ -> Result.success(emptyList()) }

        viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Favorites))
        assertEquals(ContentStatus.Updating, viewModel.state.value.listStatus)
        runCurrent()

        viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.All))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertEquals(allAssets, viewModel.state.value.assets)

        viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Favorites))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertTrue(viewModel.state.value.assets.isEmpty())
        runCurrent()
        assertEquals(
            listOf(TradeTickerCategory.ALL to null, TradeTickerCategory.FAVORITES to null),
            repository.calls
        )
    }

    @Test
    fun mapsEveryCategoryAndReusesItsCachedResult() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        val categories = listOf(
            TradeMarketsHomeState.Category.All to TradeTickerCategory.ALL,
            TradeMarketsHomeState.Category.Stocks to TradeTickerCategory.STOCKS,
            TradeMarketsHomeState.Category.Forex to TradeTickerCategory.FOREX,
            TradeMarketsHomeState.Category.Indices to TradeTickerCategory.INDICES,
            TradeMarketsHomeState.Category.Commodities to TradeTickerCategory.COMMODITIES,
            TradeMarketsHomeState.Category.Favorites to TradeTickerCategory.FAVORITES,
        )
        categories.forEach { (tab, category) ->
            viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(tab))
            runCurrent()
            assertEquals(category to null, repository.calls.last())
        }
        val callCount = repository.calls.size
        categories.forEach { (tab, _) ->
            viewModel.onIntent(TradeMarketsHomeIntent.CategoryTabClick(tab))
            assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        }
        runCurrent()
        assertEquals(callCount, repository.calls.size)
    }

    @Test
    fun clearingSearchRestoresTheBaseListAndKeepsOnlyTheLatestSearch() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        val baseList = viewModel.state.value.assets
        repository.response = { _, _ -> Result.success(emptyList()) }

        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged("aaa"))
        advanceTimeBy(300)
        runCurrent()
        assertTrue(viewModel.state.value.assets.isEmpty())

        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged(""))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertEquals(baseList, viewModel.state.value.assets)

        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged("  aaa "))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertTrue(viewModel.state.value.assets.isEmpty())
        runCurrent()
        assertEquals(2, repository.calls.size)

        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged("eth"))
        advanceTimeBy(300)
        runCurrent()
        val cache = viewModel.state.value.tickerCache.getValue(TradeMarketsHomeState.Category.All)
        assertEquals(setOf("", "eth"), cache.keys)
    }

    @Test
    fun retriesTheSameTabAndQueryAndRestoresResults() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        repository.response = { _, _ -> Result.failure(IllegalStateException("offline")) }

        viewModel.onIntent(TradeMarketsHomeIntent.SearchQueryChanged("doge"))
        advanceTimeBy(300)
        runCurrent()
        assertEquals(ContentStatus.Failed, viewModel.state.value.listStatus)
        assertTrue(viewModel.state.value.assets.isEmpty())

        repository.response = { _, _ -> Result.success(listOf(ticker("DOGE", "Dogecoin", -1.24))) }
        viewModel.onIntent(TradeMarketsHomeIntent.RetryClick)
        runCurrent()
        assertEquals(
            listOf(TradeTickerCategory.ALL to "doge", TradeTickerCategory.ALL to "doge"),
            repository.calls.takeLast(2)
        )
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertEquals("DOGE_USDT", viewModel.state.value.visibleAssets.single().symbol)
    }

    @Test
    fun combinesFiltersAndSortsLocallyAndEmitsAnEffectOnlyForVisibleRows() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()

        viewModel.onIntent(TradeMarketsHomeIntent.FilterClick)
        assertTrue(viewModel.state.value.isFilterOpen)
        viewModel.onIntent(TradeMarketsHomeIntent.FilterSelected(TradeMarketsHomeState.Filter.Hot))
        viewModel.onIntent(TradeMarketsHomeIntent.SortSelected(TradeMarketsHomeState.Sort.ChangeAscending))
        assertEquals(
            listOf("XRP_USDT", "BTC_USDT"),
            viewModel.state.value.visibleAssets.map { it.symbol })
        viewModel.onIntent(TradeMarketsHomeIntent.SortSelected(TradeMarketsHomeState.Sort.NameAscending))
        assertEquals(
            listOf("BTC_USDT", "XRP_USDT"),
            viewModel.state.value.visibleAssets.map { it.symbol })
        viewModel.onIntent(TradeMarketsHomeIntent.FilterDismiss)
        assertFalse(viewModel.state.value.isFilterOpen)

        viewModel.effect.test {
            viewModel.onIntent(TradeMarketsHomeIntent.AssetClick("symbol-xrp", "XRP_USDT"))
            assertEquals(
                TradeMarketsHomeEffect.OpenMarketDetail("symbol-xrp", "XRP_USDT", false),
                awaitItem(),
            )
            expectNoEvents()
        }

        viewModel.onIntent(TradeMarketsHomeIntent.FilterReset)
        assertEquals(viewModel.state.value.assets, viewModel.state.value.visibleAssets)
        assertEquals(1, repository.calls.size)
    }

    @Test
    fun favoriteChangesUpdateCachedTickerRows() = runTest(dispatcher) {
        repository.response = { category, _ ->
            if (category == TradeTickerCategory.FAVORITES) {
                Result.success(emptyList())
            } else {
                Result.success(
                    listOf(
                        ticker("BTC", "Bitcoin", 3.25),
                        ticker("ETH", "Ethereum", 1.2),
                    ),
                )
            }
        }
        val viewModel = createViewModel()
        runCurrent()
        assertFalse(viewModel.state.value.assets.first().isFavorite)

        viewModel.onIntent(
            TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Favorites),
        )
        runCurrent()
        viewModel.onIntent(
            TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.All),
        )
        val listRequestCount = repository.calls.size

        repository.favoriteStates.value = mapOf("symbol-btc" to true)
        runCurrent()

        assertEquals(listRequestCount, repository.calls.size)
        assertTrue(viewModel.state.value.assets.first().isFavorite)
        assertEquals(
            listOf("symbol-btc"),
            viewModel.state.value.tickerCache
                .getValue(TradeMarketsHomeState.Category.Favorites)
                .getValue("")
                .map(TradeMarketsHomeState.TickerRow::id),
        )

        viewModel.onIntent(
            TradeMarketsHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Favorites),
        )
        assertEquals(listRequestCount, repository.calls.size)
        assertEquals(listOf("symbol-btc"), viewModel.state.value.visibleAssets.map { it.id })

        repository.favoriteStates.value = mapOf("symbol-btc" to false)
        runCurrent()

        assertEquals(listRequestCount, repository.calls.size)
        assertTrue(viewModel.state.value.visibleAssets.isEmpty())
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
    }

    @Test
    fun resumingHomeWithinRefreshWindowDoesNotReloadTickers() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        val listRequestCount = repository.calls.size

        viewModel.onScreenResumed()
        runCurrent()

        assertEquals(listRequestCount, repository.calls.size)
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
    }

    private fun createViewModel() = TradeMarketsHomeViewModel(
        ListMarketTickersUseCase(repository),
        ObserveFavoriteStatesUseCase(repository),
    )

    private class FakeTradingSymbolRepository : TradingSymbolRepository {
        val calls = mutableListOf<Pair<TradeTickerCategory, String?>>()
        val favoriteStates = MutableStateFlow<Map<String, Boolean>>(emptyMap())
        var response: suspend (TradeTickerCategory, String?) -> Result<List<TradeTickerItem>> =
            { _, _ ->
                Result.success(
                    listOf(
                        ticker("BTC", "Bitcoin", 3.25, isHot = true),
                        ticker("LTC", "Litecoin", 0.0),
                        ticker("XRP", "Ripple", -4.31, isHot = true),
                    )
                )
            }

        override suspend fun listMarketTickers(
            category: TradeTickerCategory,
            search: String?
        ): Result<List<TradeTickerItem>> {
            calls += category to search
            return response(category, search)
        }

        override fun observeFavoriteStates() = favoriteStates

        override suspend fun getFavorites(): Map<String, Boolean> = favoriteStates.value

        override suspend fun getFavoriteState(symbolId: String): Boolean? = favoriteStates.value[symbolId]

        override suspend fun setFavorite(symbolId: String, symbol: String, isFavorite: Boolean) =
            error("Unexpected request")

        override suspend fun listTradingSymbolRules(): Result<List<TradeTradingSymbolRule>> =
            error("Unexpected request")

        override suspend fun saveTicker(ticker: TradeTickerItem) = error("Unexpected request")

        override fun observeWatchlist() = emptyFlow<List<TradeTickerItem>>()

        override suspend fun refreshWatchlist() = error("Unexpected request")
    }

    private companion object {
        fun ticker(asset: String, name: String, change: Double, isHot: Boolean = false) =
            TradeTickerItem(
                id = "symbol-${asset.lowercase()}",
                symbol = "${asset}_USDT",
                baseAsset = asset,
                baseName = name,
                change24HPercent = change,
                isHot = isHot,
            )
    }
}
