package com.upper.trading.presentation.features.auth.password.create

import androidx.compose.runtime.Immutable
import com.upper.trading.core.utils.UiText
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

@Immutable
data class AuthCreatePasswordState(
    val actionToken: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isNewPasswordHidden: Boolean = true,
    val isConfirmPasswordHidden: Boolean = true,
    val isNewPasswordValid: Boolean? = null,
    val isConfirmPasswordValid: Boolean? = null,
    val errorNewPassword: UiText? = null,
    val errorConfirmPassword: UiText? = null,
    val isMinLengthValid: Boolean = false,
    val isFirstLetterUppercaseValid: Boolean = false,
    val isIncludeNumberValid: Boolean = false,
    val isIncludeSpecialCharValid: Boolean = false,
    val isLoading: Boolean = false,
    val hasSubmitted: Boolean = false
) : UiState

sealed interface AuthCreateNewPasswordIntent : UiIntent {
    data object ToggleNewPasswordVisibility : AuthCreateNewPasswordIntent
    data object ToggleConfirmPasswordVisibility : AuthCreateNewPasswordIntent
    data class OnNewPasswordChanged(val input: String) : AuthCreateNewPasswordIntent
    data class OnConfirmPasswordChanged(val input: String) : AuthCreateNewPasswordIntent
    data object ResetPassword : AuthCreateNewPasswordIntent
}

sealed interface AuthCreateNewPasswordEffect : UiEffect {
    data class ShowToast(val isError: Boolean, val message: UiText) : AuthCreateNewPasswordEffect
    data object NavigateNextScreen : AuthCreateNewPasswordEffect
}
