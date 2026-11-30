package com.upper.trading.presentation.features.account.address

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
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
import com.upper.trading.core.utils.bounceClick
import com.upper.trading.presentation.components.bottomsheet.country.CountryBottomSheet
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.layout.ProgressBarState
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.components.textfield.AppTextField
import com.upper.trading.presentation.components.textfield.CountryDropdownIcon
import com.upper.trading.presentation.features.account.components.showAccountSetupCancelDialog
import com.upper.trading.presentation.navigation.StandaloneAccountSetupFlowStep
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.time.Duration.Companion.milliseconds

@Immutable
private class AccountAddressInputStates(
    val city: TextFieldState,
    val addressLine: TextFieldState,
    val postcode: TextFieldState
)

// Synchronizes Compose TextFieldState with ViewModel address fields.
@Composable
private fun rememberAccountAddressInputStates(
    state: AccountAddressState,
    onIntent: (AccountAddressIntent) -> Unit
): AccountAddressInputStates {
    val cityState = rememberTextFieldState(initialText = state.city)
    val addressLineState = rememberTextFieldState(initialText = state.addressLine)
    val postcodeState = rememberTextFieldState(initialText = state.postcode)
    val currentState by rememberUpdatedState(state)

    LaunchedEffect(state.city) {
        if (cityState.text.toString() != state.city) {
            cityState.setTextAndPlaceCursorAtEnd(state.city)
        }
    }

    LaunchedEffect(state.addressLine) {
        if (addressLineState.text.toString() != state.addressLine) {
            addressLineState.setTextAndPlaceCursorAtEnd(state.addressLine)
        }
    }

    LaunchedEffect(state.postcode) {
        if (postcodeState.text.toString() != state.postcode) {
            postcodeState.setTextAndPlaceCursorAtEnd(state.postcode)
        }
    }

    LaunchedEffect(cityState) {
        snapshotFlow { cityState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.city) onIntent(AccountAddressIntent.OnCityChanged(text))
            }
    }

    LaunchedEffect(addressLineState) {
        snapshotFlow { addressLineState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.addressLine) {
                    onIntent(AccountAddressIntent.OnAddressLineChanged(text))
                }
            }
    }

    LaunchedEffect(postcodeState) {
        snapshotFlow { postcodeState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.postcode) {
                    onIntent(AccountAddressIntent.OnPostcodeChanged(text))
                }
            }
    }

    return remember(cityState, addressLineState, postcodeState) {
        AccountAddressInputStates(cityState, addressLineState, postcodeState)
    }
}

@Composable
fun AccountAddressRoute(
    isStandalone: Boolean,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountAddressViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val inputStates = rememberAccountAddressInputStates(state = uiState, onIntent = viewModel::onIntent)

    val handleExit: (() -> Unit) -> Unit = { action ->
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        if (uiState.hasUnsavedInput) showAccountSetupCancelDialog(appState.dialog, action)
        else action()
    }

    BackHandler {
        handleExit(onBackClick)
    }

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            AccountAddressEffect.NavigateNext -> onNextClick()
            AccountAddressEffect.NavigateClose -> onCloseClick()
            is AccountAddressEffect.ShowToast -> {
                if (effect.isError) appState.snackbar.showError(title = effect.message)
                else appState.snackbar.showSuccess(title = effect.message)
            }
        }
    }

    AccountAddressScreen(
        state = uiState,
        cityState = inputStates.city,
        addressLineState = inputStates.addressLine,
        postcodeState = inputStates.postcode,
        progressBarState = if (isStandalone) {
            StandaloneAccountSetupFlowStep.HOME_ADDRESS.toProgressBarState()
        } else {
            null
        },
        onBackClick = { handleExit(onBackClick) },
        onCloseClick = { handleExit { viewModel.onIntent(AccountAddressIntent.Close) } },
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun AccountAddressScreen(
    state: AccountAddressState,
    cityState: TextFieldState,
    addressLineState: TextFieldState,
    postcodeState: TextFieldState,
    progressBarState: ProgressBarState?,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AccountAddressIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    AccountAddressContent(
        state = state,
        cityState = cityState,
        addressLineState = addressLineState,
        postcodeState = postcodeState,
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
                .collect { onIntent(AccountAddressIntent.OnSearchCountry(it)) }
        }

        CountryBottomSheet(
            countries = state.country.pickerData,
            selectedCountry = state.country.defaultCountry,
            searchQueryState = searchQueryState,
            onSelectCountry = { onIntent(AccountAddressIntent.SelectedCountry(it)) },
            onDismiss = { onIntent(AccountAddressIntent.ToggleCountryBottomSheetVisibility) },
            sheetState = bottomSheetState
        )
    }
}

@Composable
fun AccountAddressContent(
    state: AccountAddressState,
    cityState: TextFieldState,
    addressLineState: TextFieldState,
    postcodeState: TextFieldState,
    progressBarState: ProgressBarState?,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AccountAddressIntent) -> Unit,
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
                text = stringResource(R.string.home_address_title),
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

            Text(
                text = stringResource(R.string.country_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp, bottom = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .bounceClick(
                        onCLick = { onIntent(AccountAddressIntent.ToggleCountryBottomSheetVisibility) }
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(state.country.defaultCountry.flagRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = state.country.defaultCountry.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                CountryDropdownIcon(
                    isExpanded = state.isShowCountryBottomSheet,
                    onClick = { onIntent(AccountAddressIntent.ToggleCountryBottomSheetVisibility) }
                )
            }

            AppTextField(
                state = cityState,
                label = stringResource(R.string.city_label),
                placeholder = stringResource(R.string.city_placeholder),
                isError = state.cityError != null,
                errorMessage = state.cityError?.asString(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.padding(top = 16.dp)
            )

            AppTextField(
                state = addressLineState,
                label = stringResource(R.string.address_line_label),
                placeholder = stringResource(R.string.address_line_placeholder),
                isError = state.addressLineError != null,
                errorMessage = state.addressLineError?.asString(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.padding(top = 16.dp)
            )

            AppTextField(
                state = postcodeState,
                label = stringResource(R.string.postcode_label),
                placeholder = stringResource(R.string.postcode_placeholder),
                isError = state.postcodeError != null,
                errorMessage = state.postcodeError?.asString(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            AppPrimaryButton(
                text = stringResource(R.string.continue_action),
                enabled = state.isContinueEnabled,
                isLoading = state.isLoading,
                onClick = { onIntent(AccountAddressIntent.Submit) },
                modifier = Modifier.padding(top = 24.dp, bottom = 24.dp)
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PreviewAccountAddressScreen() {
    TradingPreview {
        AccountAddressScreen(
            state = AccountAddressState(),
            cityState = rememberTextFieldState(),
            addressLineState = rememberTextFieldState(),
            postcodeState = rememberTextFieldState(),
            progressBarState = StandaloneAccountSetupFlowStep.HOME_ADDRESS.toProgressBarState(),
            onBackClick = {},
            onCloseClick = {},
            onIntent = {}
        )
    }
}
