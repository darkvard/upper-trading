package com.upper.trading.presentation.features.card.list

import androidx.compose.runtime.Immutable
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.presentation.base.UiEffect
import com.upper.trading.presentation.base.UiIntent
import com.upper.trading.presentation.base.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class ListCardState(
    val items: ImmutableList<CardItem> = persistentListOf(),
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val pendingDeleteCard: LinkedCard? = null,
) : UiState

@Immutable
data class CardItem(
    val card: LinkedCard,
    val isSwipeRevealed: Boolean = false
)

sealed interface ListCardIntent : UiIntent {
    data class OnCardAdded(val cardId: String) : ListCardIntent
    data object RefreshCards : ListCardIntent
    data class ToggleCardSwipe(val cardId: String, val revealed: Boolean) : ListCardIntent
    data class RequestDeleteCard(val card: LinkedCard) : ListCardIntent
    data object ConfirmDeleteCard : ListCardIntent
    data object DismissDeleteDialog : ListCardIntent
    data object AddNewCardClick : ListCardIntent
}

sealed interface ListCardEffect : UiEffect {
    data object NavigateToAddCard : ListCardEffect
    data object ShowAddedSuccessNotification : ListCardEffect
    data class ShowToast(val isSuccess: Boolean, val message: UiText) : ListCardEffect
}
