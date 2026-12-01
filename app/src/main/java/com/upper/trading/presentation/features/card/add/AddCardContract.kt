package com.upper.trading.presentation.features.card.add

import androidx.compose.runtime.Immutable
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardSelectionData
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import com.upper.trading.presentation.navigation.AuthNavKey

@Immutable
data class AddCardState(
    val cardSelection: CardSelectionData = CardSelectionData(),
    val isManualBrandSelected: Boolean = false,
    val isShowCardBrandBottomSheet: Boolean = false,
    val isCardBrandsLoading: Boolean = false,
    val isInitialLoading: Boolean = false,
    val cardNumber: String = "",
    val name: String = "",
    val exp: String = "",
    val cvv: String = "",
    val isLoading: Boolean = false,
    val hasSubmitted: Boolean = false,
    val isCardNumberValid: Boolean = false,
    val isNameValid: Boolean = false,
    val isExpValid: Boolean = false,
    val isCvvValid: Boolean = false,
    val errorCardNumber: UiText? = null,
    val errorName: UiText? = null,
    val errorExp: UiText? = null,
    val errorCvv: UiText? = null,
) : UiState {
    val selectedBrand: CardBrand
        get() = cardSelection.defaultCard

    val isContinueEnabled: Boolean
        get() = !isLoading && !isInitialLoading && isCardNumberValid && isNameValid && isExpValid && isCvvValid
}

sealed interface AddCardIntent : UiIntent {
    data object ToggleCardBrandBottomSheet : AddCardIntent
    data class SelectedCardBrand(val brand: CardBrand) : AddCardIntent
    data class OnSearchCardBrand(val query: String) : AddCardIntent
    data class OnCardNumberChanged(val input: String) : AddCardIntent
    data class OnNameOfCardChanged(val input: String) : AddCardIntent
    data class OnExpChanged(val input: String) : AddCardIntent
    data class OnCVVChanged(val input: String) : AddCardIntent
    data object Submit : AddCardIntent
}

sealed interface AddCardEffect : UiEffect {
    data class NavigateToOtp(val otpKey: AuthNavKey.Otp) : AddCardEffect
    data class ShowToast(val isSuccess: Boolean, val message: UiText) : AddCardEffect
}
