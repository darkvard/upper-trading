package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.card.AddCardScreen
import com.upper.trading.presentation.features.card.CardVerifyScreen
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.CardNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.OnboardingSetupFlowStep
import com.upper.trading.presentation.navigation.StandaloneCardFlowStep
import com.upper.trading.presentation.navigation.stepEntry


fun EntryProviderScope<AppNavKey>.cardGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<CardNavKey.AddCard> { entry ->
        val progress = if (entry.isStandalone) {
            StandaloneCardFlowStep.CARD_INFO.toProgressBarState()
        } else {
            OnboardingSetupFlowStep.CARD_INFO.toProgressBarState()
        }
        AddCardScreen(
            progressBarState = progress,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = { navigator.push(CardNavKey.Verify(isStandalone = entry.isStandalone)) }
        )
    }
    stepEntry<CardNavKey.Verify> { entry ->
        val progress = if (entry.isStandalone) {
            StandaloneCardFlowStep.CARD_VERIFY.toProgressBarState()
        } else {
            OnboardingSetupFlowStep.CARD_VERIFY.toProgressBarState()
        }
        CardVerifyScreen(
            progressBarState = progress,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onCompleteClick = { navigator.replaceAll(MainNavKey.Trade) }
        )
    }
}
