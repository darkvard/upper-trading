package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.card.add.AddCardRoute
import com.upper.trading.presentation.features.card.list.ListCardRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.CardNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.closeStepToHubOrHome
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.cardGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<CardNavKey.AddCard> { entry ->
        AddCardRoute(
            isStandalone = entry.isStandalone,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNavigateToOtp = { otpKey ->
                navigator.push(otpKey)
            }
        )
    }
    stepEntry<CardNavKey.List> { entry ->
        ListCardRoute(
            addedCardId = entry.addedCardId,
            onCloseClick = {
                navigator.closeStepToHubOrHome(entry.isStandalone)
            },
            onAddCardClick = {
                navigator.push(CardNavKey.AddCard(isStandalone = entry.isStandalone))
            }
        )
    }
}
