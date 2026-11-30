package com.upper.trading.presentation.features.auth.password.forgot

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.presentation.components.auth.AuthInputModeField
import com.upper.trading.presentation.components.bottomsheet.country.CountryBottomSheet
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.auth.otp.components.rememberOtpPermissionHandler
import com.upper.trading.presentation.components.tab.AppSegmentedControl
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.ForgotPasswordFlowStep
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.time.Duration.Companion.milliseconds

@Immutable
private class ForgotPasswordInputStates(
    val email: TextFieldState,
    val phone: TextFieldState
)

@Composable
private fun rememberForgotPasswordInputStates(
    state: AuthForgotPasswordState,
    onIntent: (AuthForgotPasswordIntent) -> Unit
): ForgotPasswordInputStates {
    val emailState = rememberTextFieldState(initialText = state.email)
    val phoneState = rememberTextFieldState(initialText = state.phoneNumber)
    val currentState by rememberUpdatedState(state)

    LaunchedEffect(emailState) {
        snapshotFlow { emailState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.email) onIntent(AuthForgotPasswordIntent.OnEmailChanged(text))
            }
    }

    LaunchedEffect(phoneState) {
        snapshotFlow { phoneState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.phoneNumber) onIntent(AuthForgotPasswordIntent.OnPhoneNumberChanged(text))
            }
    }

    return remember(emailState, phoneState) {
        ForgotPasswordInputStates(email = emailState, phone = phoneState)
    }
}

@Composable
fun AuthForgotPasswordRoute(
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onSignInClick: () -> Unit,
    onNavigateOtp: (AuthNavKey.Otp) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthForgotPasswordViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val snackbar = appState.snackbar
    val appDialog = appState.dialog
    val inputStates = rememberForgotPasswordInputStates(state = uiState, onIntent = viewModel::onIntent)

    val onSendOtpWithPermissionCheck = rememberOtpPermissionHandler(
        appDialog = appDialog,
        snackbar = snackbar,
        onPermissionGranted = {
            viewModel.onIntent(AuthForgotPasswordIntent.SendCode)
        }
    )

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is AuthForgotPasswordEffect.ShowToast -> {
                if (effect.isError) {
                    snackbar.showError(title = effect.message)
                } else {
                    snackbar.showSuccess(title = effect.message)
                }
            }

            is AuthForgotPasswordEffect.NavigateOtp -> {
                onNavigateOtp(effect.otp)
            }

            AuthForgotPasswordEffect.NavigateSignIn -> {
                onSignInClick()
            }
        }
    }

    AuthForgotPasswordScreen(
        state = uiState,
        emailState = inputStates.email,
        phoneState = inputStates.phone,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onSendOtpClick = onSendOtpWithPermissionCheck,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun AuthForgotPasswordScreen(
    state: AuthForgotPasswordState,
    emailState: TextFieldState,
    phoneState: TextFieldState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onSendOtpClick: () -> Unit,
    onIntent: (AuthForgotPasswordIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    AuthForgotPasswordContent(
        state = state,
        emailState = emailState,
        phoneState = phoneState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onSendOtpClick = onSendOtpClick,
        onIntent = onIntent,
        modifier = modifier
            .navigationBarsPadding()
            .imePadding()
    )

    if (state.isShowCountryBottomSheet) {
        SelectCountryBottomSheet(
            state = state,
            onIntent = onIntent
        )
    }
}

@Composable
fun AuthForgotPasswordContent(
    state: AuthForgotPasswordState,
    emailState: TextFieldState,
    phoneState: TextFieldState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onSendOtpClick: () -> Unit,
    onIntent: (AuthForgotPasswordIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = AuthInputMode.entries.toPersistentList()
    val tabLabels = tabs.associateWith { stringResource(it.titleRes) }

    val progressBarState = remember {
        ForgotPasswordFlowStep.FORGOT_PASSWORD.toProgressBarState()
    }

    ProgressBarActionLayout(
        progressBarState = progressBarState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = stringResource(R.string.forgot_password),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp)
            )

            Text(
                text = stringResource(R.string.forgot_password_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp, end = 32.dp)
            )

            AppSegmentedControl(
                items = tabs,
                selectedItem = state.inputMode,
                onItemSelected = { onIntent(AuthForgotPasswordIntent.ToggleInputMode(it)) },
                itemLabel = { tab -> tabLabels[tab].orEmpty() },
                modifier = Modifier.padding(top = 16.dp)
            )

            AuthInputModeField(
                inputMode = state.inputMode,
                emailState = emailState,
                phoneState = phoneState,
                countryDialCode = state.country.defaultCountry.dialCode,
                countryFlag = state.country.defaultCountry.flagRes,
                emailError = state.emailError?.asString(),
                phoneError = state.phoneError?.asString(),
                onCountryClick = {
                    onIntent(AuthForgotPasswordIntent.ToggleCountryBottomSheetVisibility)
                },
                isShowCountryBottomSheet = state.isShowCountryBottomSheet,
                modifier = Modifier.padding(top = 16.dp)
            )
            Spacer(modifier = Modifier.weight(1f))

            AppPrimaryButton(
                text = stringResource(R.string.send_code),
                isLoading = state.isLoading,
                onClick = onSendOtpClick
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.remember_password),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = stringResource(R.string.sign_in),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        onIntent(AuthForgotPasswordIntent.SignIn)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
private fun SelectCountryBottomSheet(
    state: AuthForgotPasswordState,
    onIntent: (AuthForgotPasswordIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bottomSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val searchQueryState = rememberTextFieldState()

    LaunchedEffect(searchQueryState) {
        snapshotFlow { searchQueryState.text.toString() }
            .distinctUntilChanged()
            .debounce(300.milliseconds)
            .collect {
                onIntent(AuthForgotPasswordIntent.OnSearchCountry(it))
            }
    }

    CountryBottomSheet(
        countries = state.country.pickerData,
        selectedCountry = state.country.defaultCountry,
        searchQueryState = searchQueryState,
        onSelectCountry = { country ->
            onIntent(AuthForgotPasswordIntent.SelectedCountry(country))
        },
        onDismiss = {
            onIntent(AuthForgotPasswordIntent.ToggleCountryBottomSheetVisibility)
        },
        sheetState = bottomSheetState,
        modifier = modifier
    )
}

@ThemePreviews
@Composable
fun PreviewAuthForgotPasswordScreen() {
    TradingPreview {
        AuthForgotPasswordScreen(
            state = AuthForgotPasswordState(),
            emailState = rememberTextFieldState(),
            phoneState = rememberTextFieldState(),
            onBackClick = {},
            onCloseClick = {},
            onSendOtpClick = {},
            onIntent = {}
        )
    }
}
