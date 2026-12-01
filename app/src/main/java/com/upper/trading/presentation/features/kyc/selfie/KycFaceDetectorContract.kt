package com.upper.trading.presentation.features.kyc.selfie

import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

data class KycFaceDetectorState(
    val isOpenCamera: Boolean = false
): UiState

sealed interface KycFaceDetectorIntent : UiIntent {
    object TakeSelfie: KycFaceDetectorIntent
}

sealed interface KycFaceDetectorEffect: UiEffect {
    data class ShowToast(val isSuccess: Boolean, val message: String)
}