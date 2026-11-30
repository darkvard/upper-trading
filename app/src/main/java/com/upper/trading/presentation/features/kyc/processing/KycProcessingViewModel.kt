package com.upper.trading.presentation.features.kyc.processing

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.storage.UserSessionDataStorage
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

object KycProcessingUiState : UiState

sealed interface KycProcessingEffect : UiEffect {
    data object NavigateComplete : KycProcessingEffect
}

@HiltViewModel
class KycProcessingViewModel @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage
) : BaseViewModel<KycProcessingUiState, Nothing, KycProcessingEffect>(KycProcessingUiState) {

    override fun onIntent(intent: Nothing) = Unit

    fun completeKycProcessing() {
        viewModelScope.launch {
            userSessionDataStorage.setKycTier(KycTier.TIER_1_PENDING.name)
            sendEffect(KycProcessingEffect.NavigateComplete)
        }
    }
}
