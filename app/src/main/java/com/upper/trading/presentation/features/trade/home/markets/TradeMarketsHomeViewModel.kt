package com.upper.trading.presentation.features.trade.home.markets

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.usecase.symbol.ListMarketTickersUseCase
import com.upper.trading.domain.usecase.symbol.ObserveFavoriteStatesUseCase
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.features.trade.home.markets.components.toTradeMarketTickerRowModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
internal class TradeMarketsHomeViewModel @Inject constructor(
    private val listMarketTickers: ListMarketTickersUseCase,
    private val observeFavoriteStates: ObserveFavoriteStatesUseCase,
) : BaseViewModel<TradeMarketsHomeState, TradeMarketsHomeIntent, TradeMarketsHomeEffect>(TradeMarketsHomeState()) {
    private data class TickerRequestKey(
        val category: TradeMarketsHomeState.Category,
        val query: String,
    )

    private val loadJobs = mutableMapOf<TickerRequestKey, Job>()
    private val lastSuccessfulLoadAtMillis = mutableMapOf<TickerRequestKey, Long>()
    private var hasLoadedTickers = false

    init {
        observeFavoriteStates()
            .distinctUntilChanged()
            .onEach(::onFavoriteStatesChanged)
            .launchIn(viewModelScope)
        loadTickers()
    }

    private fun onFavoriteStatesChanged(favorites: Map<String, Boolean>) {
        if (favorites == currentState.favoriteStates) return
        val changedSymbolIds = (currentState.favoriteStates.keys + favorites.keys)
            .filterTo(mutableSetOf()) { symbolId ->
                currentState.favoriteStates[symbolId] != favorites[symbolId]
            }
        if (changedSymbolIds.isEmpty()) return

        setState {
            copy(
                favoriteStates = favorites,
                tickerCache = tickerCache.updateFavoriteRows(changedSymbolIds, favorites),
            )
        }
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
                currentState.visibleAssets.firstOrNull { it.id == intent.symbolId }?.let { ticker ->
                    sendEffect(
                        TradeMarketsHomeEffect.OpenMarketDetail(
                            symbolId = ticker.id,
                            symbol = ticker.symbol,
                            isFavorite = ticker.isFavorite,
                        ),
                    )
                }
            }
        }
    }

    fun onScreenResumed() {
        if (!hasLoadedTickers || currentState.listStatus != ContentStatus.Ready) return

        val requestKey = TickerRequestKey(
            category = currentState.selectedCategory,
            query = currentState.searchQuery.trim(),
        )
        val lastLoadedAt = lastSuccessfulLoadAtMillis[requestKey] ?: return
        if (System.currentTimeMillis() - lastLoadedAt >= HOME_TICKER_REFRESH_INTERVAL_MILLIS) {
            loadTickers(forceReload = true)
        }
    }

    private fun loadTickers(
        category: TradeMarketsHomeState.Category = currentState.selectedCategory,
        query: String = currentState.searchQuery,
        debounceMillis: Long = 0L,
        forceReload: Boolean = false,
    ) {
        val requestKey = TickerRequestKey(category, query.trim())
        // containsKey also recognizes an empty list as a valid cached result.
        if (!forceReload && currentState.tickerCache[category]?.containsKey(requestKey.query) == true) {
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
        val hasCachedResults = currentState.tickerCache[category]?.containsKey(requestKey.query) == true
        setState {
            copy(
                selectedCategory = category,
                searchQuery = query,
                listStatus = if (listStatus == ContentStatus.InitialLoading) {
                    ContentStatus.InitialLoading
                } else if (hasCachedResults) {
                    ContentStatus.Ready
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
                        hasLoadedTickers = true
                        lastSuccessfulLoadAtMillis[requestKey] = System.currentTimeMillis()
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
                                copy(
                                    listStatus = if (
                                        tickerCache[requestKey.category]?.containsKey(requestKey.query) == true
                                    ) {
                                        ContentStatus.Ready
                                    } else {
                                        ContentStatus.Failed
                                    },
                                )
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

private fun Map<TradeMarketsHomeState.Category, Map<String, List<TradeMarketsHomeState.TickerRow>>>
    .updateFavoriteRows(
        changedSymbolIds: Set<String>,
        favoriteStates: Map<String, Boolean>,
    ): Map<TradeMarketsHomeState.Category, Map<String, List<TradeMarketsHomeState.TickerRow>>> {
    val favoriteCategory = TradeMarketsHomeState.Category.Favorites
    val cachedRowsById = values
        .asSequence()
        .flatMap { queryResults -> queryResults.values.asSequence() }
        .flatten()
        .distinctBy(TradeMarketsHomeState.TickerRow::id)
        .associateBy(TradeMarketsHomeState.TickerRow::id)
    val currentFavoriteQueries = get(favoriteCategory) ?: return this

    val updatedFavoriteQueries = currentFavoriteQueries.mapValues { (query, rows) ->
        val updatedRows = rows.filterNot { row ->
            row.id in changedSymbolIds && favoriteStates[row.id] != true
        }.toMutableList()

        changedSymbolIds.forEach { symbolId ->
            if (favoriteStates[symbolId] == true && updatedRows.none { it.id == symbolId }) {
                val row = cachedRowsById[symbolId]
                if (row != null && row.matchesTickerQuery(query)) updatedRows += row
            }
        }

        updatedRows
    }

    return this + (favoriteCategory to updatedFavoriteQueries)
}

private fun TradeMarketsHomeState.TickerRow.matchesTickerQuery(query: String): Boolean =
    query.isBlank() || symbol.contains(query, ignoreCase = true) ||
        baseAsset.contains(query, ignoreCase = true) || name.contains(query, ignoreCase = true)

private const val HOME_TICKER_REFRESH_INTERVAL_MILLIS = 2 * 60 * 1000L
