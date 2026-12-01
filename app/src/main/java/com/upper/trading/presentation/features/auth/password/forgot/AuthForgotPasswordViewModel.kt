package com.upper.trading.presentation.features.auth.password.forgot

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.OtpPurpose
import com.upper.trading.domain.usecase.auth.SendOtpUseCase
import com.upper.trading.domain.usecase.country.GetCountryUseCase
import com.upper.trading.domain.usecase.country.SearchCountryUseCase
import com.upper.trading.domain.validator.UserCredentialValidator
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.features.auth.signin.toDialCodeIntOrDefault
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.OtpFlowType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthForgotPasswordViewModel @Inject constructor(
    private val validator: UserCredentialValidator,
    private val getCountryUseCase: GetCountryUseCase,
    private val searchCountryUseCase: SearchCountryUseCase,
    private val sendOtpUseCase: SendOtpUseCase,
) : BaseViewModel<AuthForgotPasswordState, AuthForgotPasswordIntent, AuthForgotPasswordEffect>(
    initialState = AuthForgotPasswordState()
) {
    private var emailValidationJob: Job? = null
    private var phoneValidationJob: Job? = null

    companion object {
        private const val TYPING_DEBOUNCE_MS = 450L
    }

    init {
        viewModelScope.launch {
            val countryData = getCountryUseCase()
            setState { copy(country = countryData) }
        }
    }

    override fun onIntent(intent: AuthForgotPasswordIntent) {
        when (intent) {
            is AuthForgotPasswordIntent.ToggleInputMode -> {
                cancelJobs(emailValidationJob, phoneValidationJob)
                setState { copy(inputMode = intent.mode) }
            }

            is AuthForgotPasswordIntent.OnEmailChanged -> {
                setState { copy(email = intent.input) }
                emailValidationJob = emailValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                    val result = validator.validateEmail(intent.input, isSubmit = currentState.hasSubmitted)
                    setState { copy(emailError = result.errorMessage, isEmailValid = result.successful) }
                }
            }

            is AuthForgotPasswordIntent.OnPhoneNumberChanged -> {
                setState { copy(phoneNumber = intent.input) }
                phoneValidationJob = phoneValidationJob.launchDebounced(TYPING_DEBOUNCE_MS) {
                    val result = validator.validatePhone(intent.input, isSubmit = currentState.hasSubmitted)
                    setState { copy(phoneError = result.errorMessage, isPhoneNumberValid = result.successful) }
                }
            }

            is AuthForgotPasswordIntent.SelectedCountry -> {
                setState {
                    copy(
                        country = country.copy(defaultCountry = intent.country),
                        isShowCountryBottomSheet = false
                    )
                }
            }

            is AuthForgotPasswordIntent.OnSearchCountry -> {
                viewModelScope.launch {
                    val filtered = searchCountryUseCase(intent.query)
                    setState {
                        copy(
                            country = country.copy(
                                pickerData = country.pickerData.copy(
                                    groupedCountries = filtered.toPersistentMap()
                                )
                            )
                        )
                    }
                }
            }

            AuthForgotPasswordIntent.ToggleCountryBottomSheetVisibility -> {
                val nextVisible = !currentState.isShowCountryBottomSheet
                setState { copy(isShowCountryBottomSheet = nextVisible) }
                if (!nextVisible) {
                    viewModelScope.launch {
                        val reset = searchCountryUseCase("")
                        setState {
                            copy(
                                country = country.copy(
                                    pickerData = country.pickerData.copy(
                                        groupedCountries = reset.toPersistentMap()
                                    )
                                )
                            )
                        }
                    }
                }
            }

            AuthForgotPasswordIntent.SendCode -> onSendOtp()

            AuthForgotPasswordIntent.SignIn -> sendEffect(AuthForgotPasswordEffect.NavigateSignIn)
        }
    }

    private fun onSendOtp() {
        val state = currentState
        setState { copy(hasSubmitted = true) }

        val validationResult = if (state.inputMode == AuthInputMode.EMAIL) {
            validator.validateEmail(state.email, isSubmit = true)
        } else {
            validator.validatePhone(state.phoneNumber, isSubmit = true)
        }

        if (state.inputMode == AuthInputMode.EMAIL) {
            setState { copy(emailError = validationResult.errorMessage, isEmailValid = validationResult.successful) }
        } else {
            setState { copy(phoneError = validationResult.errorMessage, isPhoneNumberValid = validationResult.successful) }
        }

        if (!validationResult.successful) {
            val errorMsg = validationResult.errorMessage ?: UiText.StringResource(R.string.error_invalid_input)
            sendEffect(AuthForgotPasswordEffect.ShowToast(isError = true, message = errorMsg))
            return
        }

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            val result = sendOtpUseCase(
                channel = state.inputMode.getOtpChannel(),
                destination = state.destination,
                purpose = OtpPurpose.RESET_PASSWORD
            )

            result.fold(
                onSuccess = {
                    setState { copy(isLoading = false) }
                    sendEffect(
                        AuthForgotPasswordEffect.ShowToast(
                            isError = false,
                            message = UiText.StringResource(R.string.otp_code_sent)
                        )
                    )
                    val dialCodeInt = state.country.defaultCountry.dialCode.toDialCodeIntOrDefault()
                    sendEffect(
                        AuthForgotPasswordEffect.NavigateOtp(
                            otp = AuthNavKey.Otp(
                                inputMode = state.inputMode,
                                email = state.email,
                                phoneNumber = state.phoneNumber,
                                dialCode = dialCodeInt,
                                flowType = OtpFlowType.FORGOT_PASSWORD,
                                autoSendOtp = true
                            )
                        )
                    )
                },
                onFailure = { error ->
                    setState { copy(isLoading = false) }
                    sendEffect(
                        AuthForgotPasswordEffect.ShowToast(
                            isError = true,
                            message = error.message?.takeIf { it.isNotBlank() }
                                ?.let { UiText.DynamicString(it) }
                                ?: UiText.StringResource(R.string.error_generic)
                        )
                    )
                }
            )
        }
    }
}
