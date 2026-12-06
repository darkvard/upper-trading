package com.upper.trading.presentation.features.kyc.document.camera

import android.os.SystemClock
import android.util.Log
import android.view.ViewTreeObserver
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.BuildConfig
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.kyc.document.camera.components.DocumentCameraOverlaySection
import com.upper.trading.presentation.features.kyc.document.camera.components.DocumentPreviewSection
import com.upper.trading.presentation.features.kyc.document.camera.components.DocumentProcessingSection
import com.upper.trading.presentation.features.kyc.document.camera.components.rememberDocumentCameraController
import com.upper.trading.presentation.navigation.StandaloneKycFlowStep
import com.upper.trading.presentation.theme.AppColor

@Composable
fun KycDocumentCameraRoute(
    documentType: KycIdDocumentType,
    selfieKey: String,
    forceNewScan: Boolean,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onRetakeToSelector: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: KycDocumentCameraViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val topSnackbar = LocalAppState.current.topSnackbar
    val galleryPickerTiming = rememberGalleryPickerTiming()
    val cameraController = rememberDocumentCameraController(
        isCameraActive = state.uiStage == DocumentCameraUiStage.CAMERA && !state.isCheckingCache,
        frameAspectRatio = state.frameAspectRatio,
        isFlashOn = state.isFlashOn,
        onPhotoCaptured = { bytes ->
            viewModel.onIntent(KycDocumentCameraIntent.PhotoCaptured(bytes))
        },
        onCaptureError = {
            viewModel.onIntent(KycDocumentCameraIntent.CaptureFailed)
        },
        onGalleryLoadFailed = {
            viewModel.onIntent(KycDocumentCameraIntent.GalleryLoadFailed)
        },
        onCameraUnavailable = {
            viewModel.onIntent(KycDocumentCameraIntent.CameraUnavailable)
        },
        onCameraFallbackToFront = {
            viewModel.onIntent(KycDocumentCameraIntent.FrontCameraFallbackUsed)
        }
    )

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        galleryPickerTiming?.onResult(hasSelection = uri != null)
        if (uri != null) {
            viewModel.onIntent(KycDocumentCameraIntent.GalleryImportStarted)
            cameraController.processGalleryImage(uri)
        }
    }

    LaunchedEffect(documentType, selfieKey, forceNewScan) {
        viewModel.onIntent(
            KycDocumentCameraIntent.Initialize(
                documentType = documentType,
                selfieKey = selfieKey,
                forceNewScan = forceNewScan
            )
        )
    }

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            KycDocumentCameraEffect.TriggerCapture -> {
                cameraController.captureDocument()
            }

            KycDocumentCameraEffect.OpenGalleryPicker -> {
                galleryPickerTiming?.log("launch_started")
                galleryPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
                galleryPickerTiming?.log("launch_returned")
            }

            is KycDocumentCameraEffect.ShowInfo -> {
                topSnackbar.showInfo(effect.message)
            }

            is KycDocumentCameraEffect.ShowError -> {
                topSnackbar.showError(effect.message)
            }

            KycDocumentCameraEffect.NavigateBackToSelector -> {
                onRetakeToSelector()
            }

            KycDocumentCameraEffect.SubmissionCompleted -> {
                onSubmitSuccess()
            }
        }
    }

    KycDocumentCameraScreen(
        state = state,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onGalleryClick = {
            galleryPickerTiming?.onTap(isCapturing = state.isCapturing)
            viewModel.onIntent(KycDocumentCameraIntent.OpenGalleryClick)
        },
        onShutterClick = { viewModel.onIntent(KycDocumentCameraIntent.ManualCaptureClick) },
        onToggleFlashClick = { viewModel.onIntent(KycDocumentCameraIntent.ToggleFlash) },
        onAdvanceToPreviewClick = { viewModel.onIntent(KycDocumentCameraIntent.AdvanceToPreviewClick) },
        onProcessingRetakeFailedClick = {
            viewModel.onIntent(KycDocumentCameraIntent.RetakeClick)
        },
        onSelectPreviewSide = { side ->
            viewModel.onIntent(KycDocumentCameraIntent.SelectPreviewSide(side))
        },
        onRetakeClick = { viewModel.onIntent(KycDocumentCameraIntent.RetakeToSelectorClick) },
        onSubmitClick = { viewModel.onIntent(KycDocumentCameraIntent.SubmitKycClick) },
        isCameraReady = cameraController.isCameraReady,
        onTapToFocus = cameraController::focusAt,
        cameraPreviewContent = { previewModifier ->
            cameraController.CameraPreview(modifier = previewModifier)
        }
    )
}

/** Records debug timing for the picker handoff without inspecting the selected image. */
@Composable
private fun rememberGalleryPickerTiming(): GalleryPickerTiming? {
    if (!BuildConfig.DEBUG) return null

    val view = LocalView.current
    val timing = remember(view) { GalleryPickerTiming() }
    DisposableEffect(view, timing) {
        val observer = view.viewTreeObserver
        val listener = ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (!hasFocus) timing.log("app_window_focus_lost")
        }
        observer.addOnWindowFocusChangeListener(listener)
        onDispose {
            val activeObserver = if (observer.isAlive) observer else view.viewTreeObserver
            if (activeObserver.isAlive) activeObserver.removeOnWindowFocusChangeListener(listener)
        }
    }
    return timing
}

private class GalleryPickerTiming {
    private var tapAtMs: Long? = null

    fun onTap(isCapturing: Boolean) {
        if (isCapturing) {
            Log.d(GALLERY_PICKER_TIMING_TAG, "tap_while_busy")
            return
        }
        tapAtMs = SystemClock.elapsedRealtime()
        log("tap")
    }

    fun onResult(hasSelection: Boolean) {
        log(if (hasSelection) "result_selected" else "result_cancelled")
        tapAtMs = null
    }

    fun log(event: String) {
        val startedAt = tapAtMs ?: return
        val elapsedMs = SystemClock.elapsedRealtime() - startedAt
        Log.d(GALLERY_PICKER_TIMING_TAG, "$event elapsedMs=$elapsedMs")
    }
}

private const val GALLERY_PICKER_TIMING_TAG = "KycGalleryTiming"

@Composable
fun KycDocumentCameraScreen(
    state: KycDocumentCameraState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onShutterClick: () -> Unit,
    onToggleFlashClick: () -> Unit,
    onAdvanceToPreviewClick: () -> Unit,
    onProcessingRetakeFailedClick: () -> Unit,
    onSelectPreviewSide: (DocumentScanSide) -> Unit,
    onRetakeClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCameraReady: Boolean = true,
    onTapToFocus: (Offset) -> Unit = {},
    cameraPreviewContent: @Composable (Modifier) -> Unit = {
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
) {
    when {
        state.isCheckingCache || state.uiStage == DocumentCameraUiStage.PREVIEW -> {
            ProgressBarActionLayout(
                progressBarState = StandaloneKycFlowStep.DOCUMENT_CAMERA.toProgressBarState(),
                onBackClick = onBackClick,
                onCloseClick = onCloseClick,
                modifier = modifier
            ) {
                DocumentPreviewSection(
                    state = state,
                    onSelectPreviewSide = onSelectPreviewSide,
                    onRetakeClick = onRetakeClick,
                    onSubmitClick = onSubmitClick
                )
            }
        }

        state.uiStage == DocumentCameraUiStage.PROCESSING -> {
            ProgressBarActionLayout(
                progressBarState = StandaloneKycFlowStep.DOCUMENT_CAMERA.toProgressBarState(),
                onBackClick = onBackClick,
                onCloseClick = onCloseClick,
                modifier = modifier
            ) {
                DocumentProcessingSection(
                    state = state,
                    onAdvanceToPreviewClick = onAdvanceToPreviewClick,
                    onRetakeFailedClick = onProcessingRetakeFailedClick
                )
            }
        }

        else -> {
            DocumentCameraOverlaySection(
                state = state,
                onBackClick = onBackClick,
                onCloseClick = onCloseClick,
                onGalleryClick = onGalleryClick,
                onShutterClick = onShutterClick,
                onToggleFlashClick = onToggleFlashClick,
                cameraPreviewContent = cameraPreviewContent,
                isCameraReady = isCameraReady,
                onTapToFocus = onTapToFocus,
                modifier = modifier
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewKycDocumentCamera_LiveFront() {
    TradingPreview {
        KycDocumentCameraScreen(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                uiStage = DocumentCameraUiStage.CAMERA,
                activeSide = DocumentScanSide.FRONT,
                isCheckingCache = false
            ),
            onBackClick = {},
            onCloseClick = {},
            onGalleryClick = {},
            onShutterClick = {},
            onToggleFlashClick = {},
            onAdvanceToPreviewClick = {},
            onProcessingRetakeFailedClick = {},
            onSelectPreviewSide = {},
            onRetakeClick = {},
            onSubmitClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewKycDocumentCamera_Processing() {
    TradingPreview {
        KycDocumentCameraScreen(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                uiStage = DocumentCameraUiStage.PROCESSING,
                frontBytes = byteArrayOf(1),
                backBytes = byteArrayOf(1),
                frontScanStatus = DocumentCardScanStatus.SCANNING,
                backScanStatus = DocumentCardScanStatus.QUEUED,
                processingProgress = 0.42f,
                processingActiveCheckIndex = 1,
                isCheckingCache = false
            ),
            onBackClick = {},
            onCloseClick = {},
            onGalleryClick = {},
            onShutterClick = {},
            onToggleFlashClick = {},
            onAdvanceToPreviewClick = {},
            onProcessingRetakeFailedClick = {},
            onSelectPreviewSide = {},
            onRetakeClick = {},
            onSubmitClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewKycDocumentCamera_PreviewMode() {
    TradingPreview {
        KycDocumentCameraScreen(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                uiStage = DocumentCameraUiStage.PREVIEW,
                frontBytes = byteArrayOf(1),
                backBytes = byteArrayOf(1),
                previewSelectedSide = DocumentScanSide.FRONT,
                isCheckingCache = false
            ),
            onBackClick = {},
            onCloseClick = {},
            onGalleryClick = {},
            onShutterClick = {},
            onToggleFlashClick = {},
            onAdvanceToPreviewClick = {},
            onProcessingRetakeFailedClick = {},
            onSelectPreviewSide = {},
            onRetakeClick = {},
            onSubmitClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewKycDocumentCamera_PassportSingleSide() {
    TradingPreview {
        KycDocumentCameraScreen(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.PASSPORT,
                uiStage = DocumentCameraUiStage.PREVIEW,
                frontBytes = byteArrayOf(1),
                previewSelectedSide = DocumentScanSide.FRONT,
                isCheckingCache = false
            ),
            onBackClick = {},
            onCloseClick = {},
            onGalleryClick = {},
            onShutterClick = {},
            onToggleFlashClick = {},
            onAdvanceToPreviewClick = {},
            onProcessingRetakeFailedClick = {},
            onSelectPreviewSide = {},
            onRetakeClick = {},
            onSubmitClick = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewKycDocumentCamera_ShimmerLoading() {
    TradingPreview {
        KycDocumentCameraScreen(
            state = KycDocumentCameraState(
                documentType = KycIdDocumentType.NATIONAL_ID,
                isCheckingCache = true
            ),
            onBackClick = {},
            onCloseClick = {},
            onGalleryClick = {},
            onShutterClick = {},
            onToggleFlashClick = {},
            onAdvanceToPreviewClick = {},
            onProcessingRetakeFailedClick = {},
            onSelectPreviewSide = {},
            onRetakeClick = {},
            onSubmitClick = {}
        )
    }
}
