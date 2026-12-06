package com.upper.trading.presentation.features.kyc.document.camera.components

import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upper.trading.R
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.features.kyc.document.camera.DocumentCardScanStatus
import com.upper.trading.presentation.features.kyc.document.camera.KycDocumentCameraState
import com.upper.trading.presentation.theme.AppColor
import com.upper.trading.presentation.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay

@Stable
private data class ProcessingAutoAdvanceState(
    val secondsLeft: Int,
    val isPaused: Boolean
)

/**
 * Manages touch-aware auto-advance countdown after OCR verification completes:
 * counts down 5s automatically, hides the timer while the user touches or scrolls the screen,
 * and restarts the 5s countdown once interaction stops.
 */
@Composable
private fun rememberProcessingAutoAdvanceState(
    isComplete: Boolean,
    isUserInteracting: Boolean,
    onAutoAdvance: () -> Unit
): ProcessingAutoAdvanceState {
    val isInspection = LocalInspectionMode.current
    val latestOnAdvance by rememberUpdatedState(onAutoAdvance)
    var secondsLeft by remember(isComplete) { mutableIntStateOf(AUTO_ADVANCE_SECONDS) }

    LaunchedEffect(isComplete, isUserInteracting) {
        if (!isComplete || isInspection) return@LaunchedEffect

        if (isUserInteracting) {
            secondsLeft = AUTO_ADVANCE_SECONDS
            return@LaunchedEffect
        }

        for (sec in AUTO_ADVANCE_SECONDS downTo 1) {
            secondsLeft = sec
            delay(1_000L)
        }
        latestOnAdvance()
    }

    return ProcessingAutoAdvanceState(
        secondsLeft = if (isInspection) AUTO_ADVANCE_SECONDS else secondsLeft,
        isPaused = isComplete && isUserInteracting
    )
}

/**
 * Displays sequential vertical OCR + portrait verification over captured Front/Back ID cards
 * (or single Passport card) with ping-pong purple dim laser sweep, continuous progress bar,
 * scrollable validation checklist, and touch-pausable countdown before advancing to Preview.
 */
@Composable
fun DocumentProcessingSection(
    state: KycDocumentCameraState,
    onAdvanceToPreviewClick: () -> Unit,
    onRetakeFailedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var isPointerPressed by remember { mutableStateOf(false) }
    val isUserInteracting = isPointerPressed || listState.isScrollInProgress

    val countdownState = rememberProcessingAutoAdvanceState(
        isComplete = state.isProcessingComplete,
        isUserInteracting = isUserInteracting,
        onAutoAdvance = onAdvanceToPreviewClick
    )

    val animatedProgress by animateFloatAsState(
        targetValue = state.processingProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "processing_overall_progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            // Observe touch press/release passively (PointerEventPass.Initial) without blocking LazyColumn scrolling.
            .pointerInput(state.isProcessingComplete) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        isPointerPressed = event.changes.any { it.pressed }
                    }
                }
            }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(
                    listState.scrollIndicatorState?.let { indicatorState ->
                        Modifier.nonInteractiveScrollbar(
                            state = indicatorState,
                            orientation = Orientation.Vertical,
                            thumbMaxLengthFraction = 0.30f
                        )
                    } ?: Modifier
                ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "processing_header") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.kyc_document_processing_label),
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.kyc_document_processing_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.kyc_document_processing_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "processing_front_card") {
                DocumentProcessingCard(
                    sideLabel = stringResource(
                        if (state.requiresBackSide) {
                            R.string.kyc_document_side_front
                        } else {
                            R.string.kyc_document_side_photo_page
                        }
                    ),
                    documentType = state.documentType,
                    isBackSide = false,
                    status = state.frontScanStatus,
                    imageBytes = state.frontBytes,
                    aspectRatio = if (state.requiresBackSide) 1.78f else 1.42f
                )
            }

            if (state.requiresBackSide) {
                item(key = "processing_back_card") {
                    DocumentProcessingCard(
                        sideLabel = stringResource(R.string.kyc_document_side_back),
                        documentType = state.documentType,
                        isBackSide = true,
                        status = state.backScanStatus,
                        imageBytes = state.backBytes,
                        aspectRatio = 1.78f
                    )
                }
            }

            item(key = "processing_progress") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.kyc_document_processing_overall),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${(animatedProgress * 100f).toInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = if (state.hasProcessingFailure) {
                            state.processingError?.asString()
                                ?: stringResource(R.string.kyc_document_processing_step_failed)
                        } else {
                            stringResource(
                                when {
                                    state.isProcessingComplete -> R.string.kyc_document_processing_step_done
                                    !state.requiresBackSide -> R.string.kyc_document_processing_step_passport
                                    state.backScanStatus == DocumentCardScanStatus.SCANNING ->
                                        R.string.kyc_document_processing_step_back
                                    else -> R.string.kyc_document_processing_step_front
                                }
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.hasProcessingFailure) {
                            AppColor.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = if (state.hasProcessingFailure) {
                            AppColor.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        gapSize = 0.dp,
                        strokeCap = StrokeCap.Round,
                        drawStopIndicator = {}
                    )
                }
            }

            item(key = "processing_checklist") {
                ProcessingChecklistCard(
                    requiresBackSide = state.requiresBackSide,
                    activeCheckIndex = state.processingActiveCheckIndex,
                    isComplete = state.isProcessingComplete,
                    hasFailure = state.hasProcessingFailure
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.hasProcessingFailure) {
                AppPrimaryButton(
                    text = stringResource(R.string.kyc_document_processing_retake),
                    onClick = onRetakeFailedClick,
                    color = AppColor.error,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
            } else if (state.isProcessingComplete) {
                AppPrimaryButton(
                    text = if (countdownState.isPaused) {
                        stringResource(R.string.kyc_document_processing_continue)
                    } else {
                        stringResource(
                            R.string.kyc_document_processing_continue_countdown,
                            countdownState.secondsLeft
                        )
                    },
                    onClick = onAdvanceToPreviewClick,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.kyc_document_processing_encrypted),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun DocumentProcessingCard(
    sideLabel: String,
    documentType: KycIdDocumentType,
    isBackSide: Boolean,
    status: DocumentCardScanStatus,
    imageBytes: ByteArray?,
    aspectRatio: Float,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val decodedBitmap = remember(imageBytes) {
        imageBytes?.takeIf { it.size > 16 }?.let { bytes ->
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }
    }
    val borderColor by animateColorAsState(
        targetValue = when (status) {
            DocumentCardScanStatus.SCANNING -> MaterialTheme.colorScheme.primary
            DocumentCardScanStatus.VERIFIED -> AppColor.success
            DocumentCardScanStatus.FAILED -> AppColor.error
            DocumentCardScanStatus.QUEUED -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        },
        animationSpec = tween(durationMillis = 250),
        label = "processing_card_border"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (status == DocumentCardScanStatus.QUEUED) 0.58f else 1f,
        animationSpec = tween(durationMillis = 250),
        label = "processing_card_alpha"
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = sideLabel,
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 1.2.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .alpha(contentAlpha)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    color = if (isDark) Color(0xFF171C28) else Color(0xFFF3F5FA)
                )
                .border(
                    width = if (status == DocumentCardScanStatus.SCANNING ||
                        status == DocumentCardScanStatus.FAILED
                    ) {
                        1.5.dp
                    } else {
                        1.dp
                    },
                    color = borderColor,
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            if (decodedBitmap != null) {
                Image(
                    bitmap = decodedBitmap,
                    contentDescription = sideLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Color.Black.copy(
                                alpha = when (status) {
                                    DocumentCardScanStatus.VERIFIED -> 0.16f
                                    DocumentCardScanStatus.FAILED -> 0.35f
                                    DocumentCardScanStatus.SCANNING,
                                    DocumentCardScanStatus.QUEUED -> 0.45f
                                }
                            )
                        )
                )
            } else {
                DocumentWireframePlaceholder(
                    documentType = documentType,
                    isBackSide = isBackSide,
                    isDark = isDark
                )
            }

            if (status == DocumentCardScanStatus.SCANNING) {
                ScanBeamOverlay(modifier = Modifier.fillMaxSize())
            }

            Surface(
                color = when (status) {
                    DocumentCardScanStatus.SCANNING -> MaterialTheme.colorScheme.primary
                    DocumentCardScanStatus.VERIFIED -> AppColor.success
                    DocumentCardScanStatus.FAILED -> AppColor.error
                    DocumentCardScanStatus.QUEUED -> if (isDark) {
                        Color(0xCC242A38)
                    } else {
                        Color(0xFFE2E6F0)
                    }
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (status == DocumentCardScanStatus.VERIFIED) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    } else if (status == DocumentCardScanStatus.FAILED) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = stringResource(
                            when (status) {
                                DocumentCardScanStatus.SCANNING -> R.string.kyc_document_processing_status_scanning
                                DocumentCardScanStatus.VERIFIED -> R.string.kyc_document_processing_status_verified
                                DocumentCardScanStatus.FAILED -> R.string.kyc_document_processing_status_failed
                                DocumentCardScanStatus.QUEUED -> R.string.kyc_document_processing_status_queued
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (status == DocumentCardScanStatus.QUEUED && !isDark) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            Color.White
                        }
                    )
                }
            }
        }
    }
}

/**
 * Draws the vertical purple laser line trailing a soft translucent purple dim region to the left.
 * On forward sweep (0 -> 1) the purple dim covers left-to-right; on reverse (1 -> 0) it recedes away.
 */
@Composable
private fun ScanBeamOverlay(modifier: Modifier = Modifier) {
    val isInspection = LocalInspectionMode.current
    val infiniteTransition = rememberInfiniteTransition(label = "document_scan_beam")
    val animatedBeam by infiniteTransition.animateFloat(
        initialValue = 0.02f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beam_progress"
    )
    val beamProgress = if (isInspection) 0.38f else animatedBeam

    Canvas(modifier = modifier) {
        val beamX = (size.width * beamProgress).coerceIn(0f, size.width)
        val trailGlowWidth = 22.dp.toPx()

        if (beamX > 0f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        AppColor.primarySurface.copy(alpha = 0.14f),
                        AppColor.primarySurface.copy(alpha = 0.34f)
                    ),
                    startX = 0f,
                    endX = beamX
                ),
                topLeft = Offset.Zero,
                size = Size(width = beamX, height = size.height)
            )
        }

        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    AppColor.primarySurface.copy(alpha = 0.34f),
                    Color.Transparent
                ),
                startX = beamX,
                endX = beamX + trailGlowWidth
            ),
            topLeft = Offset(x = beamX, y = 0f),
            size = Size(width = trailGlowWidth, height = size.height)
        )

        drawLine(
            color = Color(0xFF9175FF),
            start = Offset(x = beamX, y = 0f),
            end = Offset(x = beamX, y = size.height),
            strokeWidth = 2.5.dp.toPx()
        )
    }
}

@Composable
private fun DocumentWireframePlaceholder(
    documentType: KycIdDocumentType,
    isBackSide: Boolean,
    isDark: Boolean
) {
    val lineColor = if (isDark) Color(0xFF31394D) else Color(0xFFD0D6E4)
    val badgeBg = if (isDark) Color(0xFF252C3D) else Color(0xFFE0E5F0)

    if (isBackSide) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(lineColor.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(8.dp)
                        .background(lineColor, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(8.dp)
                        .background(lineColor, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(8.dp)
                        .background(lineColor, CircleShape)
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(badgeBg, CircleShape)
                )
                Text(
                    text = documentType.name.replace('_', ' '),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 76.dp)
                        .background(badgeBg, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = lineColor,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(8.dp)
                            .background(lineColor, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(8.dp)
                            .background(lineColor, CircleShape)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(8.dp)
                                .background(lineColor, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(8.dp)
                                .background(lineColor, CircleShape)
                        )
                    }
                }
            }

            if (documentType == KycIdDocumentType.PASSPORT) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(6.dp)
                            .background(lineColor.copy(alpha = 0.7f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .height(6.dp)
                            .background(lineColor.copy(alpha = 0.7f), CircleShape)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun ProcessingChecklistCard(
    requiresBackSide: Boolean,
    activeCheckIndex: Int,
    isComplete: Boolean,
    hasFailure: Boolean
) {
    val steps = remember(requiresBackSide) {
        if (requiresBackSide) {
            listOf(
                R.string.kyc_document_check_front_portrait,
                R.string.kyc_document_check_back_details,
                R.string.kyc_document_check_type_match
            )
        } else {
            listOf(
                R.string.kyc_document_check_passport_portrait,
                R.string.kyc_document_check_passport_mrz,
                R.string.kyc_document_check_type_match
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            steps.forEachIndexed { index, labelRes ->
                val isDone = isComplete || (!hasFailure && index < activeCheckIndex)
                val isRunning = !isComplete && !hasFailure && index == activeCheckIndex
                val isStepFailed = hasFailure && index == activeCheckIndex

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isDone -> {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = AppColor.success,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            isStepFailed -> {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = AppColor.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            isRunning -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 2.dp
                                )
                            }

                            else -> {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .border(
                                            width = 1.2.dp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isRunning || isDone) FontWeight.Medium else FontWeight.Normal,
                        color = when {
                            isDone -> AppColor.success
                            isStepFailed -> AppColor.error
                            isRunning -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

private const val AUTO_ADVANCE_SECONDS = 5

@ThemePreviews
@Composable
private fun PreviewDocumentProcessing_NationalIdFrontScanning() {
    TradingPreview {
        DocumentProcessingSection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                frontScanStatus = DocumentCardScanStatus.SCANNING,
                backScanStatus = DocumentCardScanStatus.QUEUED,
                processingProgress = 0.35f,
                processingActiveCheckIndex = 0,
                isCheckingCache = false
            ),
            onAdvanceToPreviewClick = {},
            onRetakeFailedClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewDocumentProcessing_NationalIdBackScanning() {
    TradingPreview {
        DocumentProcessingSection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                frontScanStatus = DocumentCardScanStatus.VERIFIED,
                backScanStatus = DocumentCardScanStatus.SCANNING,
                processingProgress = 0.65f,
                processingActiveCheckIndex = 1,
                isCheckingCache = false
            ),
            onAdvanceToPreviewClick = {},
            onRetakeFailedClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewDocumentProcessing_PassportSingleSide() {
    TradingPreview {
        DocumentProcessingSection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.PASSPORT,
                frontScanStatus = DocumentCardScanStatus.SCANNING,
                processingProgress = 0.65f,
                processingActiveCheckIndex = 1,
                isCheckingCache = false
            ),
            onAdvanceToPreviewClick = {},
            onRetakeFailedClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewDocumentProcessing_Completed() {
    TradingPreview {
        DocumentProcessingSection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                frontScanStatus = DocumentCardScanStatus.VERIFIED,
                backScanStatus = DocumentCardScanStatus.VERIFIED,
                processingProgress = 1f,
                processingActiveCheckIndex = 3,
                isCheckingCache = false
            ),
            onAdvanceToPreviewClick = {},
            onRetakeFailedClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewDocumentProcessing_Failed() {
    TradingPreview {
        DocumentProcessingSection(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                frontScanStatus = DocumentCardScanStatus.VERIFIED,
                backScanStatus = DocumentCardScanStatus.FAILED,
                processingProgress = 0.65f,
                processingActiveCheckIndex = 1,
                processingError = UiText.StringResource(R.string.kyc_document_error_duplicate_sides),
                isCheckingCache = false
            ),
            onAdvanceToPreviewClick = {},
            onRetakeFailedClick = {}
        )
    }
}
