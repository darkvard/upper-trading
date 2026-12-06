package com.upper.trading.presentation.features.kyc.document

import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class KycDocumentScanViewModel @Inject constructor() :
    BaseViewModel<KycDocumentScanState, KycDocumentScanIntent, KycDocumentScanEffect>(
        initialState = KycDocumentScanState()
    ) {

    override fun onIntent(intent: KycDocumentScanIntent) {
        when (intent) {
            is KycDocumentScanIntent.SelectDocumentType -> {
                setState { copy(selectedDocumentType = intent.documentType) }
            }

            KycDocumentScanIntent.StartScanClick -> {
                sendEffect(KycDocumentScanEffect.RequestCameraPermission)
            }

            KycDocumentScanIntent.CameraPermissionGranted -> {
                sendEffect(
                    KycDocumentScanEffect.NavigateToDocumentCamera(
                        documentType = currentState.selectedDocumentType
                    )
                )
            }
        }
    }
}
