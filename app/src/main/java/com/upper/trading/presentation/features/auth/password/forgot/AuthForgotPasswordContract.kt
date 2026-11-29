package com.upper.trading.presentation.features.auth.password.forgot

import androidx.compose.runtime.Immutable
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.CountrySelectionData
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.features.auth.signin.toDialCodeIntOrDefault
import com.upper.trading.presentation.navigation.AuthNavKey

@Immutable
data class AuthForgotPasswordState(
    val inputMode: AuthInputMode = AuthInputMode.EMAIL,
    val email: String = "",
    val phoneNumber: String = "",
    val country: CountrySelectionData = CountrySelectionData(),
    val isShowCountryBottomSheet: Boolean = false,
    val isLoading: Boolean = false,
    val isEmailValid: Boolean? = null,
    val isPhoneNumberValid: Boolean? = null,
    val emailError: UiText? = null,
    val phoneError: UiText? = null,
    val hasSubmitted: Boolean = false
) : UiState {
    val destination: String
        get() = inputMode.formatDestination(
            email = email,
            dialCode = country.defaultCountry.dialCode.toDialCodeIntOrDefault(),
            phoneNumber = phoneNumber
        )
}

sealed interface AuthForgotPasswordIntent : UiIntent {
    data object SendCode : AuthForgotPasswordIntent
    data object SignIn : AuthForgotPasswordIntent
    data object ToggleCountryBottomSheetVisibility : AuthForgotPasswordIntent
    data class SelectedCountry(val country: Country) : AuthForgotPasswordIntent
    data class ToggleInputMode(val mode: AuthInputMode) : AuthForgotPasswordIntent
    data class OnEmailChanged(val input: String) : AuthForgotPasswordIntent
    data class OnPhoneNumberChanged(val input: String) : AuthForgotPasswordIntent
    data class OnSearchCountry(val query: String) : AuthForgotPasswordIntent
}

sealed interface AuthForgotPasswordEffect : UiEffect {
    data class ShowToast(val isError: Boolean, val message: UiText) : AuthForgotPasswordEffect
    data class NavigateOtp(val otp: AuthNavKey.Otp) : AuthForgotPasswordEffect
    data object NavigateSignIn : AuthForgotPasswordEffect
}
