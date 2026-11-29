package com.upper.trading.presentation.navigation.graph

import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.onboarding.OnboardingIntroRoute
import com.upper.trading.presentation.features.onboarding.OnboardingRegistrationRoute
import com.upper.trading.presentation.features.onboarding.OnboardingThemeRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.OnboardingNavKey

fun EntryProviderScope<AppNavKey>.onboardingGraph(navigator: Navigator<AppNavKey>) {
    entry<OnboardingNavKey.Theme> {
        OnboardingThemeRoute(
            onNavigateToIntro = {
                navigator.push(OnboardingNavKey.Intro)
            },
            onNavigateToHomeTrade = {
                navigator.replaceAll(MainNavKey.Trade)
            }
        )
    }
    entry<OnboardingNavKey.Intro> {
        OnboardingIntroRoute(
            onNavigateToRegistration = {
                navigator.replaceAll(OnboardingNavKey.Registration)
            },
            onNavigateToHomeTrade = {
                navigator.replaceAll(MainNavKey.Trade)
            }
        )
    }
    entry<OnboardingNavKey.Registration> {
        OnboardingRegistrationRoute(
            onNavigateToSignIn = {
                navigator.push(AuthNavKey.SignIn(isSignUp = false, showProgressBar = true))
            },
            onNavigateToSignUp = {
                navigator.push(AuthNavKey.SignIn(isSignUp = true, showProgressBar = true))
            },
            onNavigateToHomeTrade = {
                navigator.replaceAll(MainNavKey.Trade)
            }
        )
    }
}
