package com.upper.trading.presentation.features.kyc.selfie.camera

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.repository.KycRepository
import com.upper.trading.domain.usecase.kyc.UploadKycImageUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KycSelfieCameraViewModel @Inject constructor(
    private val kycRepository: KycRepository,
    private val uploadKycImageUseCase: UploadKycImageUseCase
) : BaseViewModel<KycSelfieCameraState, KycSelfieCameraIntent, KycSelfieCameraEffect>(
    initialState = KycSelfieCameraState()
) {
    private var initialUploadedKey: String? = null

    init {
        loadCachedSelfie()
    }

    private fun loadCachedSelfie() {
        viewModelScope.launch {
            val cached = kycRepository.getCachedSelfie()
            if (cached != null) {
                initialUploadedKey = cached.fileKey
                setState {
                    copy(
                        capturedBytes = cached.bytes,
                        progress = 1f,
                        cachedSelfieKey = cached.fileKey,
                        isCheckingCache = false
                    )
                }
            } else {
                setState { copy(isCheckingCache = false) }
            }
        }
    }

    override fun onIntent(intent: KycSelfieCameraIntent) {
        when (intent) {
            is KycSelfieCameraIntent.FaceEvaluated -> {
                if (currentState.isPreviewMode || currentState.isCapturing || currentState.isCheckingCache) {
                    return
                }
                setState {
                    copy(
                        currentStep = intent.step,
                        guideStatus = intent.guideStatus,
                        progress = intent.progress,
                        isCapturing = intent.shouldAutoCapture
                    )
                }
                if (intent.shouldAutoCapture) {
                    sendEffect(KycSelfieCameraEffect.TriggerCapture)
                }
            }

            is KycSelfieCameraIntent.PhotoCaptured -> {
                setState {
                    copy(
                        capturedBytes = intent.jpegBytes,
                        cachedSelfieKey = null,
                        isCapturing = false,
                        progress = 1f
                    )
                }
            }

            KycSelfieCameraIntent.CaptureFailed -> {
                handleCaptureRetry(R.string.kyc_selfie_capture_failed)
            }

            KycSelfieCameraIntent.CaptureFaceInvalid -> {
                handleCaptureRetry(R.string.kyc_selfie_capture_face_invalid)
            }

            KycSelfieCameraIntent.CameraUnavailable -> {
                sendEffect(
                    KycSelfieCameraEffect.ShowError(
                        UiText.StringResource(R.string.kyc_camera_unavailable_error)
                    )
                )
            }

            KycSelfieCameraIntent.BackCameraFallbackUsed -> {
                if (!currentState.isUsingBackCamera) {
                    setState { copy(isUsingBackCamera = true) }
                    sendEffect(
                        KycSelfieCameraEffect.ShowInfo(
                            UiText.StringResource(R.string.kyc_camera_fallback_back)
                        )
                    )
                }
            }

            KycSelfieCameraIntent.RetakePhoto -> {
                setState {
                    KycSelfieCameraState(
                        isUsingBackCamera = isUsingBackCamera,
                        isCheckingCache = false
                    )
                }
            }

            KycSelfieCameraIntent.ConfirmUsePhoto -> confirmUsePhoto()
        }
    }

    private fun confirmUsePhoto() {
        val bytes = currentState.capturedBytes ?: return
        if (currentState.isUploading) return

        // Skip re-uploading when reusing the previously uploaded selfie while resolving any cached document type.
        val cachedKey = currentState.cachedSelfieKey
        if (cachedKey != null && cachedKey == initialUploadedKey) {
            setState { copy(isUploading = true) }
            viewModelScope.launch {
                val cachedDocuments = kycRepository.getCachedDocuments()
                setState { copy(isUploading = false) }
                sendEffect(
                    KycSelfieCameraEffect.SelfieSaved(
                        selfieKey = cachedKey,
                        cachedDocumentType = cachedDocuments?.documentType
                    )
                )
            }
            return
        }

        setState { copy(isUploading = true) }
        viewModelScope.launch {
            coroutineScope {
                val uploadDeferred = async {
                    uploadKycImageUseCase(
                        documentType = KycPresignedDocumentType.SELFIE,
                        imageBytes = bytes
                    )
                }
                val cachedDocsDeferred = async { kycRepository.getCachedDocuments() }

                val uploadResult = uploadDeferred.await()
                val cachedDocuments = cachedDocsDeferred.await()

                uploadResult.fold(
                    onSuccess = { fileKey ->
                        initialUploadedKey = fileKey
                        setState {
                            copy(
                                isUploading = false,
                                cachedSelfieKey = fileKey
                            )
                        }
                        sendEffect(
                            KycSelfieCameraEffect.SelfieSaved(
                                selfieKey = fileKey,
                                cachedDocumentType = cachedDocuments?.documentType
                            )
                        )
                    },
                    onFailure = {
                        setState { copy(isUploading = false) }
                        sendEffect(
                            KycSelfieCameraEffect.ShowError(
                                UiText.StringResource(R.string.kyc_selfie_upload_failed)
                            )
                        )
                    }
                )
            }
        }
    }

    private fun handleCaptureRetry(messageRes: Int) {
        setState {
            copy(
                isCapturing = false,
                currentStep = FaceLivenessStep.HOLD_STILL,
                guideStatus = FaceGuideStatus.CENTER_FACE,
                progress = HOLD_STEP_START_PROGRESS
            )
        }
        sendEffect(KycSelfieCameraEffect.ShowError(UiText.StringResource(messageRes)))
    }

    private companion object {
        const val HOLD_STEP_START_PROGRESS = 5f / 6f
    }
}
