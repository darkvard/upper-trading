package com.upper.trading.presentation.features.kyc.document.camera.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.bounceClick
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.features.kyc.document.camera.DocumentScanSide
import com.upper.trading.presentation.features.kyc.document.camera.KycDocumentCameraState
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep
import com.upper.trading.presentation.theme.AppColor
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Full-bleed live camera overlay with rectangular ID cutout, glowing corner brackets,
 * Front/Back progress chips, temporary green confirmation pill on front capture,
 * Gallery/Shutter/Flash controls, and tap-to-focus.
 */
@Composable
fun DocumentCameraOverlaySection(
    state: KycDocumentCameraState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onShutterClick: () -> Unit,
    onToggleFlashClick: () -> Unit,
    cameraPreviewContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    isCameraReady: Boolean = true,
    onTapToFocus: (Offset) -> Unit = {}
) {
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var frameBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    var tapOffset by remember { mutableStateOf<Offset?>(null) }
    var tapSequence by remember { mutableLongStateOf(0L) }

    val showFrontSavedBanner = rememberFrontSavedBanner(
        isFrontCompleted = state.requiresBackSide && state.activeSide == DocumentScanSide.BACK
    )
    val frameAccentColor by animateColorAsState(
        targetValue = when {
            !isCameraReady -> Color.White.copy(alpha = 0.7f)
            showFrontSavedBanner -> AppColor.success
            else -> AppColor.primarySurface
        },
        animationSpec = tween(durationMillis = 240),
        label = "document_frame_accent"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
            .pointerInput(onTapToFocus) {
                detectTapGestures { offset ->
                    tapSequence += 1L
                    tapOffset = offset
                    onTapToFocus(offset)
                }
            }
    ) {
        cameraPreviewContent(Modifier.fillMaxSize())

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(color = AppColor.cameraScrim)

            val rawBounds = frameBoundsInRoot ?: return@Canvas
            val localBounds = rawBounds.translate(-rootOrigin)
            val cornerRadiusPx = 16.dp.toPx()

            drawRoundRect(
                color = Color.Black,
                topLeft = localBounds.topLeft,
                size = localBounds.size,
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                blendMode = BlendMode.Clear
            )

            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = localBounds.topLeft,
                size = localBounds.size,
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                style = Stroke(width = 1.dp.toPx())
            )

            drawCornerBrackets(
                bounds = localBounds,
                accentColor = frameAccentColor,
                armLengthPx = 28.dp.toPx(),
                cornerRadiusPx = cornerRadiusPx,
                strokeWidthPx = 3.5.dp.toPx()
            )
        }

        tapOffset?.let { activeTap ->
            DocumentTapFocusIndicator(
                offset = activeTap,
                tapId = tapSequence,
                onDismiss = { tapOffset = null }
            )
        }

        ProgressBarActionLayout(
            progressBarState = StandaloneKycFlowStep.DOCUMENT_CAMERA.toProgressBarState(),
            onBackClick = onBackClick,
            onCloseClick = onCloseClick,
            containerColor = Color.Transparent,
            actionIconTint = Color.White,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(0.55f))

                DocumentSideChipsRow(
                    requiresBackSide = state.requiresBackSide,
                    activeSide = state.activeSide
                )
                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .aspectRatio(state.frameAspectRatio)
                        .onGloballyPositioned { frameBoundsInRoot = it.boundsInRoot() },
                    contentAlignment = Alignment.Center
                ) {
                    if (!isCameraReady) {
                        Surface(
                            color = AppColor.cameraChipSurface,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    color = AppColor.primarySurface,
                                    strokeWidth = 3.dp
                                )
                                Text(
                                    text = stringResource(R.string.kyc_document_camera_initializing),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                // Confirmation / Guidance pill placed cleanly 24.dp below the card frame.
                Surface(
                    color = if (showFrontSavedBanner) {
                        AppColor.cameraSuccessBannerSurface
                    } else {
                        AppColor.cameraBannerSurface
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        width = if (showFrontSavedBanner) 1.5.dp else 1.dp,
                        color = if (showFrontSavedBanner) {
                            AppColor.success
                        } else {
                            AppColor.primarySurface.copy(alpha = 0.6f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showFrontSavedBanner) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = AppColor.success,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(color = AppColor.primarySurface, shape = CircleShape)
                            )
                        }
                        Text(
                            text = stringResource(
                                when {
                                    showFrontSavedBanner -> R.string.kyc_document_status_front_saved
                                    !state.requiresBackSide -> R.string.kyc_document_status_align_passport
                                    state.activeSide == DocumentScanSide.FRONT -> R.string.kyc_document_status_align_front
                                    else -> R.string.kyc_document_status_align_back
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (showFrontSavedBanner) FontWeight.Medium else FontWeight.Normal,
                            color = Color.White
                        )
                    }
                }

                if (state.requiresBackSide) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (state.activeSide == DocumentScanSide.FRONT) 20.dp else 6.dp)
                                .background(
                                    color = if (state.activeSide == DocumentScanSide.FRONT) {
                                        AppColor.primarySurface
                                    } else {
                                        AppColor.success
                                    },
                                    shape = CircleShape
                                )
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (state.activeSide == DocumentScanSide.BACK) 20.dp else 6.dp)
                                .background(
                                    color = if (state.activeSide == DocumentScanSide.BACK) {
                                        AppColor.primarySurface
                                    } else {
                                        Color.White.copy(alpha = 0.30f)
                                    },
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp, vertical = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CameraActionItem(
                        icon = Icons.Outlined.PhotoLibrary,
                        label = stringResource(R.string.kyc_document_gallery),
                        tint = Color.White,
                        onClick = onGalleryClick
                    )

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .bounceClick(
                                scaleDown = 0.85f,
                                onCLick = {
                                    if (!state.isCapturing) {
                                        onShutterClick()
                                    }
                                }
                            )
                            .border(
                                width = 3.dp,
                                color = if (isCameraReady) AppColor.primarySurface else Color.White.copy(alpha = 0.7f),
                                shape = CircleShape
                            )
                            .padding(6.dp)
                            .background(color = Color.White, shape = CircleShape)
                    )

                    CameraActionItem(
                        icon = if (state.isFlashOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        label = stringResource(
                            if (state.isFlashOn) {
                                R.string.kyc_document_flash_on
                            } else {
                                R.string.kyc_document_flash_off
                            }
                        ),
                        tint = if (state.isFlashOn) AppColor.warning else Color.White,
                        onClick = onToggleFlashClick
                    )
                }
            }
        }
    }
}

/**
 * Shows a temporary green confirmation state right below the frame whenever the camera advances
 * from Front to Back, then reverts to the standard purple alignment hint after 1.8 seconds.
 */
@Composable
private fun rememberFrontSavedBanner(isFrontCompleted: Boolean): Boolean {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(isFrontCompleted) {
        if (isFrontCompleted) {
            visible = true
            delay(FRONT_SAVED_BANNER_MS)
            visible = false
        } else {
            visible = false
        }
    }
    return visible
}

@Composable
private fun DocumentSideChipsRow(
    requiresBackSide: Boolean,
    activeSide: DocumentScanSide
) {
    if (!requiresBackSide) {
        DocumentSideChip(
            stepNumber = 1,
            label = stringResource(R.string.kyc_document_side_photo_page),
            isCompleted = false,
            isSelected = true
        )
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DocumentSideChip(
                stepNumber = 1,
                label = stringResource(R.string.kyc_document_preview_tab_front),
                isCompleted = activeSide == DocumentScanSide.BACK,
                isSelected = activeSide == DocumentScanSide.FRONT
            )
            DocumentSideChip(
                stepNumber = 2,
                label = stringResource(R.string.kyc_document_preview_tab_back),
                isCompleted = false,
                isSelected = activeSide == DocumentScanSide.BACK
            )
        }
    }
}

@Composable
private fun DocumentSideChip(
    stepNumber: Int,
    label: String,
    isCompleted: Boolean,
    isSelected: Boolean
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isCompleted -> AppColor.success.copy(alpha = 0.22f)
            isSelected -> AppColor.primarySurface.copy(alpha = 0.28f)
            else -> Color.White.copy(alpha = 0.10f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "side_chip_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isCompleted -> AppColor.success
            isSelected -> AppColor.primarySurface
            else -> Color.White.copy(alpha = 0.28f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "side_chip_border"
    )

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            width = if (isSelected || isCompleted) 1.5.dp else 1.dp,
            color = borderColor
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(
                        color = when {
                            isCompleted -> AppColor.success
                            isSelected -> AppColor.primarySurface
                            else -> Color.White.copy(alpha = 0.22f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                } else {
                    Text(
                        text = stepNumber.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 0.8.sp,
                color = if (isSelected || isCompleted) Color.White else Color.White.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun CameraActionItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .bounceClick(scaleDown = 0.90f, throttleTimeMs = 250L, onCLick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Normal,
            color = Color.White.copy(alpha = 0.68f)
        )
    }
}

@Composable
private fun DocumentTapFocusIndicator(
    offset: Offset,
    tapId: Long,
    onDismiss: () -> Unit
) {
    val density = LocalDensity.current
    val ringSize = 64.dp
    val ringPx = with(density) { ringSize.toPx() }
    var visible by remember(tapId) { mutableStateOf(true) }

    LaunchedEffect(tapId) {
        visible = true
        delay(800L)
        visible = false
        onDismiss()
    }

    if (visible) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (offset.x - ringPx / 2f).roundToInt(),
                        y = (offset.y - ringPx / 2f).roundToInt()
                    )
                }
                .size(ringSize)
                .alpha(0.85f)
                .border(width = 1.5.dp, color = Color.White, shape = CircleShape)
        )
    }
}

private fun DrawScope.drawCornerBrackets(
    bounds: Rect,
    accentColor: Color,
    armLengthPx: Float,
    cornerRadiusPx: Float,
    strokeWidthPx: Float
) {
    val left = bounds.left
    val top = bounds.top
    val right = bounds.right
    val bottom = bounds.bottom
    val r = cornerRadiusPx

    val path = Path().apply {
        moveTo(left, top + armLengthPx)
        lineTo(left, top + r)
        quadraticTo(left, top, left + r, top)
        lineTo(left + armLengthPx, top)

        moveTo(right - armLengthPx, top)
        lineTo(right - r, top)
        quadraticTo(right, top, right, top + r)
        lineTo(right, top + armLengthPx)

        moveTo(right, bottom - armLengthPx)
        lineTo(right, bottom - r)
        quadraticTo(right, bottom, right - r, bottom)
        lineTo(right - armLengthPx, bottom)

        moveTo(left + armLengthPx, bottom)
        lineTo(left + r, bottom)
        quadraticTo(left, bottom, left, bottom - r)
        lineTo(left, bottom - armLengthPx)
    }

    drawPath(
        path = path,
        color = accentColor,
        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
    )
}

private const val FRONT_SAVED_BANNER_MS = 1800L

@ThemePreviews
@Composable
private fun PreviewDocumentCameraOverlaySection_Front() {
    TradingPreview {
        DocumentCameraOverlaySection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                activeSide = DocumentScanSide.FRONT,
                isCheckingCache = false
            ),
            onBackClick = {},
            onCloseClick = {},
            onGalleryClick = {},
            onShutterClick = {},
            onToggleFlashClick = {},
            cameraPreviewContent = {
                Box(
                    modifier = it.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                AppColor.cameraPreviewFallbackTop,
                                AppColor.cameraPreviewFallbackBottom
                            )
                        )
                    )
                )
            }
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewDocumentCameraOverlaySection_Back() {
    TradingPreview {
        DocumentCameraOverlaySection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                activeSide = DocumentScanSide.BACK,
                frontBytes = byteArrayOf(1),
                isCheckingCache = false
            ),
            onBackClick = {},
            onCloseClick = {},
            onGalleryClick = {},
            onShutterClick = {},
            onToggleFlashClick = {},
            cameraPreviewContent = {
                Box(
                    modifier = it.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                AppColor.cameraPreviewFallbackTop,
                                AppColor.cameraPreviewFallbackBottom
                            )
                        )
                    )
                )
            }
        )
    }
}
