package com.upper.trading.presentation.features.kyc.document.camera

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.kyc.DocumentOcrExtractor
import com.upper.trading.domain.kyc.DocumentOcrSnapshot
import com.upper.trading.domain.repository.KycRepository
import com.upper.trading.domain.usecase.kyc.SubmitKycDocumentsUseCase
import com.upper.trading.domain.validator.DocumentValidationFailure
import com.upper.trading.domain.validator.DocumentValidationSide
import com.upper.trading.domain.validator.DocumentValidator
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KycDocumentCameraViewModel @Inject constructor(
    private val kycRepository: KycRepository,
    private val submitKycDocumentsUseCase: SubmitKycDocumentsUseCase,
    private val ocrExtractor: DocumentOcrExtractor,
    private val documentValidator: DocumentValidator
) : BaseViewModel<KycDocumentCameraState, KycDocumentCameraIntent, KycDocumentCameraEffect>(
    initialState = KycDocumentCameraState()
) {
    private var isInitialized = false
    private var previousSubmittedSignature: String? = null
    private var notifiedFrontFallback = false
    private var processingJob: Job? = null

    override fun onIntent(intent: KycDocumentCameraIntent) {
        when (intent) {
            is KycDocumentCameraIntent.Initialize -> handleInitialize(intent)
            KycDocumentCameraIntent.ManualCaptureClick -> handleManualCapture()
            KycDocumentCameraIntent.GalleryImportStarted -> {
                if (currentState.uiStage == DocumentCameraUiStage.CAMERA) {
                    setState { copy(isCapturing = true) }
                }
            }

            KycDocumentCameraIntent.OpenGalleryClick -> {
                if (currentState.uiStage == DocumentCameraUiStage.CAMERA && !currentState.isCapturing) {
                    sendEffect(KycDocumentCameraEffect.OpenGalleryPicker)
                }
            }

            is KycDocumentCameraIntent.PhotoCaptured -> handlePhotoCaptured(intent.jpegBytes)
            KycDocumentCameraIntent.CaptureFailed -> resetCaptureWithError(R.string.kyc_document_capture_failed)
            KycDocumentCameraIntent.GalleryLoadFailed -> resetCaptureWithError(R.string.kyc_document_gallery_load_failed)
            KycDocumentCameraIntent.CameraUnavailable -> {
                sendEffect(
                    KycDocumentCameraEffect.ShowError(
                        UiText.StringResource(R.string.kyc_camera_unavailable_error)
                    )
                )
            }

            KycDocumentCameraIntent.FrontCameraFallbackUsed -> {
                if (!notifiedFrontFallback) {
                    notifiedFrontFallback = true
                    sendEffect(
                        KycDocumentCameraEffect.ShowInfo(
                            UiText.StringResource(R.string.kyc_document_camera_fallback_front)
                        )
                    )
                }
            }

            KycDocumentCameraIntent.ToggleFlash -> {
                setState { copy(isFlashOn = !isFlashOn) }
            }

            KycDocumentCameraIntent.AdvanceToPreviewClick -> {
                if (currentState.isProcessingComplete && currentState.uiStage == DocumentCameraUiStage.PROCESSING) {
                    setState {
                        copy(
                            uiStage = DocumentCameraUiStage.PREVIEW,
                            previewSelectedSide = DocumentScanSide.FRONT
                        )
                    }
                }
            }

            is KycDocumentCameraIntent.SelectPreviewSide -> {
                setState { copy(previewSelectedSide = intent.side) }
            }

            KycDocumentCameraIntent.RetakeClick -> resetCaptureFlow()
            KycDocumentCameraIntent.RetakeToSelectorClick -> {
                if (!currentState.isSubmitting && !currentState.isCheckingCache) {
                    sendEffect(KycDocumentCameraEffect.NavigateBackToSelector)
                }
            }
            KycDocumentCameraIntent.SubmitKycClick -> submitDocuments()
        }
    }

    private fun handleInitialize(intent: KycDocumentCameraIntent.Initialize) {
        if (isInitialized) return
        isInitialized = true

        if (intent.forceNewScan) {
            setState {
                copy(
                    documentType = intent.documentType,
                    selfieKey = intent.selfieKey,
                    uiStage = DocumentCameraUiStage.CAMERA,
                    isCheckingCache = false
                )
            }
            return
        }

        setState {
            copy(
                documentType = intent.documentType,
                selfieKey = intent.selfieKey,
                isCheckingCache = true
            )
        }

        viewModelScope.launch {
            val cached = kycRepository.getCachedDocuments()
            if (cached != null && cached.documentType == intent.documentType) {
                previousSubmittedSignature = cached.submittedSignature.ifBlank { null }
                setState {
                    copy(
                        uiStage = DocumentCameraUiStage.PREVIEW,
                        frontBytes = cached.frontBytes,
                        backBytes = cached.backBytes,
                        cachedFrontKey = cached.frontKey,
                        cachedBackKey = cached.backKey,
                        previewSelectedSide = DocumentScanSide.FRONT,
                        isCheckingCache = false
                    )
                }
            } else {
                setState {
                    copy(
                        uiStage = DocumentCameraUiStage.CAMERA,
                        isCheckingCache = false
                    )
                }
            }
        }
    }

    private fun handleManualCapture() {
        if (currentState.uiStage != DocumentCameraUiStage.CAMERA ||
            currentState.isCapturing ||
            currentState.isCheckingCache
        ) {
            return
        }
        setState { copy(isCapturing = true) }
        sendEffect(KycDocumentCameraEffect.TriggerCapture)
    }

    private fun handlePhotoCaptured(jpegBytes: ByteArray) {
        if (currentState.activeSide == DocumentScanSide.FRONT && currentState.requiresBackSide) {
            setState {
                copy(
                    frontBytes = jpegBytes,
                    cachedFrontKey = null,
                    activeSide = DocumentScanSide.BACK,
                    isCapturing = false
                )
            }
            return
        }

        if (currentState.activeSide == DocumentScanSide.FRONT) {
            setState {
                copy(
                    frontBytes = jpegBytes,
                    cachedFrontKey = null,
                    isCapturing = false
                )
            }
        } else {
            setState {
                copy(
                    backBytes = jpegBytes,
                    cachedBackKey = null,
                    isCapturing = false
                )
            }
        }
        startDocumentProcessing()
    }

    /**
     * Sequentially verifies Front (then Back if required) using ML Kit OCR + portrait detection.
     * The laser beam animates continuously while each card is being analyzed and stops as soon
     * as that card completes validation.
     */
    private fun startDocumentProcessing() {
        val frontBytes = currentState.frontBytes ?: return
        val requiresBack = currentState.requiresBackSide
        val backBytes = currentState.backBytes
        if (requiresBack && backBytes == null) return

        processingJob?.cancel()
        setState {
            copy(
                uiStage = DocumentCameraUiStage.PROCESSING,
                frontScanStatus = DocumentCardScanStatus.SCANNING,
                backScanStatus = DocumentCardScanStatus.QUEUED,
                processingProgress = 0.12f,
                processingActiveCheckIndex = 0,
                processingError = null
            )
        }

        processingJob = viewModelScope.launch {
            val frontSnapshot = extractAndValidateWithSweep(
                side = DocumentValidationSide.FRONT,
                jpegBytes = frontBytes,
                pairedFrontSnapshot = null,
                checkIndexOnFailure = 0
            ) ?: return@launch

            if (requiresBack && backBytes != null) {
                setState {
                    copy(
                        frontScanStatus = DocumentCardScanStatus.VERIFIED,
                        backScanStatus = DocumentCardScanStatus.SCANNING,
                        processingProgress = 0.50f,
                        processingActiveCheckIndex = 1
                    )
                }

                extractAndValidateWithSweep(
                    side = DocumentValidationSide.BACK,
                    jpegBytes = backBytes,
                    pairedFrontSnapshot = frontSnapshot,
                    checkIndexOnFailure = 1
                ) ?: return@launch

                setState {
                    copy(
                        backScanStatus = DocumentCardScanStatus.VERIFIED,
                        processingProgress = 0.85f,
                        processingActiveCheckIndex = 2
                    )
                }
            } else {
                setState {
                    copy(
                        processingProgress = 0.60f,
                        processingActiveCheckIndex = 1
                    )
                }
                delay(MIN_CARD_SWEEP_MS / 2)
                setState {
                    copy(
                        frontScanStatus = DocumentCardScanStatus.VERIFIED,
                        processingProgress = 0.88f,
                        processingActiveCheckIndex = 2
                    )
                }
            }

            delay(MIN_FINAL_PACE_MS)
            setState {
                copy(
                    processingProgress = 1f,
                    processingActiveCheckIndex = 3
                )
            }
        }
    }

    private suspend fun extractAndValidateWithSweep(
        side: DocumentValidationSide,
        jpegBytes: ByteArray,
        pairedFrontSnapshot: DocumentOcrSnapshot?,
        checkIndexOnFailure: Int
    ): DocumentOcrSnapshot? = coroutineScope {
        val ocrDeferred = async { ocrExtractor.extractText(jpegBytes) }
        delay(MIN_CARD_SWEEP_MS)

        val snapshot = ocrDeferred.await().getOrElse {
            markSideFailed(
                side = side,
                checkIndex = checkIndexOnFailure,
                errorText = UiText.StringResource(R.string.kyc_document_error_unreadable)
            )
            return@coroutineScope null
        }

        val validation = documentValidator.validate(
            documentType = currentState.documentType,
            side = side,
            snapshot = snapshot,
            pairedFrontSnapshot = pairedFrontSnapshot
        )
        runCatching {
            Log.d(
                OCR_LOG_TAG,
                "Validation | type=${currentState.documentType} side=$side " +
                    "hasPortraitFace=${snapshot.hasPortraitFace} isValid=${validation.isValid} failure=${validation.failure}"
            )
        }

        if (!validation.isValid) {
            markSideFailed(
                side = side,
                checkIndex = checkIndexOnFailure,
                errorText = UiText.StringResource(validation.failure.toErrorStringRes())
            )
            return@coroutineScope null
        }

        snapshot
    }

    private fun markSideFailed(
        side: DocumentValidationSide,
        checkIndex: Int,
        errorText: UiText
    ) {
        setState {
            copy(
                frontScanStatus = if (side == DocumentValidationSide.FRONT) {
                    DocumentCardScanStatus.FAILED
                } else {
                    frontScanStatus
                },
                backScanStatus = if (side == DocumentValidationSide.BACK) {
                    DocumentCardScanStatus.FAILED
                } else {
                    backScanStatus
                },
                processingActiveCheckIndex = checkIndex,
                processingError = errorText
            )
        }
    }

    /**
     * Resets the entire document scan workflow cleanly back to Front-side capture.
     * Used uniformly for both validation failures in Processing and user-initiated Retake in Preview.
     */
    private fun resetCaptureFlow() {
        if (currentState.isSubmitting || currentState.isCheckingCache) return
        processingJob?.cancel()
        setState {
            copy(
                uiStage = DocumentCameraUiStage.CAMERA,
                activeSide = DocumentScanSide.FRONT,
                previewSelectedSide = DocumentScanSide.FRONT,
                frontBytes = null,
                backBytes = null,
                cachedFrontKey = null,
                cachedBackKey = null,
                frontScanStatus = DocumentCardScanStatus.QUEUED,
                backScanStatus = DocumentCardScanStatus.QUEUED,
                processingProgress = 0f,
                processingActiveCheckIndex = 0,
                processingError = null,
                isCapturing = false
            )
        }
    }

    private fun resetCaptureWithError(messageRes: Int) {
        setState {
            copy(isCapturing = false)
        }
        sendEffect(KycDocumentCameraEffect.ShowError(UiText.StringResource(messageRes)))
    }

    private fun submitDocuments() {
        val frontBytes = currentState.frontBytes ?: return
        if (currentState.isSubmitting || currentState.isCheckingCache) return

        setState { copy(isSubmitting = true) }
        viewModelScope.launch {
            submitKycDocumentsUseCase(
                documentType = currentState.documentType,
                selfieKey = currentState.selfieKey,
                frontBytes = frontBytes,
                cachedFrontKey = currentState.cachedFrontKey,
                backBytes = currentState.backBytes,
                cachedBackKey = currentState.cachedBackKey,
                previousSubmittedSignature = previousSubmittedSignature
            ).fold(
                onSuccess = { result ->
                    previousSubmittedSignature = result.signature
                    setState {
                        copy(
                            isSubmitting = false,
                            cachedFrontKey = result.frontKey,
                            cachedBackKey = result.backKey
                        )
                    }
                    sendEffect(KycDocumentCameraEffect.SubmissionCompleted)
                },
                onFailure = { error ->
                    setState { copy(isSubmitting = false) }
                    val errorRes = if (error is IllegalStateException &&
                        error.message?.contains("Missing selfie key") == true
                    ) {
                        R.string.kyc_document_selfie_missing
                    } else {
                        R.string.kyc_document_submit_failed
                    }
                    sendEffect(
                        KycDocumentCameraEffect.ShowError(UiText.StringResource(errorRes))
                    )
                }
            )
        }
    }

    private fun DocumentValidationFailure?.toErrorStringRes(): Int = when (this) {
        DocumentValidationFailure.UNREADABLE_TEXT, null -> R.string.kyc_document_error_unreadable
        DocumentValidationFailure.NO_PORTRAIT_ON_FRONT -> R.string.kyc_document_error_no_portrait_front
        DocumentValidationFailure.WRONG_DOCUMENT_TYPE -> R.string.kyc_document_error_wrong_type
        DocumentValidationFailure.WRONG_SIDE_FRONT_ON_BACK -> R.string.kyc_document_error_wrong_side_back
        DocumentValidationFailure.PASSPORT_MRZ_OR_KEYWORDS_MISSING -> R.string.kyc_document_error_passport_invalid
        DocumentValidationFailure.NATIONAL_ID_FRONT_INVALID -> R.string.kyc_document_error_national_id_front
        DocumentValidationFailure.NATIONAL_ID_BACK_INVALID -> R.string.kyc_document_error_national_id_back
        DocumentValidationFailure.DRIVER_LICENSE_FRONT_INVALID -> R.string.kyc_document_error_driver_license_front
        DocumentValidationFailure.DRIVER_LICENSE_BACK_INVALID -> R.string.kyc_document_error_driver_license_back
        DocumentValidationFailure.DUPLICATE_FRONT_AND_BACK -> R.string.kyc_document_error_duplicate_sides
    }

    private companion object {
        const val OCR_LOG_TAG = "KycDocumentOcr"
        const val MIN_CARD_SWEEP_MS = 1000L
        const val MIN_FINAL_PACE_MS = 400L
    }
}
