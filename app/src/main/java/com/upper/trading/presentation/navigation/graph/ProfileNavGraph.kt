package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.account.address.AccountAddressRoute
import com.upper.trading.presentation.features.account.contact.AccountContactRoute
import com.upper.trading.presentation.features.account.hub.AccountSetupHubRoute
import com.upper.trading.presentation.features.account.personal.AccountPersonalRoute
import com.upper.trading.presentation.features.account.welcome.AccountWelcomeRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.CardNavKey
import com.upper.trading.presentation.navigation.KycNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.ProfileNavKey
import com.upper.trading.presentation.navigation.SecurityNavKey
import com.upper.trading.presentation.navigation.closeStepToHubOrHome
import com.upper.trading.presentation.navigation.setupHubEntry
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.profileGraph(navigator: Navigator<AppNavKey>) {
    setupHubEntry<ProfileNavKey.SetupHub> {
        AccountSetupHubRoute(
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Shell) },
            onNavigateToProfile = {
                navigator.push(ProfileNavKey.AccountSetup(isStandalone = true))
            },
            onNavigateToPasscode = {
                navigator.push(SecurityNavKey.CreatePasscode(isStandalone = true))
            },
            onNavigateToKyc = { hasSavedSelfie ->
                if (hasSavedSelfie) {
                    navigator.push(KycNavKey.SelfieCamera(isStandalone = true))
                } else {
                    navigator.push(KycNavKey.FaceDetector(isStandalone = true))
                }
            },
            onNavigateToCard = { hasLinkedCard ->
                if (hasLinkedCard) {
                    navigator.push(CardNavKey.List(isStandalone = true))
                } else {
                    navigator.push(CardNavKey.AddCard(isStandalone = true))
                }
            },
            onContinueToWelcome = {
                navigator.replace(ProfileNavKey.Welcome)
            }
        )
    }

    entry<ProfileNavKey.Welcome> {
        AccountWelcomeRoute(
            onSkipClick = { navigator.replaceAll(MainNavKey.Shell) },
            onGetStartedClick = { navigator.replaceAll(MainNavKey.Shell) }
        )
    }

    stepEntry<ProfileNavKey.AccountSetup> { entry ->
        AccountPersonalRoute(
            isStandalone = entry.isStandalone,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = {
                navigator.push(ProfileNavKey.AccountAddress(isStandalone = entry.isStandalone))
            }
        )
    }

    stepEntry<ProfileNavKey.AccountAddress> { entry ->
        AccountAddressRoute(
            isStandalone = entry.isStandalone,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNextClick = {
                navigator.push(ProfileNavKey.AccountContact(isStandalone = entry.isStandalone))
            }
        )
    }

    stepEntry<ProfileNavKey.AccountContact> { entry ->
        AccountContactRoute(
            isStandalone = entry.isStandalone,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.closeStepToHubOrHome(entry.isStandalone) },
            onNavigateToOtp = { otpKey -> navigator.push(otpKey) },
            onNextClick = {
                if (entry.isStandalone) {
                    navigator.closeStepToHubOrHome(isStandalone = true)
                } else {
                    navigator.push(SecurityNavKey.CreatePasscode(isStandalone = false))
                }
            }
        )
    }
}
