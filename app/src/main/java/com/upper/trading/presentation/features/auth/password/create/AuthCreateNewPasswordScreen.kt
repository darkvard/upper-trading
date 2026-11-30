package com.upper.trading.presentation.features.auth.password.create

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.validator.UserCredentialValidator
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.dialog.AppDialogData
import com.upper.trading.presentation.components.dialog.DialogType
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.selection.ItemSelection
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.components.textfield.AppSecureTextField
import com.upper.trading.presentation.navigation.ForgotPasswordFlowStep
import kotlinx.coroutines.flow.distinctUntilChanged

@Immutable
private class CreatePasswordInputStates(
    val newPassword: TextFieldState,
    val confirmPassword: TextFieldState
)

@Composable
private fun rememberCreatePasswordInputStates(
    state: AuthCreatePasswordState,
    onIntent: (AuthCreateNewPasswordIntent) -> Unit
): CreatePasswordInputStates {
    val newPasswordState = rememberTextFieldState(initialText = state.newPassword)
    val confirmPasswordState = rememberTextFieldState(initialText = state.confirmPassword)
    val currentState by rememberUpdatedState(state)

    LaunchedEffect(newPasswordState) {
        snapshotFlow { newPasswordState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.newPassword) {
                    onIntent(AuthCreateNewPasswordIntent.OnNewPasswordChanged(text))
                }
            }
    }

    LaunchedEffect(confirmPasswordState) {
        snapshotFlow { confirmPasswordState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.confirmPassword) {
                    onIntent(AuthCreateNewPasswordIntent.OnConfirmPasswordChanged(text))
                }
            }
    }

    return remember(newPasswordState, confirmPasswordState) {
        CreatePasswordInputStates(
            newPassword = newPasswordState,
            confirmPassword = confirmPasswordState
        )
    }
}

@Composable
fun AuthCreateNewPasswordRoute(
    actionToken: String,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNavigateNextScreen: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthCreateNewPasswordViewModel = hiltViewModel(
        creationCallback = { factory: AuthCreateNewPasswordViewModel.Factory ->
            factory.create(actionToken = actionToken)
        }
    )
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val snackbar = appState.snackbar
    val appDialog = appState.dialog


    val inputStates =
        rememberCreatePasswordInputStates(state = uiState, onIntent = viewModel::onIntent)

    val showCancelDialog: (onConfirmAction: () -> Unit) -> Unit = { onConfirmAction ->
        appDialog.show(
            AppDialogData(
                type = DialogType.CONFIRMATION,
                title = UiText.StringResource(R.string.dialog_cancel_create_password_title),
                description = UiText.StringResource(R.string.dialog_cancel_create_password_desc),
                confirmName = UiText.StringResource(R.string.dialog_leave),
                dismissName = UiText.StringResource(R.string.dialog_stay),
                onConfirm = {
                    appDialog.dismiss()
                    onConfirmAction()
                },
                onDismiss = {
                    appDialog.dismiss()
                }
            )
        )
    }

    BackHandler {
        showCancelDialog(onBackClick)
    }

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is AuthCreateNewPasswordEffect.ShowToast -> {
                if (effect.isError) {
                    snackbar.showError(title = effect.message)
                } else {
                    snackbar.showSuccess(title = effect.message)
                }
            }

            is AuthCreateNewPasswordEffect.NavigateNextScreen -> {
                onNavigateNextScreen()
            }
        }
    }

    AuthCreateNewPasswordScreen(
        state = uiState,
        newPasswordState = inputStates.newPassword,
        confirmPasswordState = inputStates.confirmPassword,
        onBackClick = { showCancelDialog(onBackClick) },
        onCloseClick = { showCancelDialog(onCloseClick) },
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun AuthCreateNewPasswordScreen(
    state: AuthCreatePasswordState,
    newPasswordState: TextFieldState,
    confirmPasswordState: TextFieldState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AuthCreateNewPasswordIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val progressBarState = remember {
        ForgotPasswordFlowStep.CREATE_PASSWORD.toProgressBarState()
    }

    ProgressBarActionLayout(
        progressBarState = progressBarState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        modifier = modifier
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = stringResource(R.string.create_new_password),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp)
            )
            Text(
                text = stringResource(R.string.create_new_password_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp, end = 32.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))

            AppSecureTextField(
                state = newPasswordState,
                label = stringResource(R.string.new_password),
                placeholder = stringResource(R.string.enter_your_password),
                isPasswordHidden = state.isNewPasswordHidden,
                onTogglePasswordVisibility = {
                    onIntent(AuthCreateNewPasswordIntent.ToggleNewPasswordVisibility)
                },
                isError = state.errorNewPassword != null,
                errorMessage = state.errorNewPassword?.asString()
            )
            Spacer(modifier = Modifier.height(12.dp))

            AppSecureTextField(
                state = confirmPasswordState,
                label = stringResource(R.string.confirm_password),
                placeholder = stringResource(R.string.confirm_your_password),
                isPasswordHidden = state.isConfirmPasswordHidden,
                onTogglePasswordVisibility = {
                    onIntent(AuthCreateNewPasswordIntent.ToggleConfirmPasswordVisibility)
                },
                isError = state.errorConfirmPassword != null,
                errorMessage = state.errorConfirmPassword?.asString()
            )
            Spacer(modifier = Modifier.height(16.dp))

            ItemSelection(
                title = stringResource(R.string.password_criteria_first_letter_uppercase),
                isSelected = state.isFirstLetterUppercaseValid,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            ItemSelection(
                title = stringResource(
                    R.string.password_criteria_min_length,
                    UserCredentialValidator.MIN_PASSWORD_LENGTH
                ),
                isSelected = state.isMinLengthValid,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            ItemSelection(
                title = stringResource(R.string.password_criteria_include_number),
                isSelected = state.isIncludeNumberValid,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            ItemSelection(
                title = stringResource(R.string.password_criteria_include_special_char),
                isSelected = state.isIncludeSpecialCharValid
            )
            Spacer(modifier = Modifier.weight(1f))

            AppPrimaryButton(
                text = stringResource(R.string.reset_password),
                isLoading = state.isLoading,
                onClick = { onIntent(AuthCreateNewPasswordIntent.ResetPassword) }
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@ThemePreviews
@Composable
fun PreviewAuthCreateNewPassword() {
    TradingPreview {
        AuthCreateNewPasswordScreen(
            state = AuthCreatePasswordState(),
            newPasswordState = rememberTextFieldState(),
            confirmPasswordState = rememberTextFieldState(),
            onBackClick = {},
            onCloseClick = {},
            onIntent = {}
        )
    }
}
