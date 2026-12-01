package com.upper.trading.presentation.features.kyc.document

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.storage.UserSessionDataStorage
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KycDocumentScanViewModel @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage
)  : BaseViewModel<KycDocumentScanState, KycDocumentScanIntent, KycDocumentScanEffect>(
    initialState = KycDocumentScanState()
) {

    override fun onIntent(intent: KycDocumentScanIntent) {

    }

    fun completeKycProcessing() {
        viewModelScope.launch {
            userSessionDataStorage.setKycTier(KycTier.TIER_1_PENDING.name)
            sendEffect(KycDocumentScanEffect.NavigateComplete)
        }
    }
}