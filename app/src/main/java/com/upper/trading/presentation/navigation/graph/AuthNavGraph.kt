package com.upper.trading.presentation.navigation.graph

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.auth.otp.AuthOtpRoute
import com.upper.trading.presentation.features.auth.password.create.AuthCreateNewPasswordRoute
import com.upper.trading.presentation.features.auth.password.forgot.AuthForgotPasswordRoute
import com.upper.trading.presentation.features.auth.signin.AuthSignInRoute
import com.upper.trading.presentation.features.auth.welcome.AuthWelcomeRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.NAV_METADATA_PROGRESS_STEP
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.ProfileNavKey

fun EntryProviderScope<AppNavKey>.authGraph(navigator: Navigator<AppNavKey>) {
    entry<AuthNavKey.SignIn>(
        metadata = { key -> mapOf(NAV_METADATA_PROGRESS_STEP to key.isSkipTransitionAnimation) }
    ) { entry ->
        val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
        AuthSignInRoute(
            isSignUp = entry.isSignUp,
            showProgressBar = entry.showProgressBar,
            onNavigateBack = { backDispatcher?.onBackPressed() ?: navigator.pop() },
            onNavigateToOtp = { otpKey ->
                navigator.push(otpKey)
            },
            onNavigateHome = {
                navigator.replaceAll(MainNavKey.Trade)
            },
            onNavigateForgotPassword = {
                navigator.push(AuthNavKey.ForgotPassword())
            },
            onNavigateCreatedSuccess = {
                navigator.replace(AuthNavKey.Welcome)
            }
        )
    }

    entry<AuthNavKey.ForgotPassword>(
        metadata = { key -> mapOf(NAV_METADATA_PROGRESS_STEP to key.isSkipTransitionAnimation) }
    ) { key ->
        AuthForgotPasswordRoute(
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.pop() },
            onSignInClick = {
                if (key.isFromSignIn) {
                    navigator.pop()
                } else {
                    navigator.replace(AuthNavKey.SignIn())
                }
            },
            onNavigateOtp = { otpKey ->
                navigator.push(otpKey)
            }
        )
    }

    entry<AuthNavKey.Otp>(
        metadata = { key -> mapOf(NAV_METADATA_PROGRESS_STEP to (key.fromOnboarding || key.isForgotPassword)) }
    ) { entry ->
        AuthOtpRoute(
            navKeyOtp = entry,
            onBackClick = { navigator.pop() },
            onCloseClick = { navigator.replaceAll(MainNavKey.Trade) },
            onNextClick = { actionToken ->
                if (entry.isForgotPassword) {
                    navigator.push(AuthNavKey.CreatePassword(actionToken = actionToken))
                } else if (entry.fromOnboarding) {
                    navigator.replace(AuthNavKey.Welcome)
                } else {
                    navigator.replaceAll(MainNavKey.Trade)
                }
            }
        )
    }

    entry<AuthNavKey.CreatePassword>(
        metadata = { key -> mapOf(NAV_METADATA_PROGRESS_STEP to key.isSkipTransitionAnimation) }
    ) { key ->
        val onPopToOriginalScreen: () -> Unit = {
            repeat(3) {
                if (navigator.backStack.size > 1) {
                    navigator.backStack.removeAt(navigator.backStack.lastIndex)
                }
            }
        }
        AuthCreateNewPasswordRoute(
            actionToken = key.actionToken,
            onBackClick = onPopToOriginalScreen,
            onCloseClick = onPopToOriginalScreen,
            onNavigateNextScreen = onPopToOriginalScreen
        )
    }

    entry<AuthNavKey.Welcome> {
        AuthWelcomeRoute(
            onSkipClick = { navigator.replaceAll(MainNavKey.Trade) },
            onGetStartedClick = {
                navigator.push(ProfileNavKey.AccountSetup(isStandalone = false))
            }
        )
    }
}
