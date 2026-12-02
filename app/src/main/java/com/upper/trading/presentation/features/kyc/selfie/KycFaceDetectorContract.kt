package com.upper.trading.presentation.features.kyc.selfie

import com.upper.trading.core.utils.UiText
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

data class KycFaceDetectorState(
    val isReady: Boolean = true
) : UiState

sealed interface KycFaceDetectorIntent : UiIntent {
    data object TakeSelfieClick : KycFaceDetectorIntent
    data object CameraPermissionGranted : KycFaceDetectorIntent
}

sealed interface KycFaceDetectorEffect : UiEffect {
    data class ShowToast(val isSuccess: Boolean, val message: UiText) : KycFaceDetectorEffect
    data object RequestCameraPermission : KycFaceDetectorEffect
    data object NavigateToSelfieCamera : KycFaceDetectorEffect
}
