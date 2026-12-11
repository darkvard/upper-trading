package com.upper.trading.presentation.features.trade.markets

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.usecase.market.ListMarketTickersUseCase
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.features.trade.markets.components.toTradeMarketTickerRowModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

@HiltViewModel
internal class TradeMarketsViewModel @Inject constructor(
    private val listMarketTickers: ListMarketTickersUseCase,
) : BaseViewModel<TradeMarketsState, TradeMarketsIntent, TradeMarketsEffect>(TradeMarketsState()) {
    private var loadJob: Job? = null

    init {
        loadTickers()
    }

    override fun onIntent(intent: TradeMarketsIntent) {
        when (intent) {
            is TradeMarketsIntent.CategoryTabClick -> {
                if (intent.category != currentState.selectedCategory) {
                    loadTickers(category = intent.category)
                }
            }

            is TradeMarketsIntent.SearchQueryChanged -> {
                if (intent.value.trim() == currentState.searchQuery.trim()) {
                    setState { copy(searchQuery = intent.value) }
                } else {
                    loadTickers(query = intent.value, debounceMillis = 300L)
                }
            }

            TradeMarketsIntent.FilterClick -> setState { copy(isFilterOpen = true) }
            TradeMarketsIntent.FilterDismiss -> setState { copy(isFilterOpen = false) }
            is TradeMarketsIntent.FilterSelected -> setState { copy(filter = intent.filter) }
            is TradeMarketsIntent.SortSelected -> setState { copy(sort = intent.sort) }
            TradeMarketsIntent.FilterReset -> setState {
                copy(filter = TradeMarketsState.Filter.All, sort = TradeMarketsState.Sort.Default)
            }

            TradeMarketsIntent.RetryClick -> {
                if (currentState.listStatus == ContentStatus.Failed) loadTickers()
            }

            is TradeMarketsIntent.AssetClick -> {
                if (currentState.visibleAssets.any { it.symbol == intent.symbol }) {
                    sendEffect(
                        TradeMarketsEffect.ShowInfo(
                            UiText.StringResource(R.string.market_detail_unavailable, intent.symbol)
                        )
                    )
                }
            }
        }
    }

    private fun loadTickers(
        category: TradeMarketsState.Category = currentState.selectedCategory,
        query: String = currentState.searchQuery,
        debounceMillis: Long = 0L,
    ) {
        loadJob?.cancel()
        val queryKey = query.trim()
        if (currentState.tickerCache[category]?.containsKey(queryKey) == true) {
            setState {
                copy(
                    selectedCategory = category,
                    searchQuery = query,
                    listStatus = ContentStatus.Ready
                )
            }
            return
        }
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
        loadJob = viewModelScope.launch {
            if (debounceMillis > 0L) delay(debounceMillis)
            val result = listMarketTickers(category.tickerCategory, queryKey.ifEmpty { null })
            ensureActive()
            result.fold(
                onSuccess = { tickers ->
                    val rows = tickers.map { it.toTradeMarketTickerRowModel() }
                    setState {
                        val categoryCache = tickerCache[category].orEmpty().filterKeys {
                            it.isEmpty() || queryKey.isEmpty()
                        }

                        // `key to value` creates a Pair<Key, Value> for a map entry.
                        // `map + pair` returns a new immutable map: it copies the old entries
                        // and adds/replaces that key. It does not mutate the existing state.
                        //
                        // Expanded equivalent:
                        // val updatedCategoryCache = categoryCache.toMutableMap()
                        // updatedCategoryCache[queryKey] = rows
                        // val updatedTickerCache = tickerCache.toMutableMap()
                        // updatedTickerCache[category] = updatedCategoryCache
                        copy(
                            listStatus = ContentStatus.Ready,
                            tickerCache = tickerCache + (category to (categoryCache + (queryKey to rows))),
                        )
                    }
                },
                onFailure = {
                    setState { copy(listStatus = ContentStatus.Failed) }
                },
            )
        }
    }
}
