package com.upper.trading.presentation.features.account.personal

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.usecase.profile.GetProfileUseCase
import com.upper.trading.domain.usecase.profile.UpdateProfileUseCase
import com.upper.trading.domain.validator.AccountProfileValidator
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class AccountPersonalViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val profileValidator: AccountProfileValidator
) : BaseViewModel<AccountPersonalState, AccountPersonalIntent, AccountPersonalEffect>(
    initialState = AccountPersonalState()
) {
    private var initialPersonalSnapshot: UpdateProfileParams? = null

    init {
        val cached = getProfileUseCase.getCachedSync()
        if (cached != null) {
            applyProfilePrefill(cached)
        } else {
            prefillIfStepCompleted()
        }
    }

    private fun prefillIfStepCompleted() {
        viewModelScope.launch {
            val profile = getProfileUseCase.observeCached().firstOrNull() ?: return@launch
            applyProfilePrefill(profile)
        }
    }

    private fun applyProfilePrefill(profile: UserProfile) {
        if (!profile.isPersonalAndAddressCompleted) return

        val fullName = profile.fullName.orEmpty()
        val rawUsername = profile.username.orEmpty()
        val parsedDob = profile.dateOfBirth?.let { dob ->
            runCatching { LocalDate.parse(dob, ISO_DOB_FORMATTER) }.getOrNull()
        }
        val dobIso = parsedDob?.format(ISO_DOB_FORMATTER).orEmpty()

        initialPersonalSnapshot = UpdateProfileParams(
            fullName = fullName.trim(),
            username = profileValidator.formatUsernameHandle(rawUsername),
            dateOfBirth = dobIso
        )

        updatePersonalState {
            copy(
                fullName = fullName,
                isFullNameValid = profileValidator.validateFullName(fullName).successful,
                username = rawUsername,
                isUsernameValid = profileValidator.validateUsername(rawUsername).successful,
                dobDisplay = parsedDob?.format(DISPLAY_DOB_FORMATTER).orEmpty(),
                dobIso = dobIso,
                selectedDateMillis = parsedDob?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
                isDobValid = parsedDob != null
            )
        }
    }

    override fun onIntent(intent: AccountPersonalIntent) {
        when (intent) {
            is AccountPersonalIntent.OnFullNameChanged -> {
                val result = profileValidator.validateFullName(intent.input)
                updatePersonalState {
                    copy(
                        fullName = intent.input,
                        fullNameError = result.errorMessage,
                        isFullNameValid = result.successful
                    )
                }
            }

            is AccountPersonalIntent.OnUsernameChanged -> {
                val result = profileValidator.validateUsername(intent.input)
                updatePersonalState {
                    copy(
                        username = intent.input,
                        usernameError = result.errorMessage,
                        isUsernameValid = result.successful
                    )
                }
            }

            is AccountPersonalIntent.OnDatePickerSelected -> {
                val localDate = Instant.ofEpochMilli(intent.epochMillis)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate()

                updatePersonalState {
                    copy(
                        dobDisplay = localDate.format(DISPLAY_DOB_FORMATTER),
                        dobIso = localDate.format(ISO_DOB_FORMATTER),
                        selectedDateMillis = intent.epochMillis,
                        dobError = null,
                        isDobValid = true,
                        isShowDatePicker = false
                    )
                }
            }

            AccountPersonalIntent.ToggleDatePicker -> {
                setState { copy(isShowDatePicker = !isShowDatePicker) }
            }

            AccountPersonalIntent.Submit -> submitPersonalInfo()

            is AccountPersonalIntent.Exit -> clearPartialProfileAndExit(intent.isClose)
        }
    }

    private fun clearPartialProfileAndExit(isClose: Boolean) {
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
            sendEffect(
                if (isClose) AccountPersonalEffect.NavigateClose
                else AccountPersonalEffect.NavigateBack
            )
        }
    }

    private fun submitPersonalInfo() {
        if (!currentState.isContinueEnabled) return

        val params = currentState.toUpdateParams()
        if (initialPersonalSnapshot == params) {
            sendEffect(AccountPersonalEffect.NavigateNext)
            return
        }

        viewModelScope.launch {
            setState { copy(isLoading = true) }
            updateProfileUseCase(params).fold(
                onSuccess = {
                    initialPersonalSnapshot = params
                    updatePersonalState { copy(isLoading = false) }
                    sendEffect(AccountPersonalEffect.NavigateNext)
                },
                onFailure = { error ->
                    setState { copy(isLoading = false) }
                    sendEffect(
                        AccountPersonalEffect.ShowToast(
                            isError = true,
                            message = UiText.DynamicString(error.message.orEmpty())
                        )
                    )
                }
            )
        }
    }

    private fun updatePersonalState(
        reducer: AccountPersonalState.() -> AccountPersonalState
    ) {
        setState {
            val next = reducer()
            val hasUnsaved = initialPersonalSnapshot?.let { it != next.toUpdateParams() } ?: next.hasAnyInput
            next.copy(hasUnsavedInput = hasUnsaved)
        }
    }

    private fun AccountPersonalState.toUpdateParams(): UpdateProfileParams = UpdateProfileParams(
        fullName = fullName.trim(),
        username = profileValidator.formatUsernameHandle(username),
        dateOfBirth = dobIso
    )

    private companion object {
        val DISPLAY_DOB_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy")
        val ISO_DOB_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    }
}
