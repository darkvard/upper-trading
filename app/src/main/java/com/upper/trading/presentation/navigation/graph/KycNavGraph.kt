package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.kyc.document.DocumentScanScreen
import com.upper.trading.presentation.features.kyc.processing.KycProcessingScreen
import com.upper.trading.presentation.features.kyc.selfie.SelfieScreen
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.CardNavKey
import com.upper.trading.presentation.navigation.KycNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.OnboardingSetupFlowStep
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.kycGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<KycNavKey.Selfie> { entry ->
        val progress = if (entry.isStandalone) {
            StandaloneKycFlowStep.SELFIE.toProgressBarState()
        } else {
            OnboardingSetupFlowStep.KYC_SELFIE.toProgressBarState()
        }
        SelfieScreen(
            progressBarState = progress,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = { navigator.push(KycNavKey.DocumentScan(isStandalone = entry.isStandalone)) }
        )
    }
    stepEntry<KycNavKey.DocumentScan> { entry ->
        val progress = if (entry.isStandalone) {
            StandaloneKycFlowStep.DOCUMENT.toProgressBarState()
        } else {
            OnboardingSetupFlowStep.KYC_DOCUMENT.toProgressBarState()
        }
        DocumentScanScreen(
            progressBarState = progress,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = { navigator.push(KycNavKey.Processing(isStandalone = entry.isStandalone)) }
        )
    }
    stepEntry<KycNavKey.Processing> { entry ->
        val progress = if (entry.isStandalone) {
            StandaloneKycFlowStep.PROCESSING.toProgressBarState()
        } else {
            OnboardingSetupFlowStep.KYC_PROCESSING.toProgressBarState()
        }
        KycProcessingScreen(
            progressBarState = progress,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = {
                if (entry.isStandalone) {
                    navigator.replaceAll(MainNavKey.Trade)
                } else {
                    navigator.push(CardNavKey.AddCard(isStandalone = false))
                }
            }
        )
    }
}
