package com.upper.trading.presentation.features.wallet.home

import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class WalletHomeViewModel @Inject constructor() :
    BaseViewModel<WalletHomeState, Nothing, Nothing>(WalletHomeState()) {

    override fun onIntent(intent: Nothing) = Unit
}
