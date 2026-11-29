package com.upper.trading.presentation.features.auth.password.create

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.ActionTokenExpiredException
import com.upper.trading.domain.usecase.auth.ResetPasswordUseCase
import com.upper.trading.domain.validator.UserCredentialValidator
import com.upper.trading.presentation.base.BaseViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = AuthCreateNewPasswordViewModel.Factory::class)
class AuthCreateNewPasswordViewModel @AssistedInject constructor(
    @Assisted private val actionToken: String,
    private val validator: UserCredentialValidator,
    private val resetPasswordUseCase: ResetPasswordUseCase
) : BaseViewModel<AuthCreatePasswordState, AuthCreateNewPasswordIntent, AuthCreateNewPasswordEffect>(
    initialState = AuthCreatePasswordState(actionToken = actionToken)
) {
    @AssistedFactory
    interface Factory {
        fun create(actionToken: String): AuthCreateNewPasswordViewModel
    }
    private var newPasswordValidationJob: Job? = null
    private var confirmPasswordValidationJob: Job? = null

    companion object {
        private const val TYPING_DEBOUNCE_MS = 450L
    }

    override fun onIntent(intent: AuthCreateNewPasswordIntent) {
        when (intent) {
            AuthCreateNewPasswordIntent.ToggleNewPasswordVisibility -> {
                setState { copy(isNewPasswordHidden = !isNewPasswordHidden) }
            }

            AuthCreateNewPasswordIntent.ToggleConfirmPasswordVisibility -> {
                setState { copy(isConfirmPasswordHidden = !isConfirmPasswordHidden) }
            }

            is AuthCreateNewPasswordIntent.OnNewPasswordChanged -> onNewPasswordChanged(intent.input)

            is AuthCreateNewPasswordIntent.OnConfirmPasswordChanged -> onConfirmPasswordChanged(intent.input)

            AuthCreateNewPasswordIntent.ResetPassword -> onResetPassword()
        }
    }

    private fun onNewPasswordChanged(input: String) {
        val currentConfirm = currentState.confirmPassword
        setState {
            copy(newPassword = input).updatePasswordCriteria(
                newPassword = input,
                confirmPassword = currentConfirm
            )
        }

        newPasswordValidationJob = newPasswordValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
            val result = validator.validatePassword(input, isSubmit = currentState.hasSubmitted)
            setState { copy(errorNewPassword = result.errorMessage, isNewPasswordValid = result.successful) }
        }

        if (currentConfirm.isNotEmpty() || currentState.hasSubmitted) {
            confirmPasswordValidationJob = confirmPasswordValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                val confirmResult = validator.validateConfirmPassword(
                    password = input,
                    confirmPassword = currentState.confirmPassword,
                    isSubmit = currentState.hasSubmitted
                )
                setState {
                    copy(
                        errorConfirmPassword = confirmResult.errorMessage,
                        isConfirmPasswordValid = confirmResult.successful
                    )
                }
            }
        }
    }

    private fun onConfirmPasswordChanged(input: String) {
        val currentNew = currentState.newPassword
        setState {
            copy(confirmPassword = input).updatePasswordCriteria(
                newPassword = currentNew,
                confirmPassword = input
            )
        }

        confirmPasswordValidationJob = confirmPasswordValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
            val result = validator.validateConfirmPassword(
                password = currentState.newPassword,
                confirmPassword = input,
                isSubmit = currentState.hasSubmitted
            )
            setState {
                copy(
                    errorConfirmPassword = result.errorMessage,
                    isConfirmPasswordValid = result.successful
                )
            }
        }
    }

    /** Updates all 4 password criteria flags by checking both new and confirm password inputs. */
    private fun AuthCreatePasswordState.updatePasswordCriteria(
        newPassword: String,
        confirmPassword: String
    ): AuthCreatePasswordState = copy(
        isMinLengthValid = validator.hasMinLength(newPassword) && validator.hasMinLength(confirmPassword),
        isFirstLetterUppercaseValid = validator.hasFirstLetterUppercase(newPassword) && validator.hasFirstLetterUppercase(confirmPassword),
        isIncludeNumberValid = validator.hasNumber(newPassword) && validator.hasNumber(confirmPassword),
        isIncludeSpecialCharValid = validator.hasSpecialChar(newPassword) && validator.hasSpecialChar(confirmPassword)
    )

    private fun onResetPassword() {
        val state = currentState
        setState { copy(hasSubmitted = true) }

        val newPassResult = validator.validatePassword(state.newPassword, isSubmit = true)
        val confirmPassResult = validator.validateConfirmPassword(
            password = state.newPassword,
            confirmPassword = state.confirmPassword,
            isSubmit = true
        )

        setState {
            copy(
                errorNewPassword = newPassResult.errorMessage,
                isNewPasswordValid = newPassResult.successful,
                errorConfirmPassword = confirmPassResult.errorMessage,
                isConfirmPasswordValid = confirmPassResult.successful
            )
        }

        if (!newPassResult.successful || !confirmPassResult.successful) {
            val errorMsg = newPassResult.errorMessage ?: confirmPassResult.errorMessage
                ?: UiText.StringResource(R.string.error_invalid_input)
            sendEffect(AuthCreateNewPasswordEffect.ShowToast(isError = true, message = errorMsg))
            return
        }

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            val result = resetPasswordUseCase(
                actionToken = state.actionToken,
                newPassword = state.newPassword
            )

            result.fold(
                onSuccess = {
                    setState { copy(isLoading = false) }
                    sendEffect(
                        AuthCreateNewPasswordEffect.ShowToast(
                            isError = false,
                            message = UiText.StringResource(R.string.password_reset_success)
                        )
                    )
                    sendEffect(AuthCreateNewPasswordEffect.NavigateNextScreen)
                },
                onFailure = { error ->
                    setState { copy(isLoading = false) }
                    val errorMsg = when (error) {
                        is ActionTokenExpiredException -> UiText.StringResource(R.string.error_otp_session_expired)
                        else -> error.message?.takeIf { it.isNotBlank() }
                            ?.let { UiText.DynamicString(it) }
                            ?: UiText.StringResource(R.string.error_generic)
                    }
                    sendEffect(
                        AuthCreateNewPasswordEffect.ShowToast(
                            isError = true,
                            message = errorMsg
                        )
                    )
                }
            )
        }
    }
}
