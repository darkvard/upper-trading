package com.upper.trading.presentation.features.kyc.document

import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

data class KycDocumentScanState(
    val selectedDocumentType: KycIdDocumentType = KycIdDocumentType.NATIONAL_ID,
    val isCheckingCache: Boolean = true
) : UiState

sealed interface KycDocumentScanIntent : UiIntent {
    data class Initialize(val bypassCacheRedirect: Boolean) : KycDocumentScanIntent
    data class SelectDocumentType(val documentType: KycIdDocumentType) : KycDocumentScanIntent
    data object StartScanClick : KycDocumentScanIntent
    data object CameraPermissionGranted : KycDocumentScanIntent
}

sealed interface KycDocumentScanEffect : UiEffect {
    data object RequestCameraPermission : KycDocumentScanEffect
    data class NavigateToDocumentCamera(val documentType: KycIdDocumentType) : KycDocumentScanEffect
    data class RedirectToCachedPreview(val documentType: KycIdDocumentType) : KycDocumentScanEffect
}
