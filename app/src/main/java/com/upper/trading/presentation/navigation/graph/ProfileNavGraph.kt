package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.account.address.AccountAddressRoute
import com.upper.trading.presentation.features.account.personal.AccountPersonalRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.ProfileNavKey
import com.upper.trading.presentation.navigation.SecurityNavKey
import com.upper.trading.presentation.navigation.stepEntry

fun EntryProviderScope<AppNavKey>.profileGraph(navigator: Navigator<AppNavKey>) {
    stepEntry<ProfileNavKey.AccountSetup> { entry ->
        AccountPersonalRoute(
            isStandalone = entry.isStandalone,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = {
                navigator.push(ProfileNavKey.AccountAddress(isStandalone = entry.isStandalone))
            }
        )
    }
    stepEntry<ProfileNavKey.AccountAddress> { entry ->
        AccountAddressRoute(
            isStandalone = entry.isStandalone,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = {
                if (entry.isStandalone) {
                    navigator.replaceAll(MainNavKey.Trade)
                } else {
                    navigator.push(SecurityNavKey.CreatePasscode(isStandalone = false))
                }
            }
        )
    }
}
