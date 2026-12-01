package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.security.passcode.CreatePasscodeRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.KycNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.SecurityNavKey
import com.upper.trading.presentation.navigation.closeStepToHubOrHome
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.securityGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<SecurityNavKey.CreatePasscode> { entry ->
        CreatePasscodeRoute(
            isStandalone = entry.isStandalone,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = {
                if (entry.isStandalone) {
                    navigator.closeStepToHubOrHome(isStandalone = true)
                } else {
                    navigator.push(KycNavKey.FaceDetector(isStandalone = false))
                }
            }
        )
    }
}
