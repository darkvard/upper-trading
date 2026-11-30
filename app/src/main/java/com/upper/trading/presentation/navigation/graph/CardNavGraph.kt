package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.card.AddCardScreen
import com.upper.trading.presentation.features.card.CardVerifyRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.CardNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.StandaloneCardFlowStep
import com.upper.trading.presentation.navigation.closeStepToHubOrHome
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.cardGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<CardNavKey.AddCard> { entry ->
        AddCardScreen(
            progressBarState = StandaloneCardFlowStep.CARD_INFO.toProgressBarState(),
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = { navigator.push(CardNavKey.Verify(isStandalone = entry.isStandalone)) }
        )
    }
    stepEntry<CardNavKey.Verify> { entry ->
        CardVerifyRoute(
            progressBarState = StandaloneCardFlowStep.CARD_VERIFY.toProgressBarState(),
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onCompleteClick = {
                navigator.closeStepToHubOrHome(entry.isStandalone)
            }
        )
    }
}
