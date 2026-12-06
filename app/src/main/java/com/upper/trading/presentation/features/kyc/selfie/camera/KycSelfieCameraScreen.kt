package com.upper.trading.presentation.features.kyc.selfie.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.kyc.selfie.camera.components.LiveCameraOverlaySection
import com.upper.trading.presentation.features.kyc.selfie.camera.components.SelfiePreviewSection
import com.upper.trading.presentation.features.kyc.selfie.camera.components.rememberSelfieCameraController
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep

@Composable
fun KycSelfieCameraRoute(
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onSelfieSaved: (selfieKey: String, cachedDocumentType: KycIdDocumentType?) -> Unit,
    viewModel: KycSelfieCameraViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppState.current.snackbar
    val cameraController = rememberSelfieCameraController(
        isCameraActive = !state.isPreviewMode && !state.isCheckingCache,
        onFaceEvaluated = { evaluation ->
            viewModel.onIntent(
                KycSelfieCameraIntent.FaceEvaluated(
                    step = evaluation.step,
                    guideStatus = evaluation.status.toFaceGuideStatus(),
                    progress = evaluation.progress,
                    shouldAutoCapture = evaluation.shouldAutoCapture
                )
            )
        },
        onPhotoCaptured = { bytes ->
            viewModel.onIntent(KycSelfieCameraIntent.PhotoCaptured(bytes))
        },
        onCaptureError = {
            viewModel.onIntent(KycSelfieCameraIntent.CaptureFailed)
        },
        onCaptureFaceInvalid = {
            viewModel.onIntent(KycSelfieCameraIntent.CaptureFaceInvalid)
        },
        onCameraUnavailable = {
            viewModel.onIntent(KycSelfieCameraIntent.CameraUnavailable)
        },
        onCameraFallbackToBack = {
            viewModel.onIntent(KycSelfieCameraIntent.BackCameraFallbackUsed)
        }
    )

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            KycSelfieCameraEffect.TriggerCapture -> {
                cameraController.captureSelfie()
            }

            is KycSelfieCameraEffect.ShowInfo -> {
                snackbar.showInfo(effect.message)
            }

            is KycSelfieCameraEffect.ShowError -> {
                snackbar.showError(effect.message)
            }

            is KycSelfieCameraEffect.SelfieSaved -> {
                onSelfieSaved(effect.selfieKey, effect.cachedDocumentType)
            }
        }
    }

    KycSelfieCameraScreen(
        state = state,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onRetakeClick = { viewModel.onIntent(KycSelfieCameraIntent.RetakePhoto) },
        onConfirmPhotoClick = { viewModel.onIntent(KycSelfieCameraIntent.ConfirmUsePhoto) },
        isCameraReady = cameraController.isCameraReady,
        onTapToFocus = cameraController::focusAt,
        cameraPreviewContent = { previewModifier ->
            cameraController.CameraPreview(modifier = previewModifier)
        }
    )
}

@Composable
fun KycSelfieCameraScreen(
    state: KycSelfieCameraState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onRetakeClick: () -> Unit,
    onConfirmPhotoClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCameraReady: Boolean = true,
    onTapToFocus: (Offset) -> Unit = {},
    cameraPreviewContent: @Composable (Modifier) -> Unit = {
        Box(
            modifier = it.background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2D3342), Color(0xFF1A1E28))
                )
            )
        )
    }
) {
    if (state.isPreviewMode) {
        ProgressBarActionLayout(
            progressBarState = StandaloneKycFlowStep.SELFIE_CAMERA.toProgressBarState(),
            onBackClick = onBackClick,
            onCloseClick = onCloseClick,
            modifier = modifier
        ) {
            SelfiePreviewSection(
                capturedBytes = state.capturedBytes,
                isUploading = state.isUploading,
                onRetakeClick = onRetakeClick,
                onConfirmPhotoClick = onConfirmPhotoClick
            )
        }
    } else {
        LiveCameraOverlaySection(
            state = state,
            onBackClick = onBackClick,
            onCloseClick = onCloseClick,
            cameraPreviewContent = cameraPreviewContent,
            isCameraReady = isCameraReady,
            onTapToFocus = onTapToFocus,
            modifier = modifier
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewKycSelfieCamera_LiveTurnLeft() {
    TradingPreview {
        KycSelfieCameraScreen(
            state = KycSelfieCameraState(
                currentStep = FaceLivenessStep.TURN_LEFT,
                guideStatus = FaceGuideStatus.TURN_LEFT,
                progress = 0.25f
            ),
            onBackClick = {},
            onCloseClick = {},
            onRetakeClick = {},
            onConfirmPhotoClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewKycSelfieCamera_LiveHoldStill() {
    TradingPreview {
        KycSelfieCameraScreen(
            state = KycSelfieCameraState(
                currentStep = FaceLivenessStep.HOLD_STILL,
                guideStatus = FaceGuideStatus.HOLD_STILL,
                progress = 0.90f
            ),
            onBackClick = {},
            onCloseClick = {},
            onRetakeClick = {},
            onConfirmPhotoClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewKycSelfieCamera_PreviewMode() {
    TradingPreview {
        KycSelfieCameraScreen(
            state = KycSelfieCameraState(
                capturedBytes = byteArrayOf(1),
                progress = 1f
            ),
            onBackClick = {},
            onCloseClick = {},
            onRetakeClick = {},
            onConfirmPhotoClick = {}
        )
    }
}
