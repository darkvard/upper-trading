package com.upper.trading.presentation.features.trade.markets

import app.cash.turbine.test
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.CandleInterval
import com.upper.trading.domain.model.TickerCategory
import com.upper.trading.domain.model.TickerItem
import com.upper.trading.domain.model.WatchlistSymbolParams
import com.upper.trading.domain.repository.MarketRepository
import com.upper.trading.domain.usecase.market.ListMarketTickersUseCase
import com.upper.trading.presentation.base.ContentStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow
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
class MarketsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeMarketRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsCryptoAndCancelsAnInFlightSearchWhenChangingTab() = runTest(dispatcher) {
        val viewModel = createViewModel()
        assertEquals(ContentStatus.InitialLoading, viewModel.state.value.listStatus)
        runCurrent()
        assertEquals(listOf(TickerCategory.CRYPTO to null), repository.calls)

        repository.response = { category, _ ->
            if (category == TickerCategory.CRYPTO) {
                delay(1_000)
                Result.success(listOf(ticker("ETH", "Ethereum", 6.66)))
            } else {
                Result.success(listOf(ticker("BTC", "Bitcoin", 3.25)))
            }
        }
        viewModel.onIntent(MarketsIntent.SearchQueryChanged("b"))
        advanceTimeBy(150)
        viewModel.onIntent(MarketsIntent.SearchQueryChanged("  btc  "))
        advanceTimeBy(299)
        assertEquals(1, repository.calls.size)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(TickerCategory.CRYPTO to "btc", repository.calls.last())

        viewModel.onIntent(MarketsIntent.CategoryTabClick(MarketsState.Category.Favorites))
        runCurrent()
        advanceTimeBy(1_000)
        assertEquals(TickerCategory.FAVORITES to "btc", repository.calls.last())
        assertEquals("  btc  ", viewModel.state.value.searchQuery)
        assertEquals(listOf("BTC_USDT"), viewModel.state.value.assets.map { it.symbol })
    }

    @Test
    fun restoresCachedTabAndEmptyResultsImmediately() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        val crypto = viewModel.state.value.assets
        repository.response = { _, _ -> Result.success(emptyList()) }

        viewModel.onIntent(MarketsIntent.CategoryTabClick(MarketsState.Category.Favorites))
        assertEquals(ContentStatus.Updating, viewModel.state.value.listStatus)
        runCurrent()

        viewModel.onIntent(MarketsIntent.CategoryTabClick(MarketsState.Category.Cryptocurrency))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertEquals(crypto, viewModel.state.value.assets)

        viewModel.onIntent(MarketsIntent.CategoryTabClick(MarketsState.Category.Favorites))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertTrue(viewModel.state.value.assets.isEmpty())
        runCurrent()
        assertEquals(listOf(TickerCategory.CRYPTO to null, TickerCategory.FAVORITES to null), repository.calls)
    }

    @Test
    fun mapsEveryCategoryAndReusesItsCachedResult() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        val categories = listOf(
            MarketsState.Category.All to TickerCategory.ALL,
            MarketsState.Category.Stocks to TickerCategory.STOCKS,
            MarketsState.Category.Forex to TickerCategory.FOREX,
            MarketsState.Category.Indices to TickerCategory.INDICES,
            MarketsState.Category.Commodities to TickerCategory.COMMODITIES,
            MarketsState.Category.Favorites to TickerCategory.FAVORITES,
        )
        categories.forEach { (tab, category) ->
            viewModel.onIntent(MarketsIntent.CategoryTabClick(tab))
            runCurrent()
            assertEquals(category to null, repository.calls.last())
        }
        val callCount = repository.calls.size
        categories.forEach { (tab, _) ->
            viewModel.onIntent(MarketsIntent.CategoryTabClick(tab))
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

        viewModel.onIntent(MarketsIntent.SearchQueryChanged("aaa"))
        advanceTimeBy(300)
        runCurrent()
        assertTrue(viewModel.state.value.assets.isEmpty())

        viewModel.onIntent(MarketsIntent.SearchQueryChanged(""))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertEquals(baseList, viewModel.state.value.assets)

        viewModel.onIntent(MarketsIntent.SearchQueryChanged("  aaa "))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertTrue(viewModel.state.value.assets.isEmpty())
        runCurrent()
        assertEquals(2, repository.calls.size)

        viewModel.onIntent(MarketsIntent.SearchQueryChanged("eth"))
        advanceTimeBy(300)
        runCurrent()
        val cache = viewModel.state.value.tickerCache.getValue(MarketsState.Category.Cryptocurrency)
        assertEquals(setOf("", "eth"), cache.keys)
    }

    @Test
    fun retriesTheSameTabAndQueryAndRestoresResults() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()
        repository.response = { _, _ -> Result.failure(IllegalStateException("offline")) }

        viewModel.onIntent(MarketsIntent.SearchQueryChanged("doge"))
        advanceTimeBy(300)
        runCurrent()
        assertEquals(ContentStatus.Failed, viewModel.state.value.listStatus)
        assertTrue(viewModel.state.value.assets.isEmpty())

        repository.response = { _, _ -> Result.success(listOf(ticker("DOGE", "Dogecoin", -1.24))) }
        viewModel.onIntent(MarketsIntent.RetryClick)
        runCurrent()
        assertEquals(listOf(TickerCategory.CRYPTO to "doge", TickerCategory.CRYPTO to "doge"), repository.calls.takeLast(2))
        assertEquals(ContentStatus.Ready, viewModel.state.value.listStatus)
        assertEquals("DOGE_USDT", viewModel.state.value.visibleAssets.single().symbol)
    }

    @Test
    fun combinesFiltersAndSortsLocallyAndEmitsAnEffectOnlyForVisibleRows() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()

        viewModel.onIntent(MarketsIntent.FilterClick)
        assertTrue(viewModel.state.value.isFilterOpen)
        viewModel.onIntent(MarketsIntent.FilterSelected(MarketsState.Filter.Hot))
        viewModel.onIntent(MarketsIntent.SortSelected(MarketsState.Sort.ChangeAscending))
        assertEquals(listOf("XRP_USDT", "BTC_USDT"), viewModel.state.value.visibleAssets.map { it.symbol })
        viewModel.onIntent(MarketsIntent.SortSelected(MarketsState.Sort.NameAscending))
        assertEquals(listOf("BTC_USDT", "XRP_USDT"), viewModel.state.value.visibleAssets.map { it.symbol })
        viewModel.onIntent(MarketsIntent.FilterDismiss)
        assertFalse(viewModel.state.value.isFilterOpen)

        viewModel.effect.test {
            viewModel.onIntent(MarketsIntent.AssetClick("LTC_USDT"))
            viewModel.onIntent(MarketsIntent.AssetClick("XRP_USDT"))
            assertEquals(
                MarketsEffect.ShowInfo(UiText.StringResource(R.string.market_detail_unavailable, "XRP_USDT")),
                awaitItem(),
            )
            expectNoEvents()
        }

        viewModel.onIntent(MarketsIntent.FilterReset)
        assertEquals(viewModel.state.value.assets, viewModel.state.value.visibleAssets)
        assertEquals(1, repository.calls.size)
    }

    private fun createViewModel() = MarketsViewModel(ListMarketTickersUseCase(repository))

    private class FakeMarketRepository : MarketRepository {
        val calls = mutableListOf<Pair<TickerCategory, String?>>()
        var response: suspend (TickerCategory, String?) -> Result<List<TickerItem>> = { _, _ ->
            Result.success(
                listOf(
                    ticker("BTC", "Bitcoin", 3.25, isHot = true),
                    ticker("LTC", "Litecoin", 0.0),
                    ticker("XRP", "Ripple", -4.31, isHot = true),
                )
            )
        }

        override suspend fun listMarketTickers(category: TickerCategory, search: String?): Result<List<TickerItem>> {
            calls += category to search
            return response(category, search)
        }

        override suspend fun listTradingSymbolRules() = error("Unexpected request")
        override suspend fun addWatchlistSymbol(params: WatchlistSymbolParams) = error("Unexpected request")
        override suspend fun removeWatchlistSymbol(symbol: String) = error("Unexpected request")
        override suspend fun getSymbolCandles(symbol: String, interval: CandleInterval, limit: Int) = error("Unexpected request")
        override suspend fun getSymbolOrderBook(symbol: String, depth: Int) = error("Unexpected request")
        override suspend fun getSymbolRecentTrades(symbol: String, limit: Int) = error("Unexpected request")
        override fun observeWatchlist() = emptyFlow<List<TickerItem>>()
        override suspend fun refreshWatchlist() = error("Unexpected request")
    }

    private companion object {
        fun ticker(asset: String, name: String, change: Double, isHot: Boolean = false) = TickerItem(
            symbol = "${asset}_USDT",
            baseAsset = asset,
            baseName = name,
            change24HPercent = change,
            isHot = isHot,
        )
    }
}
