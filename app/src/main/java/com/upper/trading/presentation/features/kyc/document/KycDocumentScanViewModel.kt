package com.upper.trading.presentation.features.kyc.document

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.repository.KycRepository
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KycDocumentScanViewModel @Inject constructor(
    private val kycRepository: KycRepository
) : BaseViewModel<KycDocumentScanState, KycDocumentScanIntent, KycDocumentScanEffect>(
    initialState = KycDocumentScanState()
) {

    private var isInitialized = false

    override fun onIntent(intent: KycDocumentScanIntent) {
        when (intent) {
            is KycDocumentScanIntent.Initialize -> handleInitialize(intent.bypassCacheRedirect)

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

    private fun handleInitialize(bypassCacheRedirect: Boolean) {
        if (isInitialized) return
        isInitialized = true

        viewModelScope.launch {
            val cached = kycRepository.getCachedDocuments()
            if (!bypassCacheRedirect && cached != null) {
                setState { copy(selectedDocumentType = cached.documentType) }
                sendEffect(KycDocumentScanEffect.RedirectToCachedPreview(cached.documentType))
                return@launch
            }

            setState {
                copy(
                    selectedDocumentType = cached?.documentType ?: selectedDocumentType,
                    isCheckingCache = false
                )
            }
        }
    }
}
