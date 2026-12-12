package com.upper.trading.presentation.features.trade.services

import com.upper.trading.domain.model.TradeCandleInterval
import com.upper.trading.domain.model.TradeDataCoverage
import com.upper.trading.domain.model.TradeMarketBreadth
import com.upper.trading.domain.model.TradeMarketCandle
import com.upper.trading.domain.model.TradeMarketTrade
import com.upper.trading.domain.model.TradeOrderBookSnapshot
import com.upper.trading.domain.model.TradePriceReferencePolicy
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.model.TradeTickerCategory
import com.upper.trading.domain.model.TradeTickerItem
import com.upper.trading.domain.model.TradeTradingSymbolRule
import com.upper.trading.domain.model.TradeWatchlistSymbolParams
import com.upper.trading.domain.repository.MarketRepository
import com.upper.trading.domain.usecase.market.GetServicesOverviewUseCase
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState
import com.upper.trading.presentation.features.trade.home.services.TradeServicesHomeIntent
import com.upper.trading.presentation.features.trade.home.services.TradeServicesHomeViewModel
import com.upper.trading.presentation.model.ContentStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TradeServicesHomeViewModelTest {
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
    fun cachesInitialRequestAfterSwitchingTabsWithoutReplacingVisibleOverview() =
        runTest(dispatcher) {
            val initialResult = CompletableDeferred<Result<TradeServicesOverview>>()
            repository.overviewResponse = { category ->
                if (category == TradeTickerCategory.ALL) {
                    initialResult.await()
                } else {
                    Result.success(overview(category))
                }
            }
            val viewModel = createViewModel()
            runCurrent()

            viewModel.onIntent(
                TradeServicesHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Crypto)
            )
            runCurrent()
            val visibleCryptoOverview = viewModel.state.value.overview
            assertEquals(TradeTickerCategory.CRYPTO, visibleCryptoOverview?.category)

            initialResult.complete(Result.success(overview(TradeTickerCategory.ALL)))
            runCurrent()

            assertEquals(TradeMarketsHomeState.Category.Crypto, viewModel.state.value.selectedCategory)
            assertSame(visibleCryptoOverview, viewModel.state.value.overview)
            assertEquals(
                listOf(TradeTickerCategory.ALL, TradeTickerCategory.CRYPTO),
                repository.calls,
            )

            viewModel.onIntent(
                TradeServicesHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.All)
            )

            assertEquals(TradeTickerCategory.ALL, viewModel.state.value.overview?.category)
            assertEquals(2, repository.calls.size)
        }

    @Test
    fun returningToAnInFlightCategoryReusesItsExistingJob() = runTest(dispatcher) {
        val initialResult = CompletableDeferred<Result<TradeServicesOverview>>()
        repository.overviewResponse = { category ->
            if (category == TradeTickerCategory.ALL) {
                initialResult.await()
            } else {
                Result.success(overview(category))
            }
        }
        val viewModel = createViewModel()
        runCurrent()

        viewModel.onIntent(
            TradeServicesHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Crypto)
        )
        runCurrent()
        viewModel.onIntent(
            TradeServicesHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.All)
        )

        assertEquals(TradeMarketsHomeState.Category.All, viewModel.state.value.selectedCategory)
        assertEquals(ContentStatus.Updating, viewModel.state.value.overviewStatus)
        assertEquals(1, repository.calls.count { it == TradeTickerCategory.ALL })

        initialResult.complete(Result.success(overview(TradeTickerCategory.ALL)))
        runCurrent()

        assertEquals(ContentStatus.Ready, viewModel.state.value.overviewStatus)
        assertEquals(TradeTickerCategory.ALL, viewModel.state.value.overview?.category)
        assertEquals(1, repository.calls.count { it == TradeTickerCategory.ALL })
    }

    @Test
    fun backgroundFailureDoesNotChangeUiAndReloadsWhenTheCategoryIsSelectedAgain() =
        runTest(dispatcher) {
            val initialResult = CompletableDeferred<Result<TradeServicesOverview>>()
            var allRequests = 0
            repository.overviewResponse = { category ->
                if (category == TradeTickerCategory.ALL) {
                    allRequests++
                    if (allRequests == 1) {
                        initialResult.await()
                    } else {
                        Result.success(overview(category))
                    }
                } else {
                    Result.success(overview(category))
                }
            }
            val viewModel = createViewModel()
            runCurrent()
            viewModel.onIntent(
                TradeServicesHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Crypto)
            )
            runCurrent()
            val visibleCryptoOverview = viewModel.state.value.overview

            initialResult.complete(Result.failure(IllegalStateException("offline")))
            runCurrent()

            assertSame(visibleCryptoOverview, viewModel.state.value.overview)
            assertEquals(ContentStatus.Ready, viewModel.state.value.overviewStatus)

            viewModel.onIntent(
                TradeServicesHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.All)
            )
            runCurrent()

            assertEquals(2, allRequests)
            assertEquals(TradeTickerCategory.ALL, viewModel.state.value.overview?.category)
            assertEquals(ContentStatus.Ready, viewModel.state.value.overviewStatus)
        }

    @Test
    fun refreshOnlyReplacesTheRequestForItsOwnCategory() = runTest(dispatcher) {
        val initialResult = CompletableDeferred<Result<TradeServicesOverview>>()
        var cryptoRequests = 0
        var firstCryptoRequestCancelled = false
        repository.overviewResponse = { category ->
            when (category) {
                TradeTickerCategory.ALL -> initialResult.await()
                TradeTickerCategory.CRYPTO -> {
                    cryptoRequests++
                    if (cryptoRequests == 1) {
                        try {
                            awaitCancellation()
                        } finally {
                            firstCryptoRequestCancelled = !currentCoroutineContext().isActive
                        }
                    } else {
                        Result.success(overview(category))
                    }
                }

                else -> Result.success(overview(category))
            }
        }
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onIntent(
            TradeServicesHomeIntent.CategoryTabClick(TradeMarketsHomeState.Category.Crypto)
        )
        runCurrent()

        viewModel.onIntent(TradeServicesHomeIntent.Refresh)
        runCurrent()

        assertTrue(firstCryptoRequestCancelled)
        assertEquals(2, cryptoRequests)
        assertEquals(1, repository.calls.count { it == TradeTickerCategory.ALL })
        assertEquals(ContentStatus.Ready, viewModel.state.value.overviewStatus)

        initialResult.complete(Result.success(overview(TradeTickerCategory.ALL)))
        runCurrent()
    }

    private fun createViewModel() =
        TradeServicesHomeViewModel(GetServicesOverviewUseCase(repository))

    private class FakeMarketRepository : MarketRepository {
        val calls = mutableListOf<TradeTickerCategory>()
        var overviewResponse: suspend (TradeTickerCategory) -> Result<TradeServicesOverview> = {
            Result.success(overview(it))
        }

        override suspend fun getServicesOverview(
            category: TradeTickerCategory,
        ): Result<TradeServicesOverview> {
            calls += category
            return overviewResponse(category)
        }

        override suspend fun listTradingSymbolRules(): Result<List<TradeTradingSymbolRule>> =
            error("Unexpected request")

        override suspend fun listMarketTickers(
            category: TradeTickerCategory,
            search: String?,
        ): Result<List<TradeTickerItem>> = error("Unexpected request")

        override suspend fun addWatchlistSymbol(params: TradeWatchlistSymbolParams): Result<Unit> =
            error("Unexpected request")

        override suspend fun removeWatchlistSymbol(symbol: String): Result<Unit> =
            error("Unexpected request")

        override suspend fun getSymbolCandles(
            symbol: String,
            interval: TradeCandleInterval,
            limit: Int,
        ): Result<List<TradeMarketCandle>> = error("Unexpected request")

        override suspend fun getSymbolOrderBook(
            symbol: String,
            depth: Int,
        ): Result<TradeOrderBookSnapshot> = error("Unexpected request")

        override suspend fun getSymbolRecentTrades(
            symbol: String,
            limit: Int,
        ): Result<List<TradeMarketTrade>> = error("Unexpected request")

        override fun observeWatchlist() = emptyFlow<List<TradeTickerItem>>()

        override suspend fun refreshWatchlist(): Result<List<TradeTickerItem>> =
            error("Unexpected request")
    }

    private companion object {
        fun overview(category: TradeTickerCategory) = TradeServicesOverview(
            category = category,
            updatedAt = "",
            breadth = TradeMarketBreadth(
                category = category,
                advancingCount = 0,
                decliningCount = 0,
                unchangedCount = 0,
                eligibleInstrumentCount = 0,
                advancingPercentage = null,
                decliningPercentage = null,
                referencePolicy = TradePriceReferencePolicy.UNAVAILABLE,
                dataCoverage = TradeDataCoverage.UNAVAILABLE,
            ),
            highlights = emptyList(),
            capabilities = emptyMap(),
        )
    }
}
