package com.upper.trading.presentation.features.kyc.selfie.camera.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.features.kyc.selfie.camera.FaceGuideStatus
import com.upper.trading.presentation.features.kyc.selfie.camera.FaceLivenessStep
import com.upper.trading.presentation.features.kyc.selfie.camera.KycSelfieCameraState
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep
import com.upper.trading.presentation.theme.AppColor
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Immutable
private data class FocusTapIndicator(
    val offset: Offset,
    val id: Long
)

/**
 * Full-bleed live camera overlay with centered circular liveness progress ring,
 * directional pose guidance badge, step dots, transparent step progress header,
 * and tap-to-focus visual feedback.
 */
@Composable
fun LiveCameraOverlaySection(
    state: KycSelfieCameraState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    cameraPreviewContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    isCameraReady: Boolean = true,
    onTapToFocus: (Offset) -> Unit = {}
) {
    val animatedProgress by animateFloatAsState(
        targetValue = state.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "liveness_circle_progress"
    )
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var circleBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    var focusTap by remember { mutableStateOf<FocusTapIndicator?>(null) }
    var tapSequence by remember { mutableLongStateOf(0L) }

    val ringColor = if (!isCameraReady) {
        AppColor.primarySurface
    } else {
        resolveLivenessRingColor(
            progress = state.progress,
            guideStatus = state.guideStatus
        )
    }
    val trackColor = if (!isCameraReady) {
        Color.White.copy(alpha = 0.28f)
    } else {
        resolveLivenessTrackColor(guideStatus = state.guideStatus)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                rootOrigin = coordinates.positionInRoot()
            }
            .pointerInput(onTapToFocus) {
                detectTapGestures { tapOffset ->
                    tapSequence += 1L
                    focusTap = FocusTapIndicator(offset = tapOffset, id = tapSequence)
                    onTapToFocus(tapOffset)
                }
            }
    ) {
        val circleDiameter = (maxWidth * 0.74f).coerceAtMost(300.dp)

        cameraPreviewContent(Modifier.fillMaxSize())

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.48f))

            val rawBounds = circleBoundsInRoot ?: return@Canvas
            val localBounds = rawBounds.translate(-rootOrigin)
            val radius = localBounds.minDimension / 2f
            val center = Offset(x = size.width / 2f, y = localBounds.center.y)
            val strokePx = 6.dp.toPx()

            drawCircle(
                color = Color.Black,
                radius = radius,
                center = center,
                blendMode = BlendMode.Clear
            )

            drawCircle(
                color = trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = strokePx)
            )

            if (animatedProgress > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        focusTap?.let { activeTap ->
            FocusIndicatorRing(
                tap = activeTap,
                onFinished = {
                    if (focusTap?.id == activeTap.id) {
                        focusTap = null
                    }
                }
            )
        }

        ProgressBarActionLayout(
            progressBarState = StandaloneKycFlowStep.SELFIE_CAMERA.toProgressBarState(),
            onBackClick = onBackClick,
            onCloseClick = onCloseClick,
            containerColor = Color.Transparent,
            actionIconTint = Color.White,
            modifier = Modifier.navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.kyc_liveness_check_label),
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.5.sp,
                    color = Color.White.copy(alpha = 0.90f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(circleDiameter)
                        .onGloballyPositioned { coordinates ->
                            circleBoundsInRoot = coordinates.boundsInRoot()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (!isCameraReady) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                LivenessInstructionBadge(
                    guideStatus = state.guideStatus,
                    isCameraReady = isCameraReady,
                    accentColor = ringColor
                )
                Spacer(modifier = Modifier.height(14.dp))

                LivenessStepDots(
                    currentStep = state.currentStep,
                    isComplete = state.progress >= 0.99f
                )
                Spacer(modifier = Modifier.weight(1f))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = AppColor.warning,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.kyc_selfie_lighting_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FocusIndicatorRing(
    tap: FocusTapIndicator,
    onFinished: () -> Unit
) {
    val ringSizeDp = 56.dp
    val halfSizePx = with(LocalDensity.current) { (ringSizeDp / 2).toPx() }
    val scale = remember(tap.id) { Animatable(1.3f) }
    val alpha = remember(tap.id) { Animatable(1f) }

    LaunchedEffect(tap.id) {
        scale.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        delay(420L)
        alpha.animateTo(0f, tween(durationMillis = 220))
        onFinished()
    }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (tap.offset.x - halfSizePx).roundToInt(),
                    y = (tap.offset.y - halfSizePx).roundToInt()
                )
            }
            .size(ringSizeDp)
            .scale(scale.value)
            .alpha(alpha.value)
            .border(width = 1.5.dp, color = Color.White.copy(alpha = 0.9f), shape = CircleShape)
    )
}

@Composable
private fun LivenessInstructionBadge(
    guideStatus: FaceGuideStatus,
    isCameraReady: Boolean,
    accentColor: Color
) {
    val icon = if (!isCameraReady) {
        Icons.Rounded.Videocam
    } else {
        when (guideStatus) {
            FaceGuideStatus.TURN_LEFT -> Icons.AutoMirrored.Rounded.KeyboardArrowLeft
            FaceGuideStatus.TURN_RIGHT -> Icons.AutoMirrored.Rounded.KeyboardArrowRight
            FaceGuideStatus.LOOK_UP -> Icons.Rounded.KeyboardArrowUp
            FaceGuideStatus.LOOK_DOWN -> Icons.Rounded.KeyboardArrowDown
            FaceGuideStatus.NO_FACE,
            FaceGuideStatus.MULTIPLE_FACES,
            FaceGuideStatus.MOVE_CLOSER,
            FaceGuideStatus.MOVE_FARTHER -> Icons.Rounded.WarningAmber
            FaceGuideStatus.HOLD_STILL,
            FaceGuideStatus.CAPTURING -> Icons.Rounded.Check
            FaceGuideStatus.CENTER_FACE,
            FaceGuideStatus.LOOK_STRAIGHT -> Icons.Rounded.Face
        }
    }
    val messageRes = if (!isCameraReady) {
        R.string.kyc_camera_starting
    } else {
        guideStatus.messageRes
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xCC1D2939),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.titleSmall,
                color = Color.White
            )
        }
    }
}

@Composable
private fun LivenessStepDots(
    currentStep: FaceLivenessStep,
    isComplete: Boolean
) {
    val steps = FaceLivenessStep.entries
    val currentIndex = steps.indexOf(currentStep)

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, _ ->
            val isPassed = isComplete || index < currentIndex
            val isCurrent = !isComplete && index == currentIndex
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(if (isCurrent) 20.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isPassed -> AppColor.success
                            isCurrent -> AppColor.primarySurface
                            else -> Color.White.copy(alpha = 0.30f)
                        }
                    )
            )
        }
    }
}

private fun resolveLivenessRingColor(
    progress: Float,
    guideStatus: FaceGuideStatus
): Color = when {
    progress >= 0.99f || guideStatus == FaceGuideStatus.CAPTURING -> AppColor.success
    guideStatus == FaceGuideStatus.NO_FACE ||
        guideStatus == FaceGuideStatus.MULTIPLE_FACES -> AppColor.error
    guideStatus == FaceGuideStatus.CENTER_FACE ||
        guideStatus == FaceGuideStatus.MOVE_CLOSER ||
        guideStatus == FaceGuideStatus.MOVE_FARTHER ||
        guideStatus == FaceGuideStatus.LOOK_STRAIGHT -> AppColor.warning
    else -> AppColor.primarySurface
}

private fun resolveLivenessTrackColor(
    guideStatus: FaceGuideStatus
): Color = when (guideStatus) {
    FaceGuideStatus.NO_FACE,
    FaceGuideStatus.MULTIPLE_FACES -> AppColor.error.copy(alpha = 0.78f)
    FaceGuideStatus.CENTER_FACE,
    FaceGuideStatus.MOVE_CLOSER,
    FaceGuideStatus.MOVE_FARTHER,
    FaceGuideStatus.LOOK_STRAIGHT -> AppColor.warning.copy(alpha = 0.78f)
    else -> Color.White.copy(alpha = 0.28f)
}

@ThemePreviews
@Composable
private fun PreviewLiveCameraOverlaySection() {
    TradingPreview {
        LiveCameraOverlaySection(
            state = KycSelfieCameraState(
                currentStep = FaceLivenessStep.TURN_LEFT,
                guideStatus = FaceGuideStatus.TURN_LEFT,
                progress = 0.25f
            ),
            onBackClick = {},
            onCloseClick = {},
            cameraPreviewContent = { modifier ->
                Box(
                    modifier = modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF2D3342), Color(0xFF1A1E28))
                        )
                    )
                )
            }
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewLiveCameraOverlaySection_Loading() {
    TradingPreview {
        LiveCameraOverlaySection(
            state = KycSelfieCameraState(),
            onBackClick = {},
            onCloseClick = {},
            isCameraReady = false,
            cameraPreviewContent = { modifier ->
                Box(
                    modifier = modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF2D3342), Color(0xFF1A1E28))
                        )
                    )
                )
            }
        )
    }
}
