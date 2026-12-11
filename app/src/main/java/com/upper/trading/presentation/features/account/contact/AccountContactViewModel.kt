package com.upper.trading.presentation.features.account.contact

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.CountrySelectionData
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.storage.UserSessionDataStorage
import com.upper.trading.domain.usecase.country.GetCountryUseCase
import com.upper.trading.domain.usecase.country.SearchCountryUseCase
import com.upper.trading.domain.usecase.profile.GetProfileUseCase
import com.upper.trading.domain.usecase.profile.UpdateProfileUseCase
import com.upper.trading.domain.validator.UserCredentialValidator
import com.upper.trading.presentation.base.BaseViewModel
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.features.auth.signin.toDialCodeIntOrDefault
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.OtpFlowType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountContactViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val getCountryUseCase: GetCountryUseCase,
    private val searchCountryUseCase: SearchCountryUseCase,
    private val validator: UserCredentialValidator,
    private val userSessionDataStorage: UserSessionDataStorage
) : BaseViewModel<AccountContactState, AccountContactIntent, AccountContactEffect>(
    initialState = AccountContactState(isInitialLoading = true)
) {
    private var initialContactSnapshot: String? = null

    init {
        val cachedProfile = getProfileUseCase.getCachedSync()
        if (cachedProfile != null) {
            applyProfilePrefill(
                profile = cachedProfile,
                countries = getCountryUseCase.getCountriesSync(),
                defaultCountry = getCountryUseCase.getDefaultCountrySync(),
                countryData = null
            )
            viewModelScope.launch {
                val countryData = getCountryUseCase()
                setState {
                    copy(country = country.copy(pickerData = countryData.pickerData))
                }
            }
        } else {
            loadInitialContactMode()
        }
    }

    private fun loadInitialContactMode() {
        viewModelScope.launch {
            val countryData = getCountryUseCase()
            val profile = getProfileUseCase.observeCached().firstOrNull()
                ?: getProfileUseCase().getOrNull()

            applyProfilePrefill(
                profile = profile,
                countries = countryData.pickerData.groupedCountries.values.flatten(),
                defaultCountry = countryData.defaultCountry,
                countryData = countryData
            )
        }
    }

    private fun applyProfilePrefill(
        profile: UserProfile?,
        countries: List<Country>,
        defaultCountry: Country,
        countryData: CountrySelectionData?
    ) {
        val existingEmail = profile?.email?.trim().orEmpty()
        val existingPhone = profile?.phoneNumber?.trim().orEmpty()

        val targetMode = when (profile?.verifiedContactChannel) {
            OtpChannel.Email -> AuthInputMode.EMAIL
            OtpChannel.Sms -> AuthInputMode.PHONE
            null -> when {
                existingEmail.isEmpty() && existingPhone.isEmpty() -> AuthInputMode.EMAIL
                existingEmail.isNotEmpty() && existingPhone.isEmpty() -> AuthInputMode.PHONE
                existingEmail.isEmpty() && existingPhone.isNotEmpty() -> AuthInputMode.EMAIL
                else -> AuthInputMode.PHONE
            }
        }

        val resolvedCountryData =
            countryData ?: CountrySelectionData(defaultCountry = defaultCountry)

        when (targetMode) {
            AuthInputMode.EMAIL if existingEmail.isNotEmpty() -> {
                initialContactSnapshot = existingEmail
                val emailRes = validator.validateEmail(existingEmail, isSubmit = false)
                updateContactState {
                    copy(
                        inputMode = targetMode,
                        country = resolvedCountryData,
                        email = existingEmail,
                        isEmailValid = emailRes.successful,
                        emailError = emailRes.errorMessage,
                        isInitialLoading = false
                    )
                }
            }
            AuthInputMode.PHONE if existingPhone.isNotEmpty() -> {
                val (matchedCountry, localPhone) = splitPhoneAndCountry(
                    fullPhone = existingPhone,
                    countries = countries,
                    fallback = defaultCountry
                )
                initialContactSnapshot = existingPhone
                val phoneRes = validator.validatePhone(localPhone, isSubmit = false)
                updateContactState {
                    copy(
                        inputMode = targetMode,
                        country = resolvedCountryData.copy(defaultCountry = matchedCountry),
                        phoneNumber = localPhone,
                        isPhoneValid = phoneRes.successful && localPhone.isNotBlank(),
                        phoneError = if (localPhone.isEmpty()) null else phoneRes.errorMessage,
                        isInitialLoading = false
                    )
                }
            }
            else -> {
                updateContactState {
                    copy(
                        inputMode = targetMode,
                        country = resolvedCountryData,
                        isInitialLoading = false
                    )
                }
            }
        }
    }

    override fun onIntent(intent: AccountContactIntent) {
        when (intent) {
            is AccountContactIntent.OnEmailChanged -> {
                val result =
                    validator.validateEmail(intent.input, isSubmit = currentState.hasSubmitted)
                updateContactState {
                    copy(
                        email = intent.input,
                        emailError = result.errorMessage,
                        isEmailValid = result.successful && intent.input.isNotBlank()
                    )
                }
            }

            is AccountContactIntent.OnPhoneChanged -> {
                val digits = intent.input.filter { it.isDigit() }
                val result = validator.validatePhone(digits, isSubmit = currentState.hasSubmitted)
                updateContactState {
                    copy(
                        phoneNumber = digits,
                        phoneError = result.errorMessage,
                        isPhoneValid = result.successful && digits.isNotBlank()
                    )
                }
            }

            AccountContactIntent.ToggleCountryBottomSheetVisibility -> {
                val nextVisible = !currentState.isShowCountryBottomSheet
                setState {
                    copy(
                        isShowCountryBottomSheet = nextVisible,
                        isCountryLoading = nextVisible && country.pickerData.groupedCountries.isEmpty()
                    )
                }
                if (!nextVisible) {
                    onSearchCountry("")
                }
            }

            is AccountContactIntent.SelectedCountry -> {
                updateContactState {
                    copy(
                        country = country.copy(defaultCountry = intent.country),
                        isShowCountryBottomSheet = false
                    )
                }
            }

            is AccountContactIntent.OnSearchCountry -> onSearchCountry(intent.query)

            AccountContactIntent.Submit -> submitContact()

            is AccountContactIntent.Exit -> {
                sendEffect(
                    if (intent.isClose) AccountContactEffect.NavigateClose
                    else AccountContactEffect.NavigateBack
                )
            }
        }
    }

    private fun onSearchCountry(query: String) {
        viewModelScope.launch {
            val grouped = searchCountryUseCase(query).toImmutableMap()
            setState {
                copy(
                    country = country.copy(
                        pickerData = country.pickerData.copy(groupedCountries = grouped)
                    ),
                    isCountryLoading = false
                )
            }
        }
    }

    private fun submitContact() {
        val state = currentState
        if (state.isLoading || state.isInitialLoading) return

        val validationResult = when (state.inputMode) {
            AuthInputMode.EMAIL -> validator.validateEmail(state.email, isSubmit = true)
            AuthInputMode.PHONE -> validator.validatePhone(state.phoneNumber, isSubmit = true)
        }

        setState {
            copy(
                hasSubmitted = true,
                emailError = if (inputMode == AuthInputMode.EMAIL) validationResult.errorMessage else null,
                phoneError = if (inputMode == AuthInputMode.PHONE) validationResult.errorMessage else null,
                isEmailValid = if (inputMode == AuthInputMode.EMAIL) validationResult.successful else isEmailValid,
                isPhoneValid = if (inputMode == AuthInputMode.PHONE) validationResult.successful else isPhoneValid
            )
        }

        if (!validationResult.successful) {
            val errorMsg =
                validationResult.errorMessage ?: UiText.StringResource(R.string.error_invalid_input)
            sendEffect(AccountContactEffect.ShowToast(isError = true, message = errorMsg))
            return
        }

        val contactValue = state.formattedContactValue()
        val otpKey = state.toOtpNavKey()
        if (initialContactSnapshot == contactValue) {
            viewModelScope.launch {
                val alreadyConfirmed =
                    userSessionDataStorage.hasCompletedContactStep.firstOrNull() == true
                if (alreadyConfirmed) {
                    sendEffect(AccountContactEffect.NavigateNext)
                } else {
                    sendEffect(AccountContactEffect.NavigateToOtp(otpKey))
                }
            }
            return
        }

        val params = when (state.inputMode) {
            AuthInputMode.EMAIL -> UpdateProfileParams(email = contactValue)
            AuthInputMode.PHONE -> UpdateProfileParams(phoneNumber = contactValue)
        }

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            updateProfileUseCase(params).fold(
                onSuccess = {
                    initialContactSnapshot = contactValue
                    userSessionDataStorage.setHasCompletedContactStep(false)
                    updateContactState { copy(isLoading = false) }
                    sendEffect(AccountContactEffect.NavigateToOtp(otpKey))
                },
                onFailure = { error ->
                    setState { copy(isLoading = false) }
                    val errorMsg = error.message?.takeIf { it.isNotBlank() }
                        ?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(R.string.error_generic)
                    sendEffect(AccountContactEffect.ShowToast(isError = true, message = errorMsg))
                }
            )
        }
    }

    private fun AccountContactState.toOtpNavKey(): AuthNavKey.Otp = AuthNavKey.Otp(
        inputMode = inputMode,
        email = email.trim(),
        phoneNumber = phoneNumber.trim(),
        dialCode = country.defaultCountry.dialCode.toDialCodeIntOrDefault(),
        flowType = OtpFlowType.ACCOUNT_CONTACT,
        autoSendOtp = false
    )

    private fun updateContactState(
        reducer: AccountContactState.() -> AccountContactState
    ) {
        setState {
            val next = reducer()
            val hasUnsaved = initialContactSnapshot?.let {
                it != next.formattedContactValue()
            } ?: next.hasAnyInput
            next.copy(hasUnsavedInput = hasUnsaved)
        }
    }

    private fun AccountContactState.formattedContactValue(): String = when (inputMode) {
        AuthInputMode.EMAIL -> email.trim()
        AuthInputMode.PHONE -> "${country.defaultCountry.dialCode}${phoneNumber.trim()}"
    }

    private fun splitPhoneAndCountry(
        fullPhone: String,
        countries: List<Country>,
        fallback: Country
    ): Pair<Country, String> {
        val matched = countries
            .sortedByDescending { it.dialCode.length }
            .firstOrNull { fullPhone.startsWith(it.dialCode) }
        return if (matched != null) {
            matched to fullPhone.removePrefix(matched.dialCode).filter { it.isDigit() }
        } else {
            fallback to fullPhone.filter { it.isDigit() }
        }
    }
}
