package com.upper.trading.presentation.features.trade.markets

import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class MarketsViewModel @Inject constructor() :
    BaseViewModel<MarketsState, Nothing, Nothing>(MarketsState()) {

    override fun onIntent(intent: Nothing) = Unit
}
