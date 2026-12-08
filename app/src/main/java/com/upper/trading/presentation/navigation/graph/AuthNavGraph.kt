package com.upper.trading.presentation.navigation.graph

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.navigation3.runtime.EntryProviderScope
import com.upper.trading.presentation.features.auth.otp.AuthOtpRoute
import com.upper.trading.presentation.features.auth.password.create.AuthCreateNewPasswordRoute
import com.upper.trading.presentation.features.auth.password.forgot.AuthForgotPasswordRoute
import com.upper.trading.presentation.features.auth.signin.AuthSignInRoute
import com.upper.trading.presentation.navigation.AppNavKey
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.CardNavKey
import com.upper.trading.presentation.navigation.MainNavKey
import com.upper.trading.presentation.navigation.NAV_METADATA_PROGRESS_STEP
import com.upper.trading.presentation.navigation.Navigator
import com.upper.trading.presentation.navigation.OtpFlowType
import com.upper.trading.presentation.navigation.ProfileNavKey
import com.upper.trading.presentation.navigation.SecurityNavKey
import com.upper.trading.presentation.navigation.closeStepToHubOrHome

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
                navigator.replaceAll(MainNavKey.Shell)
            },
            onNavigateForgotPassword = {
                navigator.push(AuthNavKey.ForgotPassword())
            },
            onNavigateCreatedSuccess = {
                navigator.replace(ProfileNavKey.SetupHub)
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
        metadata = { key -> mapOf(NAV_METADATA_PROGRESS_STEP to (key.flowType != OtpFlowType.SIGN_IN)) }
    ) { entry ->
        AuthOtpRoute(
            navKeyOtp = entry,
            onBackClick = { navigator.pop() },
            onCloseClick = {
                if (entry.flowType == OtpFlowType.ADD_CARD || entry.flowType == OtpFlowType.ACCOUNT_CONTACT) {
                    navigator.closeStepToHubOrHome(entry.isStandalone)
                } else {
                    navigator.replaceAll(MainNavKey.Shell)
                }
            },
            onNextClick = { actionToken ->
                when (entry.flowType) {
                    OtpFlowType.FORGOT_PASSWORD -> {
                        navigator.push(AuthNavKey.CreatePassword(actionToken = actionToken))
                    }
                    OtpFlowType.ONBOARDING -> {
                        navigator.replace(ProfileNavKey.SetupHub)
                    }
                    OtpFlowType.ACCOUNT_CONTACT -> {
                        if (entry.isStandalone) {
                            navigator.closeStepToHubOrHome(isStandalone = true)
                        } else {
                            navigator.push(SecurityNavKey.CreatePasscode(isStandalone = false))
                        }
                    }
                    OtpFlowType.SIGN_IN -> {
                        navigator.replaceAll(MainNavKey.Shell)
                    }
                    OtpFlowType.ADD_CARD -> {
                        // Pop OTP, AddCard, and any existing ListCard so backstack stays clean with a single ListCard
                        while (navigator.backStack.lastOrNull() is AuthNavKey.Otp ||
                            navigator.backStack.lastOrNull() is CardNavKey.AddCard ||
                            navigator.backStack.lastOrNull() is CardNavKey.List
                        ) {
                            if (!navigator.pop()) break
                        }
                        navigator.push(
                            CardNavKey.List(
                                isStandalone = entry.isStandalone,
                                addedCardId = actionToken
                            )
                        )
                    }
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
}
