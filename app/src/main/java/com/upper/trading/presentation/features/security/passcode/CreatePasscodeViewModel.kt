package com.upper.trading.presentation.features.security.passcode

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.usecase.security.CreatePasscodeUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePasscodeViewModel @Inject constructor(
    private val createPasscodeUseCase: CreatePasscodeUseCase
) : BaseViewModel<CreatePasscodeState, CreatePasscodeIntent, CreatePasscodeEffect>(
    initialState = CreatePasscodeState()
) {
    private var resetJob: Job? = null

    override fun onIntent(intent: CreatePasscodeIntent) {
        when (intent) {
            is CreatePasscodeIntent.OnDigitsChanged -> handleDigitsChanged(intent.digits)
            CreatePasscodeIntent.BackToCreateStep -> {
                resetJob?.cancel()
                setState {
                    copy(
                        step = PasscodeSetupStep.CREATE,
                        digits = persistentListOf(),
                        firstPasscode = "",
                        isValid = null,
                        errorMessage = null
                    )
                }
            }
        }
    }

    private fun handleDigitsChanged(newDigits: ImmutableList<Int>) {
        if (currentState.isLoading) return
        resetJob?.cancel()

        setState {
            copy(
                digits = newDigits,
                isValid = null,
                errorMessage = if (newDigits.isNotEmpty()) null else errorMessage
            )
        }

        if (newDigits.size < PASSCODE_LENGTH) return

        val entered = newDigits.joinToString("")
        when (currentState.step) {
            PasscodeSetupStep.CREATE -> {
                resetJob = resetJob.launchDebounced(delayMs = STEP_TRANSITION_DELAY_MS) {
                    setState {
                        copy(
                            step = PasscodeSetupStep.CONFIRM,
                            firstPasscode = entered,
                            digits = persistentListOf(),
                            isValid = null,
                            errorMessage = null
                        )
                    }
                }
            }

            PasscodeSetupStep.CONFIRM -> {
                if (entered == currentState.firstPasscode) {
                    submitPasscode(entered)
                } else {
                    setState {
                        copy(
                            isValid = false,
                            errorMessage = UiText.StringResource(R.string.error_passcode_mismatch)
                        )
                    }
                    resetJob = resetJob.launchDebounced(delayMs = MISMATCH_RESET_DELAY_MS) {
                        setState {
                            copy(digits = persistentListOf(), isValid = null)
                        }
                    }
                }
            }
        }
    }

    private fun submitPasscode(passcode: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true, isValid = true) }
            createPasscodeUseCase(passcode)
                .onSuccess {
                    // Reset to clean CREATE step so pressing Back from the next screen starts fresh.
                    setState { CreatePasscodeState() }
                    sendEffect(CreatePasscodeEffect.NavigateNext)
                }
                .onFailure { error ->
                    setState {
                        copy(
                            isLoading = false,
                            isValid = false,
                            digits = persistentListOf(),
                            errorMessage = UiText.DynamicString(error.message.orEmpty())
                        )
                    }
                    sendEffect(
                        CreatePasscodeEffect.ShowToast(
                            isError = true,
                            message = UiText.DynamicString(error.message.orEmpty())
                        )
                    )
                }
        }
    }

    private companion object {
        const val PASSCODE_LENGTH = 4
        const val STEP_TRANSITION_DELAY_MS = 150L
        const val MISMATCH_RESET_DELAY_MS = 700L
    }
}
