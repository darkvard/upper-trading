package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.splash.SplashRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.OnboardingNavKey
import com.upper.trading.presentation.navigation.ProfileNavKey
import com.upper.trading.presentation.navigation.SecurityNavKey
import com.upper.trading.presentation.navigation.SplashMetadata
import com.upper.trading.presentation.navigation.SplashNavKey

fun EntryProviderScope<AppNavKey>.splashGraph(navigator: Navigator<AppNavKey>) {
    entry<SplashNavKey>(metadata = SplashMetadata) {
        SplashRoute(
            onNavigateOnboardingTheme = {
                // todo test ui
//                navigator.replace(SecurityNavKey.CreatePasscode())
                navigator.replace(OnboardingNavKey.Theme)
            },
            onNavigateMainTrade = {
                navigator.replace(MainNavKey.Trade)
            }
        )
    }
}