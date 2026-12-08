package com.upper.trading.presentation.features.main.screen.components.drawer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.theme.purple7
import com.upper.trading.presentation.theme.purple8
import com.upper.trading.presentation.theme.purple85
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val RevealWidthFraction = 0.68f
internal val mainDrawerBackground = Brush.linearGradient(
    0f to purple7,
    0.55f to purple8,
    1f to purple85
)

private val revealSpec = tween<Float>(durationMillis = 380, easing = FastOutSlowInEasing)

internal class DrawerMotion(
    val foregroundProgress: State<Float>,
    val entranceProgress: State<Float>,
    blocksForeground: State<Boolean>,
    drawerIsInteractive: State<Boolean>
) {
    val blocksForeground by blocksForeground
    val drawerIsInteractive by drawerIsInteractive
}

/** Keeps reveal and entrance positions continuous across interruptions. */
@Composable
internal fun rememberDrawerMotion(open: Boolean): DrawerMotion {
    val foreground = remember { Animatable(if (open) 1f else 0f) }
    val entrance = remember { Animatable(if (open) 1f else 0f) }
    val targetOpen = rememberUpdatedState(open)

    LaunchedEffect(open) {
        if (open) {
            coroutineScope {
                launch { foreground.animateTo(1f, revealSpec) }
                launch { entrance.animateTo(1f, revealSpec) }
            }
        } else {
            foreground.animateTo(0f, revealSpec)
            entrance.snapTo(0f)
        }
    }

    return remember {
        DrawerMotion(
            foregroundProgress = foreground.asState(),
            entranceProgress = entrance.asState(),
            blocksForeground = derivedStateOf { targetOpen.value || foreground.value > 0f },
            drawerIsInteractive = derivedStateOf {
                targetOpen.value && foreground.value == 1f && entrance.value == 1f
            }
        )
    }
}

/** Places the drawer behind a single transformed foreground surface. */
@Composable
internal fun RevealNavigationDrawer(
    motion: DrawerMotion,
    menuFocus: FocusRequester,
    drawerFocus: FocusRequester,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    drawer: @Composable () -> Unit,
    foreground: @Composable () -> Unit
) {
    val focusManager = LocalFocusManager.current

    LaunchedEffect(motion.blocksForeground, motion.drawerIsInteractive) {
        when {
            motion.drawerIsInteractive -> drawerFocus.requestFocus()
            motion.blocksForeground -> focusManager.clearFocus(force = true)
        }
    }
    RestoreMenuFocus(motion.blocksForeground, menuFocus)

    BoxWithConstraints(
        modifier = modifier
            .clipToBounds()
            .background(mainDrawerBackground)
    ) {
        if (motion.blocksForeground) {
            Box(
                modifier = Modifier
                    .width(maxWidth * RevealWidthFraction)
                    .fillMaxHeight()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Bottom + WindowInsetsSides.Left
                        )
                    )
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .revealDrawerContent(motion.entranceProgress)
                        .drawerInteractionGate(motion.drawerIsInteractive)
                ) {
                    drawer()
                }
                if (!motion.drawerIsInteractive) {
                    Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures {} })
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .revealForeground(motion.foregroundProgress)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(Modifier.fillMaxSize().drawerInteractionGate(!motion.blocksForeground)) {
                foreground()
            }
            if (motion.blocksForeground) {
                val closeLabel = stringResource(R.string.main_close_menu)
                Box(
                    Modifier
                        .matchParentSize()
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            role = Role.Button,
                            onClick = onClose
                        )
                        .semantics { contentDescription = closeLabel }
                )
            }
        }
    }
}

@Composable
private fun RestoreMenuFocus(blocked: Boolean, menuFocus: FocusRequester) {
    val opened = remember { mutableStateOf(false) }
    LaunchedEffect(blocked) {
        if (blocked) {
            opened.value = true
        } else if (opened.value) {
            menuFocus.requestFocus()
        }
    }
}

private fun Modifier.drawerInteractionGate(enabled: Boolean): Modifier =
    if (enabled) {
        this
    } else {
        clearAndSetSemantics { hideFromAccessibility() }
            .focusProperties {
                canFocus = false
                onEnter = { cancelFocusChange() }
            }
            .focusGroup()
    }

private fun Modifier.revealForeground(progress: State<Float>): Modifier = graphicsLayer {
    val fraction = progress.value
    val scale = 1f - 0.12f * fraction
    translationX = size.width * RevealWidthFraction * fraction
    scaleX = scale
    scaleY = scale
    transformOrigin = TransformOrigin(0f, 0.5f)
    shape = RoundedCornerShape((24f * fraction).dp)
    clip = true
    shadowElevation = (16f * fraction).dp.toPx()
}

private fun Modifier.revealDrawerContent(progress: State<Float>): Modifier = graphicsLayer {
    val fraction = progress.value
    val scale = 0.98f + 0.02f * fraction
    translationY = 12.dp.toPx() * (1f - fraction)
    scaleX = scale
    scaleY = scale
    alpha = 0.25f + 0.75f * fraction
    transformOrigin = TransformOrigin(0f, 1f)
}

@ThemePreviews
@Composable
private fun PreviewRevealNavigationDrawer() {
    TradingPreview {
        val drawerFocus = remember { FocusRequester() }
        RevealNavigationDrawer(
            motion = rememberDrawerMotion(open = true),
            menuFocus = remember { FocusRequester() },
            drawerFocus = drawerFocus,
            onClose = {},
            modifier = Modifier.fillMaxSize(),
            drawer = { MainDrawerContent(drawerFocus, preview = true) },
            foreground = {}
        )
    }
}
