package com.upper.trading.presentation.features.main.screen

import androidx.lifecycle.SavedStateHandle
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class MainViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle
) : BaseViewModel<MainState, MainIntent, Nothing>(savedStateHandle.restoreMainState()) {

    override fun onIntent(intent: MainIntent) {
        when (intent) {
            is MainIntent.ModuleTabClick -> {
                setState { copy(selectedModule = intent.module) }
                savedStateHandle[SelectedModuleKey] = intent.module.name
            }

            is MainIntent.TradeBottomTabClick -> {
                if (currentState.selectedModule != MainModule.Trade) return
                setState { copy(selectedTradeTab = intent.tab) }
                savedStateHandle[TradeTabKey] = intent.tab.name
            }

            is MainIntent.WalletBottomTabClick -> {
                if (currentState.selectedModule != MainModule.Wallet) return
                setState { copy(selectedWalletTab = intent.tab) }
                savedStateHandle[WalletTabKey] = intent.tab.name
            }

            is MainIntent.AnalyticsBottomTabClick -> {
                if (currentState.selectedModule != MainModule.Analytics) return
                setState { copy(selectedAnalyticsTab = intent.tab) }
                savedStateHandle[AnalyticsTabKey] = intent.tab.name
            }

            MainIntent.MenuClick -> setState { copy(isDrawerOpen = true) }
            MainIntent.ForegroundClick, MainIntent.BackClick -> setState { copy(isDrawerOpen = false) }
        }
    }
}

private const val SelectedModuleKey = "selectedModule"
private const val TradeTabKey = "tradeDestination"
private const val WalletTabKey = "walletDestination"
private const val AnalyticsTabKey = "analyticsDestination"

private fun SavedStateHandle.restoreMainState(): MainState =
    MainState(
        selectedModule = restoreSelection(SelectedModuleKey, MainModule.Trade),
        selectedTradeTab = restoreSelection(TradeTabKey, TradeTab.Markets),
        selectedWalletTab = restoreSelection(WalletTabKey, WalletTab.Home),
        selectedAnalyticsTab = restoreSelection(AnalyticsTabKey, AnalyticsTab.Home)
    )

private inline fun <reified T : Enum<T>> SavedStateHandle.restoreSelection(key: String, default: T): T {
    val savedName = get<String>(key)
    return enumValues<T>().firstOrNull { it.name == savedName } ?: default
}
