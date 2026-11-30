package com.upper.trading.presentation.features.account.address

import androidx.compose.runtime.Immutable
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.CountrySelectionData
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState

@Immutable
data class AccountAddressState(
    val country: CountrySelectionData = CountrySelectionData(),
    val city: String = "",
    val addressLine: String = "",
    val postcode: String = "",
    val isShowCountryBottomSheet: Boolean = false,
    val isCountryLoading: Boolean = false,
    val isInitialLoading: Boolean = false,
    val isLoading: Boolean = false,
    val isCityValid: Boolean = false,
    val isAddressLineValid: Boolean = false,
    val isPostcodeValid: Boolean = false,
    val cityError: UiText? = null,
    val addressLineError: UiText? = null,
    val postcodeError: UiText? = null,
    val hasUnsavedInput: Boolean = false
) : UiState {
    val isContinueEnabled: Boolean
        get() = !isLoading && isCityValid && isAddressLineValid && isPostcodeValid

    val hasAnyInput: Boolean
        get() = city.isNotBlank() || addressLine.isNotBlank() || postcode.isNotBlank()
}

sealed interface AccountAddressIntent : UiIntent {
    data object ToggleCountryBottomSheetVisibility : AccountAddressIntent
    data class SelectedCountry(val country: Country) : AccountAddressIntent
    data class OnSearchCountry(val query: String) : AccountAddressIntent
    data class OnCityChanged(val input: String) : AccountAddressIntent
    data class OnAddressLineChanged(val input: String) : AccountAddressIntent
    data class OnPostcodeChanged(val input: String) : AccountAddressIntent
    data object Submit : AccountAddressIntent
    data object Close : AccountAddressIntent
}

sealed interface AccountAddressEffect : UiEffect {
    data object NavigateNext : AccountAddressEffect
    data object NavigateClose : AccountAddressEffect
    data class ShowToast(val isError: Boolean, val message: UiText) : AccountAddressEffect
}
