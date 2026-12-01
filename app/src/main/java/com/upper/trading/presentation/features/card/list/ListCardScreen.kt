package com.upper.trading.presentation.features.card.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upper.trading.R
import com.upper.trading.core.utils.ObserveAsEvents
import com.upper.trading.core.utils.ThemePreviews
import com.upper.trading.core.utils.TradingPreview
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.CardType
import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.presentation.components.button.AppPrimaryButton
import com.upper.trading.presentation.components.dialog.AppDialogData
import com.upper.trading.presentation.components.dialog.DialogType
import com.upper.trading.presentation.components.layout.ProgressBarActionLayout
import com.upper.trading.presentation.components.snackbar.AppSnackbarAnimationDefaults
import com.upper.trading.presentation.components.state.LocalAppState
import com.upper.trading.presentation.features.card.list.component.ListCardShimmerContent
import com.upper.trading.presentation.features.card.list.component.SwipeableCardRow
import com.upper.trading.presentation.navigation.StandaloneCardFlowStep
import com.upper.trading.presentation.theme.AppColor
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ListCardRoute(
    addedCardId: String?,
    onCloseClick: () -> Unit,
    onAddCardClick: () -> Unit,
    viewModel: ListCardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val appState = LocalAppState.current
    val snackbar = appState.snackbar
    val topSnackbar = appState.topSnackbar
    val appDialog = appState.dialog

    LaunchedEffect(addedCardId) {
        if (!addedCardId.isNullOrBlank()) {
            viewModel.onIntent(ListCardIntent.OnCardAdded(addedCardId))
        }
    }

    LaunchedEffect(state.pendingDeleteCard) {
        val target = state.pendingDeleteCard ?: return@LaunchedEffect
        val lastDigits = target.maskedNumber.takeLast(4)
        appDialog.show(
            AppDialogData(
                type = DialogType.CONFIRMATION,
                icon = Icons.Rounded.DeleteOutline,
                primaryColor = AppColor.error,
                title = UiText.StringResource(R.string.dialog_delete_card_title),
                description = UiText.StringResource(R.string.dialog_delete_card_desc, lastDigits),
                confirmName = UiText.StringResource(R.string.dialog_delete_confirm),
                dismissName = UiText.StringResource(R.string.cancel),
                onConfirm = { viewModel.onIntent(ListCardIntent.ConfirmDeleteCard) },
                onDismiss = { viewModel.onIntent(ListCardIntent.DismissDeleteDialog) }
            )
        )
    }

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            ListCardEffect.NavigateToAddCard -> onAddCardClick()
            ListCardEffect.ShowAddedSuccessNotification -> {
                topSnackbar.showSuccess(
                    title = UiText.StringResource(R.string.card_added_success),
                    durationMillis = AppSnackbarAnimationDefaults.DURATION_LONG_MS
                )
            }
            is ListCardEffect.ShowToast -> {
                if (effect.isSuccess) {
                    snackbar.showSuccess(effect.message)
                } else {
                    snackbar.showError(effect.message)
                }
            }
        }
    }

    ListCardScreen(
        state = state,
        onCloseClick = onCloseClick,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun ListCardScreen(
    state: ListCardState,
    onCloseClick: () -> Unit,
    onIntent: (ListCardIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    ProgressBarActionLayout(
        progressBarState = StandaloneCardFlowStep.CARD_LIST.toProgressBarState(),
        onBackClick = null,
        onCloseClick = onCloseClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            if (state.isLoading && state.items.isEmpty()) {
                ListCardShimmerContent(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 24.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.card_list),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
                )

                if (state.items.isEmpty()) {
                    EmptyCardListState(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.items,
                            key = { it.card.id }
                        ) { item ->
                            SwipeableCardRow(
                                card = item.card,
                                isRevealed = item.isSwipeRevealed,
                                onRevealChange = { revealed ->
                                    onIntent(ListCardIntent.ToggleCardSwipe(item.card.id, revealed))
                                },
                                onDeleteClick = {
                                    onIntent(ListCardIntent.RequestDeleteCard(item.card))
                                }
                            )
                        }
                    }
                }
            }

            AppPrimaryButton(
                text = stringResource(R.string.add_your_card),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                },
                enabled = !state.isDeleting,
                isLoading = state.isDeleting,
                onClick = { onIntent(ListCardIntent.AddNewCardClick) },
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun EmptyCardListState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CreditCard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = stringResource(R.string.no_cards_linked),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.no_cards_linked_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@ThemePreviews
@Composable
fun PreviewListCardScreen() {
    TradingPreview {
        ListCardScreen(
            state = ListCardState(
                items = persistentListOf(
                    CardItem(
                        card = LinkedCard(
                            id = "1",
                            type = CardType.MASTER_CARD,
                            maskedNumber = "**** **** **** **34",
                            nameOnCard = "ROBERT ROBSON",
                            expiryMmYy = "08/28",
                            isVerified = true,
                            isDefault = true,
                            iconRes = R.drawable.img_card_global_mastercard
                        )
                    )
                )
            ),
            onCloseClick = {},
            onIntent = {}
        )
    }
}

@ThemePreviews
@Composable
fun PreviewListCardScreenShimmer() {
    TradingPreview {
        ListCardScreen(
            state = ListCardState(isLoading = true),
            onCloseClick = {},
            onIntent = {}
        )
    }
}
