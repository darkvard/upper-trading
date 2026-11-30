package com.upper.trading.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.core.utils.findActivity
import com.upper.trading.presentation.components.layout.FlowProgressState
import com.upper.trading.presentation.components.layout.LocalFlowProgress
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.navigation.graph.authGraph
import com.upper.trading.presentation.navigation.graph.cardGraph
import com.upper.trading.presentation.navigation.graph.homeGraph
import com.upper.trading.presentation.navigation.graph.kycGraph
import com.upper.trading.presentation.navigation.graph.onboardingGraph
import com.upper.trading.presentation.navigation.graph.profileGraph
import com.upper.trading.presentation.navigation.graph.securityGraph
import com.upper.trading.presentation.navigation.graph.splashGraph

const val NAV_METADATA_PROGRESS_STEP = "is_progress_step"
const val NAV_METADATA_SETUP_HUB = "is_setup_hub"
internal const val NAV_METADATA_SPLASH = "is_splash"
internal val SplashMetadata = mapOf(NAV_METADATA_SPLASH to true)

internal fun Map<String, Any?>.isProgressStep(): Boolean =
    this[NAV_METADATA_PROGRESS_STEP] == true

internal fun Map<String, Any?>.isSetupHub(): Boolean =
    this[NAV_METADATA_SETUP_HUB] == true

internal fun Map<String, Any?>.isSplash(): Boolean =
    this[NAV_METADATA_SPLASH] == true

inline fun <reified K : AppNavKey> EntryProviderScope<AppNavKey>.stepEntry(
    noinline content: @Composable (K) -> Unit
) {
    entry<K>(
        metadata = mapOf(NAV_METADATA_PROGRESS_STEP to true),
        content = content
    )
}

inline fun <reified K : AppNavKey> EntryProviderScope<AppNavKey>.setupHubEntry(
    noinline content: @Composable (K) -> Unit
) {
    entry<K>(
        metadata = mapOf(
            NAV_METADATA_PROGRESS_STEP to true,
            NAV_METADATA_SETUP_HUB to true
        ),
        content = content
    )
}

@Composable
fun AppNavDisplay(
    navigator: Navigator<AppNavKey> = rememberAppNavigator(startDestination = SplashNavKey)
) {
    val flowProgress = remember { FlowProgressState() }
    val context = LocalContext.current
    val snackbar = LocalAppState.current.snackbar
    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    // Intercept back when at root screen (Double-back to exit)
    BackHandler(enabled = navigator.backStack.size <= 1) {
        val now = System.currentTimeMillis()
        if (now - lastBackPressTime < 2000L) {
            context.findActivity()?.finish()
        } else {
            lastBackPressTime = now
            snackbar.showInfo(
                title = UiText.StringResource(R.string.msg_press_back_again_to_exit),
                icon = Icons.AutoMirrored.Rounded.ExitToApp
            )
        }
    }

    CompositionLocalProvider(LocalFlowProgress provides flowProgress) {
        NavDisplay(
            backStack = navigator.backStack,
            onBack = { navigator.pop() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            transitionSpec = {
                val isFromSplash = initialState.metadata.isSplash()
                val isFromSetupHubToSubStep =
                    initialState.metadata.isSetupHub() && targetState.metadata.isProgressStep()
                val isStepTransition =
                    initialState.metadata.isProgressStep() &&
                        targetState.metadata.isProgressStep()

                when {
                    isFromSetupHubToSubStep -> {
                        ContentTransform(
                            targetContentEnter = slideInHorizontally(tween(320)) { it },
                            initialContentExit = fadeOut(tween(320), targetAlpha = 0.92f),
                            targetContentZIndex = 1f
                        )
                    }
                    isFromSplash || isStepTransition -> {
                        ContentTransform(
                            targetContentEnter = EnterTransition.None,
                            initialContentExit = ExitTransition.None
                        )
                    }
                    else -> {
                        ContentTransform(
                            targetContentEnter = fadeIn(tween(300)),
                            initialContentExit = fadeOut(tween(300))
                        )
                    }
                }
            },
            popTransitionSpec = {
                val isBackFromSubStepToSetupHub =
                    initialState.metadata.isProgressStep() && targetState.metadata.isSetupHub()
                val isStepTransition =
                    initialState.metadata.isProgressStep() &&
                        targetState.metadata.isProgressStep()

                when {
                    isBackFromSubStepToSetupHub -> {
                        ContentTransform(
                            targetContentEnter = fadeIn(tween(320), initialAlpha = 0.92f),
                            initialContentExit = slideOutHorizontally(tween(320)) { it },
                            targetContentZIndex = -1f
                        )
                    }
                    isStepTransition -> {
                        ContentTransform(
                            targetContentEnter = EnterTransition.None,
                            initialContentExit = ExitTransition.None
                        )
                    }
                    else -> {
                        ContentTransform(
                            targetContentEnter = fadeIn(tween(300)),
                            initialContentExit = fadeOut(tween(300))
                        )
                    }
                }
            },
            entryProvider = entryProvider {
                splashGraph(navigator)
                onboardingGraph(navigator)
                authGraph(navigator)
                homeGraph(navigator)
                profileGraph(navigator)
                securityGraph(navigator)
                kycGraph(navigator)
                cardGraph(navigator)
            }
        )
    }
}

