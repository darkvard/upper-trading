package com.upper.trading.presentation.features.account.personal

import androidx.compose.runtime.Immutable
import com.upper.trading.core.utils.UiText
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

@Immutable
data class AccountPersonalState(
    val fullName: String = "",
    val username: String = "",
    val dobDisplay: String = "",
    val dobIso: String = "",
    val selectedDateMillis: Long? = null,
    val isShowDatePicker: Boolean = false,
    val isInitialLoading: Boolean = false,
    val isLoading: Boolean = false,
    val isFullNameValid: Boolean = false,
    val isUsernameValid: Boolean = false,
    val isDobValid: Boolean = false,
    val fullNameError: UiText? = null,
    val usernameError: UiText? = null,
    val dobError: UiText? = null,
    val hasUnsavedInput: Boolean = false
) : UiState {
    val isContinueEnabled: Boolean
        get() = !isLoading && isFullNameValid && isUsernameValid && isDobValid

    val hasAnyInput: Boolean
        get() = fullName.isNotBlank() || username.isNotBlank() || dobDisplay.isNotBlank()
}

sealed interface AccountPersonalIntent : UiIntent {
    data class OnFullNameChanged(val input: String) : AccountPersonalIntent
    data class OnUsernameChanged(val input: String) : AccountPersonalIntent
    data class OnDatePickerSelected(val epochMillis: Long) : AccountPersonalIntent
    data object ToggleDatePicker : AccountPersonalIntent
    data object Submit : AccountPersonalIntent
    data class Exit(val isClose: Boolean) : AccountPersonalIntent
}

sealed interface AccountPersonalEffect : UiEffect {
    data object NavigateNext : AccountPersonalEffect
    data object NavigateBack : AccountPersonalEffect
    data object NavigateClose : AccountPersonalEffect
    data class ShowToast(val isError: Boolean, val message: UiText) : AccountPersonalEffect
}
