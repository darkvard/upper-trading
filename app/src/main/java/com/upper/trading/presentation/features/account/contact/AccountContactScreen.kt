package com.upper.trading.presentation.features.account.contact

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.rememberKeyboardSafeAction
import com.upper.trading.presentation.components.bottomsheet.country.CountryBottomSheet
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.layout.ProgressBarState
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.components.textfield.AppPhoneTextField
import com.upper.trading.presentation.components.textfield.AppTextField
import com.upper.trading.presentation.features.account.components.showAccountSetupCancelDialog
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.StandaloneAccountSetupFlowStep
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.time.Duration.Companion.milliseconds

@Immutable
private class AccountContactInputStates(
    val email: TextFieldState,
    val phone: TextFieldState
)

/** Synchronizes Compose [TextFieldState] two-way with [AccountContactState] email & phone fields. */
@Composable
private fun rememberAccountContactInputStates(
    state: AccountContactState,
    onIntent: (AccountContactIntent) -> Unit
): AccountContactInputStates {
    val emailState = rememberTextFieldState(initialText = state.email)
    val phoneState = rememberTextFieldState(initialText = state.phoneNumber)
    val currentState by rememberUpdatedState(state)

    LaunchedEffect(state.email) {
        if (emailState.text.toString() != state.email) {
            emailState.setTextAndPlaceCursorAtEnd(state.email)
        }
    }

    LaunchedEffect(state.phoneNumber) {
        if (phoneState.text.toString() != state.phoneNumber) {
            phoneState.setTextAndPlaceCursorAtEnd(state.phoneNumber)
        }
    }

    LaunchedEffect(emailState) {
        snapshotFlow { emailState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.email) {
                    onIntent(AccountContactIntent.OnEmailChanged(text))
                }
            }
    }

    LaunchedEffect(phoneState) {
        snapshotFlow { phoneState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.phoneNumber) {
                    onIntent(AccountContactIntent.OnPhoneChanged(text))
                }
            }
    }

    return remember(emailState, phoneState) {
        AccountContactInputStates(email = emailState, phone = phoneState)
    }
}

@Composable
fun AccountContactRoute(
    isStandalone: Boolean,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNavigateToOtp: (AuthNavKey.Otp) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountContactViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val inputStates = rememberAccountContactInputStates(state = uiState, onIntent = viewModel::onIntent)

    val safeBackExit = rememberKeyboardSafeAction {
        val exitAction = { viewModel.onIntent(AccountContactIntent.Exit(isClose = false)) }
        if (uiState.hasUnsavedInput) {
            showAccountSetupCancelDialog(appState.dialog, exitAction)
        } else {
            exitAction()
        }
    }
    val safeCloseExit = rememberKeyboardSafeAction {
        val exitAction = { viewModel.onIntent(AccountContactIntent.Exit(isClose = true)) }
        if (uiState.hasUnsavedInput) {
            showAccountSetupCancelDialog(appState.dialog, exitAction)
        } else {
            exitAction()
        }
    }
    val safeNextClick = rememberKeyboardSafeAction(action = onNextClick)

    BackHandler(onBack = safeBackExit)

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            AccountContactEffect.NavigateNext -> safeNextClick()
            is AccountContactEffect.NavigateToOtp -> {
                onNavigateToOtp(effect.otpKey.copy(isStandalone = isStandalone))
            }
            AccountContactEffect.NavigateBack -> onBackClick()
            AccountContactEffect.NavigateClose -> onCloseClick()
            is AccountContactEffect.ShowToast -> {
                if (effect.isError) appState.snackbar.showError(title = effect.message)
                else appState.snackbar.showSuccess(title = effect.message)
            }
        }
    }

    AccountContactScreen(
        state = uiState,
        emailState = inputStates.email,
        phoneState = inputStates.phone,
        progressBarState = if (isStandalone) {
            StandaloneAccountSetupFlowStep.CONTACT_INFO.toProgressBarState()
        } else {
            null
        },
        onBackClick = safeBackExit,
        onCloseClick = safeCloseExit,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun AccountContactScreen(
    state: AccountContactState,
    emailState: TextFieldState,
    phoneState: TextFieldState,
    progressBarState: ProgressBarState?,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AccountContactIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    AccountContactContent(
        state = state,
        emailState = emailState,
        phoneState = phoneState,
        progressBarState = progressBarState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onIntent = onIntent,
        modifier = modifier
            .navigationBarsPadding()
            .imePadding()
    )

    if (state.isShowCountryBottomSheet) {
        val bottomSheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        )
        val searchQueryState = rememberTextFieldState()

        LaunchedEffect(searchQueryState) {
            snapshotFlow { searchQueryState.text.toString() }
                .distinctUntilChanged()
                .debounce(300.milliseconds)
                .collect { onIntent(AccountContactIntent.OnSearchCountry(it)) }
        }

        CountryBottomSheet(
            countries = state.country.pickerData,
            selectedCountry = state.country.defaultCountry,
            searchQueryState = searchQueryState,
            isLoading = state.isCountryLoading,
            onSelectCountry = { onIntent(AccountContactIntent.SelectedCountry(it)) },
            onDismiss = { onIntent(AccountContactIntent.ToggleCountryBottomSheetVisibility) },
            sheetState = bottomSheetState
        )
    }
}

@Composable
fun AccountContactContent(
    state: AccountContactState,
    emailState: TextFieldState,
    phoneState: TextFieldState,
    progressBarState: ProgressBarState?,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AccountContactIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    ProgressBarActionLayout(
        progressBarState = progressBarState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(
                    if (state.inputMode == AuthInputMode.EMAIL) {
                        R.string.add_your_email
                    } else {
                        R.string.add_your_phone_number
                    }
                ),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp)
            )

            Text(
                text = stringResource(R.string.account_contact_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, end = 32.dp)
            )

            if (state.inputMode == AuthInputMode.EMAIL) {
                AppTextField(
                    state = emailState,
                    enabled = !state.isInitialLoading,
                    isLoading = state.isInitialLoading,
                    label = stringResource(R.string.email),
                    placeholder = stringResource(R.string.enter_your_email),
                    headerActionText = null,
                    isError = state.emailError != null,
                    errorMessage = state.emailError?.asString(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.padding(top = 24.dp)
                )
            } else {
                AppPhoneTextField(
                    state = phoneState,
                    countryDialCode = state.country.defaultCountry.dialCode,
                    countryFlag = state.country.defaultCountry.flagRes,
                    onCountryClick = {
                        onIntent(AccountContactIntent.ToggleCountryBottomSheetVisibility)
                    },
                    isExpanded = state.isShowCountryBottomSheet,
                    enabled = !state.isInitialLoading,
                    isLoading = state.isInitialLoading,
                    label = stringResource(R.string.mobile_number),
                    placeholder = stringResource(R.string.enter_your_phone_number),
                    headerActionText = null,
                    isError = state.phoneError != null,
                    errorMessage = state.phoneError?.asString(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.padding(top = 24.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            AppPrimaryButton(
                text = stringResource(R.string.continue_action),
                enabled = state.isContinueEnabled,
                isLoading = state.isLoading,
                onClick = { onIntent(AccountContactIntent.Submit) },
                modifier = Modifier.padding(top = 24.dp, bottom = 24.dp)
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewAccountContactEmailScreen() {
    TradingPreview {
        AccountContactScreen(
            state = AccountContactState(inputMode = AuthInputMode.EMAIL),
            emailState = rememberTextFieldState(),
            phoneState = rememberTextFieldState(),
            progressBarState = StandaloneAccountSetupFlowStep.CONTACT_INFO.toProgressBarState(),
            onBackClick = {},
            onCloseClick = {},
            onIntent = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewAccountContactPhoneScreen() {
    TradingPreview {
        AccountContactScreen(
            state = AccountContactState(inputMode = AuthInputMode.PHONE),
            emailState = rememberTextFieldState(),
            phoneState = rememberTextFieldState(),
            progressBarState = StandaloneAccountSetupFlowStep.CONTACT_INFO.toProgressBarState(),
            onBackClick = {},
            onCloseClick = {},
            onIntent = {}
        )
    }
}
