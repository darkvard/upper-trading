package com.upper.trading.presentation.features.trade.home.markets

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.usecase.market.ListMarketTickersUseCase
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.features.trade.home.markets.components.toTradeMarketTickerRowModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

@HiltViewModel
internal class TradeMarketsHomeViewModel @Inject constructor(
    private val listMarketTickers: ListMarketTickersUseCase,
) : BaseViewModel<TradeMarketsHomeState, TradeMarketsHomeIntent, TradeMarketsHomeEffect>(TradeMarketsHomeState()) {
    private data class TickerRequestKey(
        val category: TradeMarketsHomeState.Category,
        val query: String,
    )

    private val loadJobs = mutableMapOf<TickerRequestKey, Job>()

    init {
        loadTickers()
    }

    override fun onIntent(intent: TradeMarketsHomeIntent) {
        when (intent) {
            is TradeMarketsHomeIntent.CategoryTabClick -> {
                if (intent.category != currentState.selectedCategory) {
                    loadTickers(category = intent.category)
                }
            }

            is TradeMarketsHomeIntent.SearchQueryChanged -> {
                if (intent.value.trim() == currentState.searchQuery.trim()) {
                    setState { copy(searchQuery = intent.value) }
                } else {
                    cancelJobsForObsoleteQuery(intent.value.trim())
                    loadTickers(query = intent.value, debounceMillis = 300L)
                }
            }

            TradeMarketsHomeIntent.FilterClick -> setState { copy(isFilterOpen = true) }
            TradeMarketsHomeIntent.FilterDismiss -> setState { copy(isFilterOpen = false) }
            is TradeMarketsHomeIntent.FilterSelected -> setState { copy(filter = intent.filter) }
            is TradeMarketsHomeIntent.SortSelected -> setState { copy(sort = intent.sort) }
            TradeMarketsHomeIntent.FilterReset -> setState {
                copy(filter = TradeMarketsHomeState.Filter.All, sort = TradeMarketsHomeState.Sort.Default)
            }

            TradeMarketsHomeIntent.RetryClick -> {
                if (currentState.listStatus == ContentStatus.Failed) loadTickers()
            }

            is TradeMarketsHomeIntent.AssetClick -> {
                if (currentState.visibleAssets.any { it.symbol == intent.symbol }) {
                    sendEffect(TradeMarketsHomeEffect.OpenMarketDetail(intent.symbol))
                }
            }
        }
    }

    private fun loadTickers(
        category: TradeMarketsHomeState.Category = currentState.selectedCategory,
        query: String = currentState.searchQuery,
        debounceMillis: Long = 0L,
    ) {
        val requestKey = TickerRequestKey(category, query.trim())
        // containsKey also recognizes an empty list as a valid cached result.
        if (currentState.tickerCache[category]?.containsKey(requestKey.query) == true) {
            setState {
                copy(
                    selectedCategory = category,
                    searchQuery = query,
                    listStatus = ContentStatus.Ready,
                )
            }
            return
        }

        // Reuse the exact category/query job if this tab is already loading.
        val isRequestAlreadyRunning = loadJobs[requestKey]?.isActive == true
        setState {
            copy(
                selectedCategory = category,
                searchQuery = query,
                listStatus = if (listStatus == ContentStatus.InitialLoading) {
                    ContentStatus.InitialLoading
                } else {
                    ContentStatus.Updating
                },
            )
        }
        if (isRequestAlreadyRunning) return

        startTickerLoad(requestKey, debounceMillis)
    }

    private fun startTickerLoad(requestKey: TickerRequestKey, debounceMillis: Long) {
        lateinit var job: Job
        job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            try {
                if (debounceMillis > 0L) delay(debounceMillis)
                val result = listMarketTickers(
                    category = requestKey.category.tickerCategory,
                    search = requestKey.query.ifEmpty { null },
                )
                ensureActive()
                result.fold(
                    onSuccess = { tickers ->
                        val rows = tickers.map { it.toTradeMarketTickerRowModel() }
                        setState {
                            val categoryCache =
                                tickerCache[requestKey.category].orEmpty().filterKeys {
                                    it.isEmpty() || requestKey.query.isEmpty()
                                }
                            val isVisibleRequest =
                                selectedCategory == requestKey.category && searchQuery.trim() == requestKey.query
                            copy(
                                listStatus = if (isVisibleRequest) ContentStatus.Ready else listStatus,
                                tickerCache =
                                    tickerCache + (requestKey.category to (categoryCache + (requestKey.query to rows))),
                            )
                        }
                    },
                    onFailure = {
                        setState {
                            if (
                                selectedCategory == requestKey.category &&
                                searchQuery.trim() == requestKey.query
                            ) {
                                copy(listStatus = ContentStatus.Failed)
                            } else {
                                this
                            }
                        }
                    },
                )
            } finally {
                if (loadJobs[requestKey] === job) loadJobs.remove(requestKey)
            }
        }
        loadJobs[requestKey] = job
        job.start()
    }

    private fun cancelJobsForObsoleteQuery(query: String) {
        // Search is latest-wins: changing the query cancels old searches across categories.
        loadJobs.forEach { (requestKey, job) ->
            if (requestKey.query != query) job.cancel()
        }
    }
}
