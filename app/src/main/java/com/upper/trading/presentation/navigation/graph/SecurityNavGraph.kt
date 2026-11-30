package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.security.passcode.CreatePasscodeRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.KycNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.SecurityNavKey
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.securityGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<SecurityNavKey.CreatePasscode> { entry ->
        CreatePasscodeRoute(
            isStandalone = entry.isStandalone,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = {
                if (entry.isStandalone) {
                    navigator.pop()
                } else {
                    navigator.push(KycNavKey.Selfie(isStandalone = false))
                }
            }
        )
    }
}
