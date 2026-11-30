package com.upper.trading.presentation.features.account.personal

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.usecase.profile.UpdateProfileUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class AccountPersonalViewModel @Inject constructor(
    private val updateProfileUseCase: UpdateProfileUseCase
) : BaseViewModel<AccountPersonalState, AccountPersonalIntent, AccountPersonalEffect>(
    initialState = AccountPersonalState()
) {
    override fun onIntent(intent: AccountPersonalIntent) {
        when (intent) {
            is AccountPersonalIntent.OnFullNameChanged -> {
                val trimmed = intent.input.trim()
                val isValid = trimmed.length >= MIN_FULL_NAME_LENGTH
                val error = if (intent.input.isNotEmpty() && !isValid) {
                    UiText.StringResource(R.string.error_invalid_full_name)
                } else null
                setState {
                    copy(fullName = intent.input, fullNameError = error, isFullNameValid = isValid)
                }
            }

            is AccountPersonalIntent.OnUsernameChanged -> {
                val normalized = intent.input.trim().removePrefix("@")
                val isValid = USERNAME_REGEX.matches(normalized)
                val error = if (intent.input.isNotEmpty() && !isValid) {
                    UiText.StringResource(R.string.error_invalid_username)
                } else null
                setState {
                    copy(username = intent.input, usernameError = error, isUsernameValid = isValid)
                }
            }

            is AccountPersonalIntent.OnDatePickerSelected -> {
                val localDate = Instant.ofEpochMilli(intent.epochMillis)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate()
                val today = LocalDate.now()
                val maxAdultDate = today.minusYears(MIN_AGE_YEARS)
                val minValidDate = today.minusYears(MAX_AGE_YEARS)
                val isValidAge = !localDate.isAfter(maxAdultDate) && !localDate.isBefore(minValidDate)

                setState {
                    copy(
                        dobDisplay = localDate.format(DISPLAY_DOB_FORMATTER),
                        dobIso = if (isValidAge) localDate.format(ISO_DOB_FORMATTER) else "",
                        selectedDateMillis = intent.epochMillis,
                        dobError = if (isValidAge) null else UiText.StringResource(R.string.error_invalid_dob),
                        isDobValid = isValidAge,
                        isShowDatePicker = false
                    )
                }
            }

            AccountPersonalIntent.ToggleDatePicker -> {
                setState { copy(isShowDatePicker = !isShowDatePicker) }
            }

            AccountPersonalIntent.Submit -> submitPersonalInfo()
        }
    }

    private fun submitPersonalInfo() {
        if (!currentState.isContinueEnabled) return

        val normalizedUsername = "@${currentState.username.trim().removePrefix("@")}"
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            updateProfileUseCase(
                UpdateProfileParams(
                    fullName = currentState.fullName.trim(),
                    username = normalizedUsername,
                    dateOfBirth = currentState.dobIso
                )
            ).onSuccess {
                setState { copy(isLoading = false) }
                sendEffect(AccountPersonalEffect.NavigateNext)
            }.onFailure { error ->
                setState { copy(isLoading = false) }
                sendEffect(
                    AccountPersonalEffect.ShowToast(
                        isError = true,
                        message = UiText.DynamicString(error.message.orEmpty())
                    )
                )
            }
        }
    }

    private companion object {
        const val MIN_FULL_NAME_LENGTH = 2
        const val MIN_AGE_YEARS = 18L
        const val MAX_AGE_YEARS = 120L
        val USERNAME_REGEX = Regex("^[A-Za-z0-9._]{3,30}$")
        val DISPLAY_DOB_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy")
        val ISO_DOB_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    }
}
