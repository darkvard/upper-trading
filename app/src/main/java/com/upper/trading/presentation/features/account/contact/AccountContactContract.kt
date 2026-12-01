package com.upper.trading.presentation.features.account.contact

import androidx.compose.runtime.Immutable
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.CountrySelectionData
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.navigation.AuthNavKey

@Immutable
data class AccountContactState(
    val inputMode: AuthInputMode = AuthInputMode.EMAIL,
    val email: String = "",
    val phoneNumber: String = "",
    val country: CountrySelectionData = CountrySelectionData(),
    val isShowCountryBottomSheet: Boolean = false,
    val isCountryLoading: Boolean = false,
    val isInitialLoading: Boolean = false,
    val isLoading: Boolean = false,
    val hasSubmitted: Boolean = false,
    val isEmailValid: Boolean = false,
    val isPhoneValid: Boolean = false,
    val emailError: UiText? = null,
    val phoneError: UiText? = null,
    val hasUnsavedInput: Boolean = false
) : UiState {
    val isContinueEnabled: Boolean
        get() = !isLoading && !isInitialLoading && when (inputMode) {
            AuthInputMode.EMAIL -> isEmailValid && email.isNotBlank()
            AuthInputMode.PHONE -> isPhoneValid && phoneNumber.isNotBlank()
        }

    val hasAnyInput: Boolean
        get() = when (inputMode) {
            AuthInputMode.EMAIL -> email.isNotBlank()
            AuthInputMode.PHONE -> phoneNumber.isNotBlank()
        }
}

sealed interface AccountContactIntent : UiIntent {
    data class OnEmailChanged(val input: String) : AccountContactIntent
    data class OnPhoneChanged(val input: String) : AccountContactIntent
    data object ToggleCountryBottomSheetVisibility : AccountContactIntent
    data class SelectedCountry(val country: Country) : AccountContactIntent
    data class OnSearchCountry(val query: String) : AccountContactIntent
    data object Submit : AccountContactIntent
    data class Exit(val isClose: Boolean) : AccountContactIntent
}

sealed interface AccountContactEffect : UiEffect {
    data object NavigateNext : AccountContactEffect
    data class NavigateToOtp(val otpKey: AuthNavKey.Otp) : AccountContactEffect
    data object NavigateBack : AccountContactEffect
    data object NavigateClose : AccountContactEffect
    data class ShowToast(val isError: Boolean, val message: UiText) : AccountContactEffect
}
