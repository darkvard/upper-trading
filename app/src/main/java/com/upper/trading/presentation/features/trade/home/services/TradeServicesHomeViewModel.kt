package com.upper.trading.presentation.features.trade.home.services

import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.model.TradeServicesOverview
import com.upper.trading.domain.usecase.market.GetServicesOverviewUseCase
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.model.ContentStatus
import com.upper.trading.presentation.features.trade.home.markets.TradeMarketsHomeState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

private const val MIN_INITIAL_LOADING_DURATION_MS = 300L

@HiltViewModel
internal class TradeServicesHomeViewModel @Inject constructor(
    private val getServicesOverview: GetServicesOverviewUseCase,
) : BaseViewModel<TradeServicesHomeState, TradeServicesHomeIntent, TradeServicesHomeEffect>(TradeServicesHomeState()) {
    private val loadJobs = mutableMapOf<TradeMarketsHomeState.Category, Job>()
    private val overviewCache = mutableMapOf<TradeMarketsHomeState.Category, TradeServicesOverview>()

    init {
        loadOverview(currentState.selectedCategory)
    }

    override fun onIntent(intent: TradeServicesHomeIntent) {
        when (intent) {
            is TradeServicesHomeIntent.CategoryTabClick -> if (
                intent.category in servicesCategories && intent.category != currentState.selectedCategory
            ) {
                loadOverview(intent.category)
            }

            TradeServicesHomeIntent.MarketBreadthInfoClick -> sendEffect(TradeServicesHomeEffect.ShowMarketBreadthTooltip)
            is TradeServicesHomeIntent.MonitorClick -> sendEffect(
                TradeServicesHomeEffect.OpenMarketMonitor(
                    intent.monitor,
                    currentState.selectedCategory.toTickerCategory()
                )
            )

            is TradeServicesHomeIntent.HighlightClick -> if (
                currentState.overview?.highlights?.any { it.instrumentId == intent.instrumentId } == true
            ) {
                sendEffect(TradeServicesHomeEffect.OpenInstrumentDetail(intent.instrumentId))
            }

            TradeServicesHomeIntent.SeeAllHighlightsClick -> sendEffect(
                TradeServicesHomeEffect.OpenActivityScreener(currentState.selectedCategory.toTickerCategory())
            )

            TradeServicesHomeIntent.RetryClick -> loadOverview(currentState.selectedCategory)
            TradeServicesHomeIntent.Refresh -> loadOverview(
                currentState.selectedCategory,
                isRefresh = true
            )
        }
    }

    private fun loadOverview(category: TradeMarketsHomeState.Category, isRefresh: Boolean = false) {
        val cached = overviewCache[category]
        if (cached != null && !isRefresh) {
            setState {
                copy(
                    selectedCategory = category,
                    overview = cached,
                    overviewStatus = ContentStatus.Ready,
                    refreshStatus = null,
                )
            }
            return
        }

        if (isRefresh) {
            // Refresh replaces only this category's request; other tabs continue loading.
            loadJobs.remove(category)?.cancel()
        }

        // A non-refresh cache hit already returned above, so cached is null for this dedup case.
        val isRequestAlreadyRunning = !isRefresh && cached == null && loadJobs[category]?.isActive == true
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
        if (isRequestAlreadyRunning) return

        startOverviewLoad(category, cached)
    }

    private fun startOverviewLoad(
        category: TradeMarketsHomeState.Category,
        cached: TradeServicesOverview?,
    ) {
        lateinit var job: Job
        job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            try {
                val requestStartedAt = SystemClock.elapsedRealtime()
                val result = getServicesOverview(category.toTickerCategory())
                if (cached == null) {
                    val remainingLoadingTime = MIN_INITIAL_LOADING_DURATION_MS -
                        (SystemClock.elapsedRealtime() - requestStartedAt)
                    if (remainingLoadingTime > 0L) delay(remainingLoadingTime)
                }
                ensureActive()
                result.fold(
                    onSuccess = { overview ->
                        overviewCache[category] = overview
                        setState {
                            if (selectedCategory != category) {
                                this
                            } else {
                                copy(
                                    overview = overview,
                                    overviewStatus = ContentStatus.Ready,
                                    refreshStatus = null,
                                )
                            }
                        }
                    },
                    onFailure = {
                        setState {
                            if (selectedCategory != category) {
                                this
                            } else {
                                // Cold-load failure has no cache; failed refresh keeps stale data usable.
                                copy(
                                    overviewStatus = if (cached == null) {
                                        ContentStatus.Failed
                                    } else {
                                        ContentStatus.Ready
                                    },
                                    refreshStatus = null,
                                )
                            }
                        }
                    },
                )
            } finally {
                if (loadJobs[category] === job) loadJobs.remove(category)
            }
        }
        loadJobs[category] = job
        job.start()
    }
}
