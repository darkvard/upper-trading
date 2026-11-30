package com.upper.trading.presentation.features.account.address

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.usecase.country.GetCountryUseCase
import com.upper.trading.domain.usecase.country.SearchCountryUseCase
import com.upper.trading.domain.usecase.profile.GetProfileUseCase
import com.upper.trading.domain.usecase.profile.UpdateAddressUseCase
import com.upper.trading.domain.usecase.profile.UpdateProfileUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountAddressViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val updateAddressUseCase: UpdateAddressUseCase,
    private val getCountryUseCase: GetCountryUseCase,
    private val searchCountryUseCase: SearchCountryUseCase
) : BaseViewModel<AccountAddressState, AccountAddressIntent, AccountAddressEffect>(
    initialState = AccountAddressState()
) {
    private var initialAddressSnapshot: UserAddress? = null

    init {
        viewModelScope.launch {
            val profile = getProfileUseCase.observeCached().firstOrNull()
            val isCompletedProfile = profile?.isPersonalAndAddressCompleted == true
            if (isCompletedProfile) {
                setState { copy(isInitialLoading = true) }
            }

            val countryData = getCountryUseCase()
            val savedAddress = if (isCompletedProfile) profile.address else null

            val matchedCountry = savedAddress?.let { addr ->
                countryData.pickerData.groupedCountries.values
                    .asSequence()
                    .flatten()
                    .firstOrNull { it.code.equals(addr.countryCode, ignoreCase = true) }
            } ?: countryData.defaultCountry

            if (savedAddress != null) {
                initialAddressSnapshot = UserAddress(
                    addressLine = savedAddress.addressLine.trim(),
                    city = savedAddress.city.trim(),
                    postcode = savedAddress.postcode.trim(),
                    countryCode = matchedCountry.code
                )
            }

            updateAddressState {
                if (savedAddress == null) {
                    copy(country = countryData)
                } else {
                    copy(
                        country = countryData.copy(defaultCountry = matchedCountry),
                        city = savedAddress.city,
                        isCityValid = savedAddress.city.trim().length >= MIN_CITY_LENGTH,
                        addressLine = savedAddress.addressLine,
                        isAddressLineValid = savedAddress.addressLine.trim().length >= MIN_ADDRESS_LENGTH,
                        postcode = savedAddress.postcode,
                        isPostcodeValid = POSTCODE_REGEX.matches(savedAddress.postcode.trim()),
                        isInitialLoading = false
                    )
                }
            }
        }
    }

    override fun onIntent(intent: AccountAddressIntent) {
        when (intent) {
            AccountAddressIntent.ToggleCountryBottomSheetVisibility -> {
                val nextVisible = !currentState.isShowCountryBottomSheet
                setState {
                    copy(
                        isShowCountryBottomSheet = nextVisible,
                        isCountryLoading = nextVisible && country.pickerData.groupedCountries.isEmpty()
                    )
                }
            }

            is AccountAddressIntent.SelectedCountry -> {
                updateAddressState {
                    copy(
                        country = country.copy(defaultCountry = intent.country),
                        isShowCountryBottomSheet = false
                    )
                }
            }

            is AccountAddressIntent.OnSearchCountry -> {
                viewModelScope.launch {
                    val grouped = searchCountryUseCase(intent.query).toImmutableMap()
                    setState {
                        copy(
                            country = country.copy(
                                pickerData = country.pickerData.copy(groupedCountries = grouped)
                            )
                        )
                    }
                }
            }

            is AccountAddressIntent.OnCityChanged -> {
                val trimmed = intent.input.trim()
                val isValid = trimmed.length >= MIN_CITY_LENGTH
                val error = if (intent.input.isNotEmpty() && !isValid) {
                    UiText.StringResource(R.string.error_invalid_city)
                } else null
                updateAddressState { copy(city = intent.input, cityError = error, isCityValid = isValid) }
            }

            is AccountAddressIntent.OnAddressLineChanged -> {
                val trimmed = intent.input.trim()
                val isValid = trimmed.length >= MIN_ADDRESS_LENGTH
                val error = if (intent.input.isNotEmpty() && !isValid) {
                    UiText.StringResource(R.string.error_invalid_address_line)
                } else null
                updateAddressState {
                    copy(addressLine = intent.input, addressLineError = error, isAddressLineValid = isValid)
                }
            }

            is AccountAddressIntent.OnPostcodeChanged -> {
                val trimmed = intent.input.trim()
                val isValid = POSTCODE_REGEX.matches(trimmed)
                val error = if (intent.input.isNotEmpty() && !isValid) {
                    UiText.StringResource(R.string.error_invalid_postcode)
                } else null
                updateAddressState {
                    copy(postcode = intent.input, postcodeError = error, isPostcodeValid = isValid)
                }
            }

            AccountAddressIntent.Submit -> submitAddress()

            AccountAddressIntent.Close -> clearPartialProfileAndClose()
        }
    }

    private fun clearPartialProfileAndClose() {
        viewModelScope.launch {
            val profile = getProfileUseCase.observeCached().firstOrNull()
            if (profile?.hasPartialPersonalInfo == true) {
                setState { copy(isLoading = true) }
                updateProfileUseCase(
                    UpdateProfileParams(
                        fullName = "",
                        username = "",
                        dateOfBirth = ""
                    )
                )
                setState { copy(isLoading = false) }
            }
            sendEffect(AccountAddressEffect.NavigateClose)
        }
    }

    private fun submitAddress() {
        if (!currentState.isContinueEnabled) return

        val address = currentState.toUserAddress()
        if (initialAddressSnapshot == address) {
            sendEffect(AccountAddressEffect.NavigateNext)
            return
        }

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            updateAddressUseCase(address).fold(
                onSuccess = {
                    initialAddressSnapshot = address
                    updateAddressState { copy(isLoading = false) }
                    sendEffect(AccountAddressEffect.NavigateNext)
                },
                onFailure = { error ->
                    setState { copy(isLoading = false) }
                    sendEffect(
                        AccountAddressEffect.ShowToast(
                            isError = true,
                            message = UiText.DynamicString(error.message.orEmpty())
                        )
                    )
                }
            )
        }
    }

    private fun updateAddressState(
        reducer: AccountAddressState.() -> AccountAddressState
    ) {
        setState {
            val next = reducer()
            val hasUnsaved = initialAddressSnapshot?.let { it != next.toUserAddress() } ?: next.hasAnyInput
            next.copy(hasUnsavedInput = hasUnsaved)
        }
    }

    private fun AccountAddressState.toUserAddress(): UserAddress = UserAddress(
        addressLine = addressLine.trim(),
        city = city.trim(),
        postcode = postcode.trim(),
        countryCode = country.defaultCountry.code
    )

    private companion object {
        const val MIN_CITY_LENGTH = 2
        const val MIN_ADDRESS_LENGTH = 4
        val POSTCODE_REGEX = Regex("^[A-Za-z0-9\\s-]{3,12}$")
    }
}
