package com.upper.trading.presentation.features.analytics.home

import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class AnalyticsHomeViewModel @Inject constructor() :
    BaseViewModel<AnalyticsHomeState, Nothing, Nothing>(AnalyticsHomeState()) {

    override fun onIntent(intent: Nothing) = Unit
}
