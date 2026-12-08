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
            onNavigateToMainShell = {
                navigator.replaceAll(MainNavKey.Shell)
            }
        )
    }
    entry<OnboardingNavKey.Intro> {
        OnboardingIntroRoute(
            onNavigateToRegistration = {
                navigator.replaceAll(OnboardingNavKey.Registration)
            },
            onNavigateToMainShell = {
                navigator.replaceAll(MainNavKey.Shell)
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
            onNavigateToMainShell = {
                navigator.replaceAll(MainNavKey.Shell)
            }
        )
    }
}
