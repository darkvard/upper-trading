package com.upper.trading.presentation.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.metadata
import androidx.navigation3.ui.NavDisplay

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

internal inline fun <reified K : AppNavKey> EntryProviderScope<AppNavKey>.stepEntry(
    noinline content: @Composable (K) -> Unit
) {
    entry<K>(
        metadata = progressStepMetadata(isProgressStep = true),
        content = content
    )
}

internal inline fun <reified K : AppNavKey> EntryProviderScope<AppNavKey>.setupHubEntry(
    noinline content: @Composable (K) -> Unit
) {
    entry<K>(
        metadata = setupHubMetadata(),
        content = content
    )
}

internal fun progressStepMetadata(isProgressStep: Boolean): Map<String, Any> = mapOf(
    NAV_METADATA_PROGRESS_STEP to isProgressStep,
) + if (isProgressStep) NavDisplay.transitionSpec {
        when {
            initialState.metadata.isSetupHub() -> {
                slideInContentTransform(durationMillis = 320)
            }
            initialState.metadata.isProgressStep() -> {
                noAnimationContentTransform()
            }
            else -> {
                fadeContentTransform()
            }
        }
    } + NavDisplay.popTransitionSpec {
        when {
            targetState.metadata.isSetupHub() -> {
                slideOutContentTransform(durationMillis = 320)
            }
            targetState.metadata.isProgressStep() -> {
                noAnimationContentTransform()
            }
            else -> {
                fadeContentTransform()
            }
        }
    } + NavDisplay.predictivePopTransitionSpec { _ ->
        when {
            targetState.metadata.isSetupHub() -> {
                slideOutContentTransform(durationMillis = 320)
            }
            targetState.metadata.isProgressStep() -> {
                noAnimationContentTransform()
            }
            else -> {
                fadeContentTransform()
            }
        }
    } else {
        emptyMap()
    }

private fun setupHubMetadata(): Map<String, Any> = mapOf(
    NAV_METADATA_PROGRESS_STEP to true,
    NAV_METADATA_SETUP_HUB to true,
)

/** Registers a full-screen detail with matching forward, back, and predictive back motion. */
internal inline fun <reified K : AppNavKey> EntryProviderScope<AppNavKey>.detailEntry(
    noinline content: @Composable (K) -> Unit,
) {
    entry<K>(
        metadata = metadata {
            put(NavDisplay.TransitionKey) {
                slideInContentTransform(durationMillis = 320)
            }
            put(NavDisplay.PopTransitionKey) {
                slideOutContentTransform(durationMillis = 320)
            }
            put(NavDisplay.PredictivePopTransitionKey) { _ ->
                slideOutContentTransform(durationMillis = 320)
            }
        },
        content = content,
    )
}

/**
 * Closes a setup step: pops back to [ProfileNavKey.SetupHub] when launched standalone
 * from the hub, otherwise falls back to [MainNavKey.Shell].
 */
fun Navigator<AppNavKey>.closeStepToHubOrHome(isStandalone: Boolean) {
    if (!isStandalone || !popTo(ProfileNavKey.SetupHub)) {
        replaceAll(MainNavKey.Shell)
    }
}

internal fun slideInContentTransform(durationMillis: Int): ContentTransform = ContentTransform(
    targetContentEnter = slideInHorizontally(
        animationSpec = tween(durationMillis, easing = LinearOutSlowInEasing),
    ) { it },
    initialContentExit = fadeOut(
        animationSpec = tween(durationMillis, easing = FastOutLinearInEasing),
        targetAlpha = 0.92f,
    ),
    targetContentZIndex = 1f
)

internal fun slideOutContentTransform(durationMillis: Int): ContentTransform = ContentTransform(
    targetContentEnter = fadeIn(
        animationSpec = tween(durationMillis, easing = LinearOutSlowInEasing),
        initialAlpha = 0.92f,
    ),
    initialContentExit = slideOutHorizontally(
        animationSpec = tween(durationMillis, easing = FastOutLinearInEasing),
    ) { it },
    targetContentZIndex = -1f
)

internal fun noAnimationContentTransform(): ContentTransform = ContentTransform(
    targetContentEnter = EnterTransition.None,
    initialContentExit = ExitTransition.None
)

internal fun fadeContentTransform(): ContentTransform = ContentTransform(
    targetContentEnter = fadeIn(tween(300)),
    initialContentExit = fadeOut(tween(300))
)
