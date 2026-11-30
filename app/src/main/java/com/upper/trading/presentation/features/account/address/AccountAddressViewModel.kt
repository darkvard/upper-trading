package com.upper.trading.presentation.features.account.address

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.usecase.country.GetCountryUseCase
import com.upper.trading.domain.usecase.country.SearchCountryUseCase
import com.upper.trading.domain.usecase.profile.UpdateAddressUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountAddressViewModel @Inject constructor(
    private val updateAddressUseCase: UpdateAddressUseCase,
    private val getCountryUseCase: GetCountryUseCase,
    private val searchCountryUseCase: SearchCountryUseCase
) : BaseViewModel<AccountAddressState, AccountAddressIntent, AccountAddressEffect>(
    initialState = AccountAddressState()
) {
    init {
        viewModelScope.launch {
            val countryData = getCountryUseCase()
            setState { copy(country = countryData) }
        }
    }

    override fun onIntent(intent: AccountAddressIntent) {
        when (intent) {
            AccountAddressIntent.ToggleCountryBottomSheetVisibility -> {
                setState { copy(isShowCountryBottomSheet = !isShowCountryBottomSheet) }
            }

            is AccountAddressIntent.SelectedCountry -> {
                setState {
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
                setState { copy(city = intent.input, cityError = error, isCityValid = isValid) }
            }

            is AccountAddressIntent.OnAddressLineChanged -> {
                val trimmed = intent.input.trim()
                val isValid = trimmed.length >= MIN_ADDRESS_LENGTH
                val error = if (intent.input.isNotEmpty() && !isValid) {
                    UiText.StringResource(R.string.error_invalid_address_line)
                } else null
                setState {
                    copy(addressLine = intent.input, addressLineError = error, isAddressLineValid = isValid)
                }
            }

            is AccountAddressIntent.OnPostcodeChanged -> {
                val trimmed = intent.input.trim()
                val isValid = POSTCODE_REGEX.matches(trimmed)
                val error = if (intent.input.isNotEmpty() && !isValid) {
                    UiText.StringResource(R.string.error_invalid_postcode)
                } else null
                setState {
                    copy(postcode = intent.input, postcodeError = error, isPostcodeValid = isValid)
                }
            }

            AccountAddressIntent.Submit -> submitAddress()
        }
    }

    private fun submitAddress() {
        if (!currentState.isContinueEnabled) return

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            updateAddressUseCase(
                UserAddress(
                    addressLine = currentState.addressLine.trim(),
                    city = currentState.city.trim(),
                    postcode = currentState.postcode.trim(),
                    countryCode = currentState.country.defaultCountry.code
                )
            ).onSuccess {
                setState { copy(isLoading = false) }
                sendEffect(AccountAddressEffect.NavigateNext)
            }.onFailure { error ->
                setState { copy(isLoading = false) }
                sendEffect(
                    AccountAddressEffect.ShowToast(
                        isError = true,
                        message = UiText.DynamicString(error.message.orEmpty())
                    )
                )
            }
        }
    }

    private companion object {
        const val MIN_CITY_LENGTH = 2
        const val MIN_ADDRESS_LENGTH = 4
        val POSTCODE_REGEX = Regex("^[A-Za-z0-9\\s-]{3,12}$")
    }
}
