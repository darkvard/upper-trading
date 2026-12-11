package com.upper.trading.presentation.features.trade.services

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.usecase.market.GetServicesOverviewUseCase
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.features.trade.markets.TradeMarketsState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

@HiltViewModel
internal class TradeServicesViewModel @Inject constructor(
    private val getServicesOverview: GetServicesOverviewUseCase,
) : BaseViewModel<TradeServicesState, TradeServicesIntent, TradeServicesEffect>(TradeServicesState()) {
    private var loadJob: Job? = null
    private val overviewCache = mutableMapOf<TradeMarketsState.Category, TradeServicesOverview>()

    init {
        loadOverview(currentState.selectedCategory)
    }

    override fun onIntent(intent: TradeServicesIntent) {
        when (intent) {
            is TradeServicesIntent.CategoryTabClick -> if (
                intent.category in servicesCategories && intent.category != currentState.selectedCategory
            ) {
                loadOverview(intent.category)
            }

            TradeServicesIntent.MarketBreadthInfoClick -> sendEffect(TradeServicesEffect.ShowMarketBreadthTooltip)
            is TradeServicesIntent.MonitorClick -> sendEffect(
                TradeServicesEffect.OpenMarketMonitor(
                    intent.monitor,
                    currentState.selectedCategory.toTickerCategory()
                )
            )

            is TradeServicesIntent.HighlightClick -> if (
                currentState.overview?.highlights?.any { it.instrumentId == intent.instrumentId } == true
            ) {
                sendEffect(TradeServicesEffect.OpenInstrumentDetail(intent.instrumentId))
            }

            TradeServicesIntent.SeeAllHighlightsClick -> sendEffect(
                TradeServicesEffect.OpenActivityScreener(currentState.selectedCategory.toTickerCategory())
            )

            TradeServicesIntent.RetryClick -> loadOverview(currentState.selectedCategory)
            TradeServicesIntent.Refresh -> loadOverview(
                currentState.selectedCategory,
                isRefresh = true
            )
        }
    }

    private fun loadOverview(category: TradeMarketsState.Category, isRefresh: Boolean = false) {
        loadJob?.cancel()
        val cached = overviewCache[category]
        if (cached != null && !isRefresh) {
            setState {
                copy(
                    selectedCategory = category,
                    overview = cached,
                    overviewStatus = ContentStatus.Ready,
                    refreshStatus = null
                )
            }
            return
        }
        setState {
            copy(
                selectedCategory = category,
                overview = cached,
                overviewStatus = if (overviewStatus == ContentStatus.InitialLoading) {
                    ContentStatus.InitialLoading
                } else {
                    ContentStatus.Updating
                },
                refreshStatus = if (isRefresh) ContentStatus.Updating else null,
            )
        }
        loadJob = viewModelScope.launch {
            val result = getServicesOverview(category.toTickerCategory())
            ensureActive()

            result.fold(
                onSuccess = { overview ->
                    overviewCache[category] = overview
                    setState {
                        copy(
                            overview = overview,
                            overviewStatus = ContentStatus.Ready,
                            refreshStatus = null
                        )
                    }
                },
                onFailure = {
                    setState {
                        copy(
                            overviewStatus = if (cached == null) ContentStatus.Failed else ContentStatus.Ready,
                            refreshStatus = null,
                        )
                    }
                },
            )
        }
    }
}
