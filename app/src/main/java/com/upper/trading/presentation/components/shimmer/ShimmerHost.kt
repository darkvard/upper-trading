package com.upper.trading.presentation.components.shimmer

import android.animation.ValueAnimator
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.upper.trading.R
import com.upper.trading.presentation.theme.LocalIsDarkTheme

private val LocalSharedShimmer = staticCompositionLocalOf<SharedShimmer?> { null }

internal class SharedShimmer(
    val progress: State<Float>?,
    val baseColor: Color,
    val highlightColor: Color
)

/**
 * Supplies the region's shared shimmer and a modifier that announces its loading state.
 * Keep [enabled] false when the region is visible but its content is ready.
 */
@Composable
internal fun LoadingContent(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable (SharedShimmer, Modifier) -> Unit
) {
    ShimmerHost(enabled = enabled) { shimmer ->
        if (enabled) {
            val loadingLabel = stringResource(R.string.main_loading)
            content(shimmer, modifier.semantics { stateDescription = loadingLabel })
        } else {
            content(shimmer, modifier)
        }
    }
}

/** Provides one animation to a loading region and reuses it in nested loading components. */
@Composable
private fun ShimmerHost(
    enabled: Boolean = true,
    content: @Composable (SharedShimmer) -> Unit
) {
    val parentShimmer = LocalSharedShimmer.current
    if (parentShimmer != null) {
        content(parentShimmer)
        return
    }

    val colors = MaterialTheme.colorScheme
    val animationAllowed = enabled && if (LocalInspectionMode.current) {
        true
    } else {
        val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
        lifecycleState.isAtLeast(Lifecycle.State.STARTED) && ValueAnimator.areAnimatorsEnabled()
    }
    val progress = if (animationAllowed) {
        rememberInfiniteTransition(label = "shared_shimmer").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shared_shimmer_progress"
        )
    } else {
        null
    }
    val darkTheme = LocalIsDarkTheme.current
    val backdrop = if (darkTheme) colors.background else colors.surface
    val baseColor = colors.onSurface.copy(alpha = if (darkTheme) 0.055f else 0.06f)
        .compositeOver(backdrop)
    val highlightColor = colors.onSurface.copy(alpha = if (darkTheme) 0.09f else 0.02f)
        .compositeOver(backdrop)
    val shimmer = remember(progress, baseColor, highlightColor) {
        SharedShimmer(progress, baseColor, highlightColor)
    }
    CompositionLocalProvider(LocalSharedShimmer provides shimmer) {
        content(shimmer)
    }
}
