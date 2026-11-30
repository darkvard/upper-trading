package com.upper.trading.presentation.features.security.passcode

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.UiText
import com.upper.trading.presentation.components.dialog.AppDialogData
import com.upper.trading.presentation.components.dialog.AppDialogHostState
import com.upper.trading.presentation.components.dialog.DialogType
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.layout.ProgressBarState
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.auth.otp.components.OtpTextField
import com.upper.trading.presentation.features.auth.otp.components.rememberOtpTextFieldState
import com.upper.trading.presentation.navigation.StandalonePasscodeFlowStep

@Composable
fun CreatePasscodeRoute(
    isStandalone: Boolean,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreatePasscodeViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val otpState = rememberOtpTextFieldState(
        digits = uiState.digits,
        onDigitsChange = { viewModel.onIntent(CreatePasscodeIntent.OnDigitsChanged(it)) }
    )

    val hideKeyboard: () -> Unit = {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    val handleBack: () -> Unit = {
        when {
            uiState.step == PasscodeSetupStep.CONFIRM -> {
                viewModel.onIntent(CreatePasscodeIntent.BackToCreateStep)
            }
            uiState.hasUnsavedInput -> {
                hideKeyboard()
                showCancelPasscodeDialog(appState.dialog, onBackClick)
            }
            else -> {
                hideKeyboard()
                onBackClick()
            }
        }
    }

    val handleClose: () -> Unit = {
        hideKeyboard()
        if (uiState.hasUnsavedInput) {
            showCancelPasscodeDialog(appState.dialog, onCloseClick)
        } else {
            onCloseClick()
        }
    }

    BackHandler(onBack = handleBack)

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            CreatePasscodeEffect.NavigateNext -> onNextClick()
            is CreatePasscodeEffect.ShowToast -> {
                if (effect.isError) appState.snackbar.showError(title = effect.message)
                else appState.snackbar.showSuccess(title = effect.message)
            }
        }
    }

    CreatePasscodeScreen(
        state = uiState,
        otpState = otpState,
        progressBarState = if (uiState.step == PasscodeSetupStep.CREATE) {
            StandalonePasscodeFlowStep.CREATE.toProgressBarState()
        } else {
            StandalonePasscodeFlowStep.CONFIRM.toProgressBarState()
        },
        onBackClick = handleBack,
        onCloseClick = handleClose,
        modifier = modifier
    )
}

@Composable
fun CreatePasscodeScreen(
    state: CreatePasscodeState,
    otpState: TextFieldState,
    progressBarState: ProgressBarState?,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                text = if (state.step == PasscodeSetupStep.CREATE) {
                    stringResource(R.string.create_passcode_title)
                } else {
                    stringResource(R.string.confirm_passcode_title)
                },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp)
            )

            Text(
                text = if (state.step == PasscodeSetupStep.CREATE) {
                    stringResource(R.string.create_passcode_desc)
                } else {
                    stringResource(R.string.confirm_passcode_desc)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, end = 32.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            OtpTextField(
                state = otpState,
                digitCount = 4,
                isValid = state.isValid,
                enabled = !state.isLoading,
                autoFocus = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

private fun showCancelPasscodeDialog(
    appDialog: AppDialogHostState,
    onConfirmAction: () -> Unit
) {
    appDialog.show(
        AppDialogData(
            type = DialogType.CONFIRMATION,
            title = UiText.StringResource(R.string.dialog_cancel_passcode_title),
            description = UiText.StringResource(R.string.dialog_cancel_passcode_desc),
            confirmName = UiText.StringResource(R.string.dialog_leave),
            dismissName = UiText.StringResource(R.string.dialog_stay),
            onConfirm = {
                appDialog.dismiss()
                onConfirmAction()
            },
            onDismiss = { appDialog.dismiss() }
        )
    )
}

@ThemePreviews
@Composable
private fun PreviewCreatePasscodeScreen() {
    TradingPreview {
        CreatePasscodeScreen(
            state = CreatePasscodeState(),
            otpState = rememberTextFieldState(initialText = "5871"),
            progressBarState = StandalonePasscodeFlowStep.CREATE.toProgressBarState(),
            onBackClick = {},
            onCloseClick = {}
        )
    }
}
