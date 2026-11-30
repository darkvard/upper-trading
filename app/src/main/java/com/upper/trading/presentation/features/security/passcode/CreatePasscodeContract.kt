package com.upper.trading.presentation.features.security.passcode

import androidx.compose.runtime.Immutable
import com.upper.trading.core.utils.UiText
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

enum class PasscodeSetupStep {
    CREATE,
    CONFIRM
}

@Immutable
data class CreatePasscodeState(
    val step: PasscodeSetupStep = PasscodeSetupStep.CREATE,
    val digits: ImmutableList<Int> = persistentListOf(),
    val firstPasscode: String = "",
    val isValid: Boolean? = null,
    val errorMessage: UiText? = null,
    val isLoading: Boolean = false
) : UiState {
    val hasUnsavedInput: Boolean
        get() = step == PasscodeSetupStep.CONFIRM || digits.isNotEmpty()
}

sealed interface CreatePasscodeIntent : UiIntent {
    data class OnDigitsChanged(val digits: ImmutableList<Int>) : CreatePasscodeIntent
    data object BackToCreateStep : CreatePasscodeIntent
}

sealed interface CreatePasscodeEffect : UiEffect {
    data object NavigateNext : CreatePasscodeEffect
    data class ShowToast(val isError: Boolean, val message: UiText) : CreatePasscodeEffect
}
