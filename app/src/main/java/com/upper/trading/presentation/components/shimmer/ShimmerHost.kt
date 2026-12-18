package com.upper.trading.presentation.components.shimmer

import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.upper.trading.R
import com.upper.trading.presentation.theme.LocalIsDarkTheme

private val LocalSharedShimmer = staticCompositionLocalOf<SharedShimmer?> { null }

private class SharedShimmer(
    val progress: State<Float>?,
    val baseColor: Color,
    val highlightColor: Color
)

/** Supplies a shared shimmer and a modifier that announces the region's loading state. */
@Composable
internal fun LoadingContent(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable (Modifier) -> Unit,
) {
    val parentShimmer = LocalSharedShimmer.current
    val shimmer = parentShimmer ?: if (enabled) rememberSharedShimmer() else null
    val regionModifier = if (enabled && parentShimmer == null) {
        val loadingLabel = stringResource(R.string.main_loading)
        modifier.semantics { stateDescription = loadingLabel }
    } else {
        modifier
    }

    CompositionLocalProvider(LocalSharedShimmer provides shimmer) {
        content(regionModifier)
    }
}

/** Keeps one animation per host and renders a static fill when animation is unavailable. */
@Composable
private fun rememberSharedShimmer(): SharedShimmer {
    val colors = MaterialTheme.colorScheme
    val animationAllowed = if (LocalInspectionMode.current) {
        false
    } else {
        val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
        lifecycleState.isAtLeast(Lifecycle.State.STARTED) && rememberSystemAnimationsEnabled()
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
    return remember(progress, baseColor, highlightColor) {
        SharedShimmer(progress, baseColor, highlightColor)
    }
}

/** Tracks animator duration scale changes while the region is visible. */
@Composable
private fun rememberSystemAnimationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    val setting = Settings.Global.ANIMATOR_DURATION_SCALE
    val enabled = remember(resolver) { mutableStateOf(ValueAnimator.areAnimatorsEnabled()) }
    DisposableEffect(resolver) {
        fun updateScale() {
            enabled.value = Settings.Global.getFloat(resolver, setting, 1f) > 0f
        }
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = updateScale()
        }
        resolver.registerContentObserver(Settings.Global.getUriFor(setting), false, observer)
        updateScale()
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return enabled.value
}

/** Replaces content with a placeholder drawn by the surrounding loading host. */
@Composable
internal fun Shimmer(
    isLoading: Boolean,
    shape: Shape,
    placeholderModifier: Modifier,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.CenterStart,
    content: @Composable () -> Unit,
) {
    Box(modifier, contentAlignment = alignment) {
        if (isLoading) {
            val shimmer = LocalSharedShimmer.current
            if (shimmer == null) {
                Box(
                    placeholderModifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, shape)
                        .clearAndSetSemantics {},
                )
            } else {
                Box(placeholderModifier.sharedShimmer(shimmer, shape).clearAndSetSemantics {})
            }
        } else {
            content()
        }
    }
}

/** Draws one locally swept placeholder using the host clock and the current draw bounds. */
private fun Modifier.sharedShimmer(
    shimmer: SharedShimmer,
    shape: Shape
): Modifier = clip(shape).drawWithCache {
    val progress = shimmer.progress
    val width = size.width
    if (progress == null || width <= 0f) {
        return@drawWithCache onDrawBehind { drawRect(shimmer.baseColor) }
    }

    val bandWidth = width * 0.45f
    val brush = Brush.linearGradient(
        colors = listOf(shimmer.baseColor, shimmer.highlightColor, shimmer.baseColor),
        start = Offset.Zero,
        end = Offset(bandWidth, 0f)
    )
    onDrawBehind {
        val offset = (width + bandWidth) * progress.value - bandWidth
        // Move the cached shader with the canvas while keeping the drawn rect in its original bounds.
        translate(left = offset) {
            drawRect(brush = brush, topLeft = Offset(-offset, 0f), size = size)
        }
    }
}
