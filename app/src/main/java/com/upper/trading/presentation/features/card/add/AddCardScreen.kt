package com.upper.trading.presentation.features.card.add

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.allCaps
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.DpSize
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
import com.upper.trading.presentation.components.shimmer.LoadingContent
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.components.textfield.AppTextField
import com.upper.trading.presentation.components.textfield.DropdownChevronIcon
import com.upper.trading.presentation.features.card.bottomsheet.CardBrandBottomSheet
import com.upper.trading.presentation.features.card.bottomsheet.CardBrandIcon
import com.upper.trading.presentation.navigation.AuthNavKey
import com.upper.trading.presentation.navigation.StandaloneCardFlowStep
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged

@Immutable
private data class CardInfoInputState(
    val cardNumber: TextFieldState,
    val name: TextFieldState,
    val exp: TextFieldState,
    val cvv: TextFieldState
)

/** Synchronizes Compose [TextFieldState] instances two-way with [AddCardState] formatting and validation. */
@Composable
private fun rememberCardInfoInputState(
    state: AddCardState,
    onIntent: (AddCardIntent) -> Unit
): CardInfoInputState {
    val textCardNumberState = rememberTextFieldState(initialText = state.cardNumber)
    val textNameState = rememberTextFieldState(initialText = state.name)
    val textExpState = rememberTextFieldState(initialText = state.exp)
    val textCVVState = rememberTextFieldState(initialText = state.cvv)
    val currentState by rememberUpdatedState(state)

    LaunchedEffect(state.cardNumber) {
        if (textCardNumberState.text.toString() != state.cardNumber) {
            textCardNumberState.setTextAndPlaceCursorAtEnd(state.cardNumber)
        }
    }

    LaunchedEffect(state.exp) {
        if (textExpState.text.toString() != state.exp) {
            textExpState.setTextAndPlaceCursorAtEnd(state.exp)
        }
    }

    LaunchedEffect(state.cvv) {
        if (textCVVState.text.toString() != state.cvv) {
            textCVVState.setTextAndPlaceCursorAtEnd(state.cvv)
        }
    }

    LaunchedEffect(textCardNumberState) {
        snapshotFlow { textCardNumberState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.cardNumber) {
                    onIntent(AddCardIntent.OnCardNumberChanged(text))
                }
            }
    }

    LaunchedEffect(textNameState) {
        snapshotFlow { textNameState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.name) {
                    onIntent(AddCardIntent.OnNameOfCardChanged(text))
                }
            }
    }

    LaunchedEffect(textExpState) {
        snapshotFlow { textExpState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.exp) {
                    onIntent(AddCardIntent.OnExpChanged(text))
                }
            }
    }

    LaunchedEffect(textCVVState) {
        snapshotFlow { textCVVState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentState.cvv) {
                    onIntent(AddCardIntent.OnCVVChanged(text))
                }
            }
    }

    return remember(textCardNumberState, textNameState, textExpState, textCVVState) {
        CardInfoInputState(
            cardNumber = textCardNumberState,
            name = textNameState,
            exp = textExpState,
            cvv = textCVVState
        )
    }
}

@Composable
fun AddCardRoute(
    isStandalone: Boolean,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onNavigateToOtp: (AuthNavKey.Otp) -> Unit,
    viewModel: AddCardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppState.current.snackbar
    val inputState = rememberCardInfoInputState(state, viewModel::onIntent)
    val safeBackClick = rememberKeyboardSafeAction(action = onBackClick)

    BackHandler(onBack = safeBackClick)

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is AddCardEffect.NavigateToOtp -> {
                onNavigateToOtp(effect.otpKey.copy(isStandalone = isStandalone))
            }
            is AddCardEffect.ShowToast -> {
                if (effect.isSuccess) {
                    snackbar.showSuccess(effect.message)
                } else {
                    snackbar.showError(effect.message)
                }
            }
        }
    }

    AddCardScreen(
        uiState = state,
        inputState = inputState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onIntent = viewModel::onIntent
    )
}

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
private fun AddCardScreen(
    uiState: AddCardState,
    inputState: CardInfoInputState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AddCardIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AddCardContent(
        uiState = uiState,
        inputState = inputState,
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        onIntent = onIntent,
        modifier = modifier
            .navigationBarsPadding()
            .imePadding()
    )

    if (uiState.isShowCardBrandBottomSheet) {
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        )
        val searchQueryState = rememberTextFieldState()

        LaunchedEffect(searchQueryState) {
            snapshotFlow { searchQueryState.text.toString() }
                .distinctUntilChanged()
                .debounce(300.milliseconds)
                .collect { query -> onIntent(AddCardIntent.OnSearchCardBrand(query)) }
        }

        CardBrandBottomSheet(
            cards = uiState.cardSelection.pickerData,
            selectedCard = uiState.selectedBrand,
            searchQueryState = searchQueryState,
            isLoading = uiState.isCardBrandsLoading,
            onSelectCard = { brand -> onIntent(AddCardIntent.SelectedCardBrand(brand)) },
            onDismiss = { onIntent(AddCardIntent.ToggleCardBrandBottomSheet) },
            sheetState = sheetState
        )
    }
}

@Composable
private fun AddCardContent(
    uiState: AddCardState,
    inputState: CardInfoInputState,
    onBackClick: () -> Unit,
    onCloseClick: () -> Unit,
    onIntent: (AddCardIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    ProgressBarActionLayout(
        progressBarState = StandaloneCardFlowStep.CARD_INFO.toProgressBarState(),
        onBackClick = onBackClick,
        onCloseClick = onCloseClick,
        modifier = modifier
    ) {
        LoadingContent(enabled = uiState.isInitialLoading) { loadingModifier ->
            Column(
                modifier = loadingModifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 24.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.add_card),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.add_card_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AppTextField(
                    state = inputState.cardNumber,
                    enabled = !uiState.isInitialLoading,
                    isLoading = uiState.isInitialLoading,
                    label = stringResource(R.string.card_number),
                    placeholder = uiState.selectedBrand.type.placeholderHint,
                    isError = uiState.errorCardNumber != null,
                    errorMessage = uiState.errorCardNumber?.asString(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    leadingPlaceholderSize = DpSize(28.dp, 20.dp),
                    leadingContent = {
                        CardBrandIcon(
                            iconRes = uiState.selectedBrand.iconRes,
                            contentDescription = uiState.selectedBrand.displayName,
                            modifier = Modifier
                                .size(width = 28.dp, height = 20.dp)
                                .bounceClick(enabled = !uiState.isInitialLoading) {
                                    onIntent(AddCardIntent.ToggleCardBrandBottomSheet)
                                }
                        )
                    },
                    trailingContent = {
                        DropdownChevronIcon(
                            isExpanded = uiState.isShowCardBrandBottomSheet,
                            onClick = { onIntent(AddCardIntent.ToggleCardBrandBottomSheet) },
                            enabled = !uiState.isInitialLoading,
                            expandDescription = stringResource(R.string.select_card_type),
                            collapseDescription = stringResource(R.string.select_card_type)
                        )
                    }
                )

                AppTextField(
                    state = inputState.name,
                    enabled = !uiState.isInitialLoading,
                    isLoading = uiState.isInitialLoading,
                    label = stringResource(R.string.name_on_card),
                    placeholder = stringResource(R.string.name_on_card).uppercase(),
                    isError = uiState.errorName != null,
                    errorMessage = uiState.errorName?.asString(),
                    inputTransformation = InputTransformation.allCaps(Locale.current),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next
                    )
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AppTextField(
                        state = inputState.exp,
                        enabled = !uiState.isInitialLoading,
                        isLoading = uiState.isInitialLoading,
                        label = stringResource(R.string.expiry_date),
                        placeholder = stringResource(R.string.expiry_date_hint),
                        isError = uiState.errorExp != null,
                        errorMessage = uiState.errorExp?.asString(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    AppTextField(
                        state = inputState.cvv,
                        enabled = !uiState.isInitialLoading,
                        isLoading = uiState.isInitialLoading,
                        label = stringResource(R.string.security_code),
                        placeholder = stringResource(R.string.security_code_hint),
                        isError = uiState.errorCvv != null,
                        errorMessage = uiState.errorCvv?.asString(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                AppPrimaryButton(
                    text = stringResource(R.string.continue_action),
                    enabled = uiState.isContinueEnabled,
                    isLoading = uiState.isLoading,
                    onClick = { onIntent(AddCardIntent.Submit) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AddCardScreenPreview(isLoading: Boolean) {
    TradingPreview {
        AddCardScreen(
            uiState = AddCardState(isInitialLoading = isLoading),
            inputState = CardInfoInputState(
                cardNumber = rememberTextFieldState(),
                name = rememberTextFieldState(),
                exp = rememberTextFieldState(),
                cvv = rememberTextFieldState()
            ),
            onBackClick = {},
            onCloseClick = {},
            onIntent = {}
        )
    }
}

@ThemePreviews
@Composable
fun PreviewAddCardScreen() {
    AddCardScreenPreview(isLoading = false)
}

@ThemePreviews
@Composable
private fun PreviewAddCardScreenLoading() {
    AddCardScreenPreview(isLoading = true)
}
