package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.account.AccountAddressScreen
import com.upper.trading.presentation.features.account.AccountCountryScreen
import com.upper.trading.presentation.features.account.AccountPersonalScreen
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.KycNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.OnboardingSetupFlowStep
import com.upper.trading.presentation.navigation.ProfileNavKey
import com.upper.trading.presentation.navigation.StandaloneAccountSetupFlowStep
import com.upper.trading.presentation.navigation.stepEntry


fun EntryProviderScope<AppNavKey>.profileGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<ProfileNavKey.AccountSetup> { entry ->
        val progress = if (entry.isStandalone) {
            StandaloneAccountSetupFlowStep.PERSONAL_INFO.toProgressBarState()
        } else {
            OnboardingSetupFlowStep.ACCOUNT_PERSONAL.toProgressBarState()
        }
        AccountPersonalScreen(
            progressBarState = progress,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = { navigator.push(ProfileNavKey.AccountAddress(isStandalone = entry.isStandalone)) }
        )
    }
    stepEntry<ProfileNavKey.AccountAddress> { entry ->
        val progress = if (entry.isStandalone) {
            StandaloneAccountSetupFlowStep.HOME_ADDRESS.toProgressBarState()
        } else {
            OnboardingSetupFlowStep.ACCOUNT_ADDRESS.toProgressBarState()
        }
        AccountAddressScreen(
            progressBarState = progress,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = { navigator.push(ProfileNavKey.AccountCountry(isStandalone = entry.isStandalone)) }
        )
    }
    stepEntry<ProfileNavKey.AccountCountry> { entry ->
        val progress = if (entry.isStandalone) {
            StandaloneAccountSetupFlowStep.COUNTRY.toProgressBarState()
        } else {
            OnboardingSetupFlowStep.ACCOUNT_COUNTRY.toProgressBarState()
        }
        AccountCountryScreen(
            progressBarState = progress,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = {
                if (entry.isStandalone) {
                    navigator.replaceAll(MainNavKey.Trade)
                } else {
                    navigator.push(KycNavKey.Selfie(isStandalone = false))
                }
            }
        )
    }
}

