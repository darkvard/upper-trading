package com.upper.trading.presentation.features.kyc.document

import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState


data class KycDocumentScanState(
    val isOpenCamera: Boolean = false
): UiState

sealed interface KycDocumentScanIntent : UiIntent {
    object Scan: KycDocumentScanIntent
}

sealed interface KycDocumentScanEffect: UiEffect {
    data class ShowToast(val isSuccess: Boolean, val message: String): KycDocumentScanEffect

    object NavigateComplete: KycDocumentScanEffect
}