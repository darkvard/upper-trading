package com.upper.trading.presentation.features.main.screen

import androidx.annotation.StringRes
import com.upper.trading.R
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

internal enum class MainModule { Trade, Wallet, Analytics }

internal enum class TradeTab(@param:StringRes @get:StringRes val label: Int) {
    Markets(R.string.main_markets),
    Services(R.string.main_services)
}

internal enum class WalletTab(@param:StringRes @get:StringRes val label: Int) {
    Home(R.string.main_home),
    Confirmation(R.string.main_confirmation),
    Exchange(R.string.main_exchange),
    Story(R.string.main_story)
}

internal enum class AnalyticsTab(@param:StringRes @get:StringRes val label: Int) {
    Home(R.string.main_home),
    Calendar(R.string.main_calendar),
    Tools(R.string.main_tools),
    Learning(R.string.main_learning)
}

internal data class MainState(
    val selectedModule: MainModule = MainModule.Trade,
    val selectedTradeTab: TradeTab = TradeTab.Markets,
    val selectedWalletTab: WalletTab = WalletTab.Home,
    val selectedAnalyticsTab: AnalyticsTab = AnalyticsTab.Home,
    val isDrawerOpen: Boolean = false
) : UiState

internal sealed interface MainIntent : UiIntent {
    data class ModuleTabClick(val module: MainModule) : MainIntent
    data class TradeBottomTabClick(val tab: TradeTab) : MainIntent
    data class WalletBottomTabClick(val tab: WalletTab) : MainIntent
    data class AnalyticsBottomTabClick(val tab: AnalyticsTab) : MainIntent
    data object MenuClick : MainIntent
    data object ForegroundClick : MainIntent
    data object BackClick : MainIntent
}
