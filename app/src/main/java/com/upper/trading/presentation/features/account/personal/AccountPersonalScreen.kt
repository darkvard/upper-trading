package com.upper.trading.presentation.features.account.personal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.bounceClick
import com.upper.trading.core.utils.rememberKeyboardSafeAction
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.layout.ProgressBarState
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.components.textfield.AppTextField
import com.upper.trading.presentation.features.account.components.showAccountSetupCancelDialog
import com.upper.trading.presentation.navigation.StandaloneAccountSetupFlowStep
import kotlinx.coroutines.flow.distinctUntilChanged

@Immutable
private class AccountPersonalInputStates(
    val fullName: TextFieldState,
    val username: TextFieldState,
    val dob: TextFieldState
)

@Composable
private fun rememberAccountPersonalInputStates(
    state: AccountPersonalState,
    onIntent: (AccountPersonalIntent) -> Unit
): AccountPersonalInputStates {
    val fullNameState = rememberTextFieldState(initialText = state.fullName)
    val usernameState = rememberTextFieldState(initialText = state.username)
    val dobState = rememberTextFieldState(initialText = state.dobDisplay)
    val currentState by rememberUpdatedState(state)

    LaunchedEffect(state.fullName) {
        if (fullNameState.text.toString() != state.fullName) {
            fullNameState.setTextAndPlaceCursorAtEnd(state.fullName)
        }
    }

    LaunchedEffect(state.username) {
        if (usernameState.text.toString() != state.username) {
            usernameState.setTextAndPlaceCursorAtEnd(state.username)
        }
    }

    LaunchedEffect(state.dobDisplay) {
        if (dobState.text.toString() != state.dobDisplay) {
            dobState.setTextAndPlaceCursorAtEnd(state.dobDisplay)
        }
    }

    LaunchedEffect(fullNameState) {
        snapshotFlow { fullNameState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.fullName) {
                    onIntent(AccountPersonalIntent.OnFullNameChanged(text))
                }
            }
    }

    LaunchedEffect(usernameState) {
        snapshotFlow { usernameState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.username) {
                    onIntent(AccountPersonalIntent.OnUsernameChanged(text))
                }
            }
    }

    return remember(fullNameState, usernameState, dobState) {
        AccountPersonalInputStates(fullNameState, usernameState, dobState)
    }
}

@Composable
fun AccountPersonalRoute(
    isStandalone: Boolean,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountPersonalViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val inputStates = rememberAccountPersonalInputStates(state = uiState, onIntent = viewModel::onIntent)

    val safeBackExit = rememberKeyboardSafeAction {
        val exitAction = { viewModel.onIntent(AccountPersonalIntent.Exit(isClose = false)) }
        if (uiState.hasUnsavedInput) showAccountSetupCancelDialog(appState.dialog, exitAction)
        else exitAction()
    }
    val safeCloseExit = rememberKeyboardSafeAction {
        val exitAction = { viewModel.onIntent(AccountPersonalIntent.Exit(isClose = true)) }
        if (uiState.hasUnsavedInput) showAccountSetupCancelDialog(appState.dialog, exitAction)
        else exitAction()
    }
    val safeNextClick = rememberKeyboardSafeAction(action = onNextClick)

    BackHandler(onBack = safeBackExit)

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            AccountPersonalEffect.NavigateNext -> safeNextClick()
            AccountPersonalEffect.NavigateBack -> onBackClick()
            AccountPersonalEffect.NavigateClose -> onCloseClick()
            is AccountPersonalEffect.ShowToast -> {
                if (effect.isError) {
                    appState.snackbar.showError(title = effect.message)
                } else {
                    appState.snackbar.showSuccess(title = effect.message)
                }
            }
        }
    }

    AccountPersonalScreen(
        state = uiState,
        fullNameState = inputStates.fullName,
        usernameState = inputStates.username,
        dobState = inputStates.dob,
        progressBarState = if (isStandalone) {
            StandaloneAccountSetupFlowStep.PERSONAL_INFO.toProgressBarState()
        } else {
            null
        },
        onBackClick = safeBackExit,
        onCloseClick = safeCloseExit,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountPersonalScreen(
    state: AccountPersonalState,
    fullNameState: TextFieldState,
    usernameState: TextFieldState,
    dobState: TextFieldState,
    progressBarState: ProgressBarState?,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AccountPersonalIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    AccountPersonalContent(
        state = state,
        fullNameState = fullNameState,
        usernameState = usernameState,
        dobState = dobState,
        progressBarState = progressBarState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onIntent = onIntent,
        modifier = modifier
            .navigationBarsPadding()
            .imePadding()
    )

    if (state.isShowDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.selectedDateMillis
        )
        DatePickerDialog(
            onDismissRequest = { onIntent(AccountPersonalIntent.ToggleDatePicker) },
            confirmButton = {
                TextButton(
                    enabled = datePickerState.selectedDateMillis != null,
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onIntent(AccountPersonalIntent.OnDatePickerSelected(it))
                        }
                    }
                ) {
                    Text(text = stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(AccountPersonalIntent.ToggleDatePicker) }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        ) {
            // Disabled mode toggle to avoid Material 3 DatePicker Input/Picker flicker (Issue #497072444).
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }
}

@Composable
fun AccountPersonalContent(
    state: AccountPersonalState,
    fullNameState: TextFieldState,
    usernameState: TextFieldState,
    dobState: TextFieldState,
    progressBarState: ProgressBarState?,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AccountPersonalIntent) -> Unit,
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
                text = stringResource(R.string.add_personal_info_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp)
            )

            Text(
                text = stringResource(R.string.account_setup_id_accuracy_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, end = 32.dp)
            )

            LoadingContent(enabled = state.isInitialLoading) { loadingModifier ->
                Column(loadingModifier) {
                    AppTextField(
                        state = fullNameState,
                        enabled = !state.isInitialLoading,
                        isLoading = state.isInitialLoading,
                        label = stringResource(R.string.full_name_label),
                        placeholder = stringResource(R.string.full_name_placeholder),
                        isError = state.fullNameError != null,
                        errorMessage = state.fullNameError?.asString(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.padding(top = 24.dp)
                    )

                    AppTextField(
                        state = usernameState,
                        enabled = !state.isInitialLoading,
                        isLoading = state.isInitialLoading,
                        label = stringResource(R.string.username_label),
                        placeholder = stringResource(R.string.username_placeholder),
                        isError = state.usernameError != null,
                        errorMessage = state.usernameError?.asString(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        leadingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_at_sign),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.padding(top = 16.dp)
                    )

                    Box(modifier = Modifier.padding(top = 16.dp)) {
                        AppTextField(
                            state = dobState,
                            enabled = false,
                            isLoading = state.isInitialLoading,
                            label = stringResource(R.string.date_of_birth_label),
                            placeholder = stringResource(R.string.date_of_birth_placeholder),
                            isError = state.dobError != null,
                            errorMessage = state.dobError?.asString(),
                            leadingContent = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_input_calendar),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                        if (!state.isInitialLoading) {
                            // Overlay intercepts taps so BasicTextField(enabled = false) does not swallow pointer events.
                            val focusManager = LocalFocusManager.current
                            val keyboardController = LocalSoftwareKeyboardController.current
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .bounceClick(
                                        onCLick = {
                                            focusManager.clearFocus(force = true)
                                            keyboardController?.hide()
                                            onIntent(AccountPersonalIntent.ToggleDatePicker)
                                        }
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            AppPrimaryButton(
                text = stringResource(R.string.continue_action),
                enabled = state.isContinueEnabled,
                isLoading = state.isLoading,
                onClick = { onIntent(AccountPersonalIntent.Submit) },
                modifier = Modifier.padding(top = 24.dp, bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun AccountPersonalScreenPreview(isLoading: Boolean) {
    TradingPreview {
        AccountPersonalScreen(
            state = AccountPersonalState(isInitialLoading = isLoading),
            fullNameState = rememberTextFieldState(),
            usernameState = rememberTextFieldState(),
            dobState = rememberTextFieldState(),
            progressBarState = StandaloneAccountSetupFlowStep.PERSONAL_INFO.toProgressBarState(),
            onBackClick = {},
            onCloseClick = {},
            onIntent = {}
        )
    }
}

@ThemePreviews
@Composable
private fun PreviewAccountPersonalScreen() {
    AccountPersonalScreenPreview(isLoading = false)
}

@ThemePreviews
@Composable
private fun PreviewAccountPersonalScreenLoading() {
    AccountPersonalScreenPreview(isLoading = true)
}
