package com.upper.trading.presentation.features.card

import androidx.lifecycle.viewModelScope
import com.upper.trading.domain.storage.UserSessionDataStorage
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

object CardVerifyUiState : UiState

sealed interface CardVerifyEffect : UiEffect {
    data object NavigateComplete : CardVerifyEffect
}

@HiltViewModel
class CardVerifyViewModel @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage
) : BaseViewModel<CardVerifyUiState, Nothing, CardVerifyEffect>(CardVerifyUiState) {

    override fun onIntent(intent: Nothing) = Unit

    fun completeCardVerification() {
        viewModelScope.launch {
            userSessionDataStorage.setHasLinkedCard(true)
            sendEffect(CardVerifyEffect.NavigateComplete)
        }
    }
}
