package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.kyc.document.DocumentScanScreen
import com.upper.trading.presentation.features.kyc.processing.KycProcessingRoute
import com.upper.trading.presentation.features.kyc.selfie.SelfieScreen
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.CardNavKey
import com.upper.trading.presentation.navigation.KycNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep
import com.upper.trading.presentation.navigation.closeStepToHubOrHome
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.kycGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<KycNavKey.Selfie> { entry ->
        SelfieScreen(
            progressBarState = StandaloneKycFlowStep.SELFIE.toProgressBarState(),
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = { navigator.push(KycNavKey.DocumentScan(isStandalone = entry.isStandalone)) }
        )
    }
    stepEntry<KycNavKey.DocumentScan> { entry ->
        DocumentScanScreen(
            progressBarState = StandaloneKycFlowStep.DOCUMENT.toProgressBarState(),
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = { navigator.push(KycNavKey.Processing(isStandalone = entry.isStandalone)) }
        )
    }
    stepEntry<KycNavKey.Processing> { entry ->
        KycProcessingRoute(
            progressBarState = StandaloneKycFlowStep.PROCESSING.toProgressBarState(),
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = {
                if (entry.isStandalone) {
                    navigator.closeStepToHubOrHome(isStandalone = true)
                } else {
                    navigator.push(CardNavKey.AddCard(isStandalone = false))
                }
            }
        )
    }
}
