package com.upper.trading.presentation.features.main.screen

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelTest {

    @Test
    fun startsOnTradeMarkets() {
        val viewModel = MainViewModel(SavedStateHandle())

        assertEquals(MainModule.Trade, viewModel.state.value.selectedModule)
        assertEquals(TradeTab.Markets, viewModel.state.value.selectedTradeTab)
        assertFalse(viewModel.state.value.isDrawerOpen)
    }

    @Test
    fun retainsTheBottomSelectionOfEachModule() {
        val viewModel = MainViewModel(SavedStateHandle())

        viewModel.onIntent(MainIntent.TradeBottomTabClick(TradeTab.Services))
        viewModel.onIntent(MainIntent.ModuleTabClick(MainModule.Wallet))
        viewModel.onIntent(MainIntent.WalletBottomTabClick(WalletTab.Story))
        viewModel.onIntent(MainIntent.ModuleTabClick(MainModule.Analytics))
        viewModel.onIntent(MainIntent.AnalyticsBottomTabClick(AnalyticsTab.Calendar))

        viewModel.onIntent(MainIntent.ModuleTabClick(MainModule.Trade))
        assertEquals(TradeTab.Services, viewModel.state.value.selectedTradeTab)
        viewModel.onIntent(MainIntent.ModuleTabClick(MainModule.Wallet))
        assertEquals(WalletTab.Story, viewModel.state.value.selectedWalletTab)
        viewModel.onIntent(MainIntent.ModuleTabClick(MainModule.Analytics))
        assertEquals(AnalyticsTab.Calendar, viewModel.state.value.selectedAnalyticsTab)
    }

    @Test
    fun switchingModuleAndSelectingABottomTabUpdateOnlyTheirOwnFields() {
        val viewModel = MainViewModel(SavedStateHandle())
        val initial = viewModel.state.value

        viewModel.onIntent(MainIntent.ModuleTabClick(MainModule.Wallet))
        val walletSelected = viewModel.state.value

        assertEquals(initial.copy(selectedModule = MainModule.Wallet), walletSelected)

        viewModel.onIntent(MainIntent.WalletBottomTabClick(WalletTab.Story))
        assertEquals(walletSelected.copy(selectedWalletTab = WalletTab.Story), viewModel.state.value)
    }

    @Test
    fun ignoresBottomClicksFromAnInactiveModule() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = MainViewModel(savedStateHandle)

        viewModel.onIntent(MainIntent.WalletBottomTabClick(WalletTab.Story))

        assertEquals(TradeTab.Markets, viewModel.state.value.selectedTradeTab)
        assertEquals(WalletTab.Home, viewModel.state.value.selectedWalletTab)
        assertTrue(savedStateHandle.keys().isEmpty())
    }

    @Test
    fun menuOpensAndForegroundOrBackClosesTheDrawer() {
        val viewModel = MainViewModel(SavedStateHandle())

        viewModel.onIntent(MainIntent.MenuClick)
        assertTrue(viewModel.state.value.isDrawerOpen)
        viewModel.onIntent(MainIntent.ForegroundClick)
        assertFalse(viewModel.state.value.isDrawerOpen)

        viewModel.onIntent(MainIntent.MenuClick)
        viewModel.onIntent(MainIntent.BackClick)
        viewModel.onIntent(MainIntent.BackClick)
        assertFalse(viewModel.state.value.isDrawerOpen)
    }

    @Test
    fun restoresSelectionsAndStartsWithDrawerClosed() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = MainViewModel(savedStateHandle)
        viewModel.onIntent(MainIntent.TradeBottomTabClick(TradeTab.Services))
        viewModel.onIntent(MainIntent.ModuleTabClick(MainModule.Wallet))
        viewModel.onIntent(MainIntent.WalletBottomTabClick(WalletTab.Exchange))
        viewModel.onIntent(MainIntent.MenuClick)

        val savedValues = savedStateHandle.keys().associateWith { savedStateHandle.get<String>(it) }
        val restoredState = MainViewModel(SavedStateHandle(savedValues)).state.value

        assertEquals(MainModule.Wallet, restoredState.selectedModule)
        assertEquals(WalletTab.Exchange, restoredState.selectedWalletTab)
        assertEquals(TradeTab.Services, restoredState.selectedTradeTab)
        assertFalse(restoredState.isDrawerOpen)
    }

    @Test
    fun fallsBackWhenASavedSelectionHasTheWrongModule() {
        val savedStateHandle = SavedStateHandle(
            mapOf("selectedModule" to "removed-module", "tradeDestination" to WalletTab.Story.name)
        )

        assertEquals(MainState(), MainViewModel(savedStateHandle).state.value)
    }
}
