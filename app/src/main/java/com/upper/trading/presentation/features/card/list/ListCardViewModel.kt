package com.upper.trading.presentation.features.card.list

import androidx.lifecycle.viewModelScope
import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.usecase.card.DeleteCardUseCase
import com.upper.trading.domain.usecase.card.FetchLinkedCardsUseCase
import com.upper.trading.domain.usecase.card.ObserveLinkedCardsUseCase
import com.upper.trading.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListCardViewModel @Inject constructor(
    private val observeLinkedCardsUseCase: ObserveLinkedCardsUseCase,
    private val fetchLinkedCardsUseCase: FetchLinkedCardsUseCase,
    private val deleteCardUseCase: DeleteCardUseCase
) : BaseViewModel<ListCardState, ListCardIntent, ListCardEffect>(
    initialState = ListCardState(isLoading = true)
) {
    private var revealedCardId: String? = null
    private var lastNotifiedCardId: String? = null

    init {
        observeCards()
        refreshCards()
    }

    private fun observeCards() {
        viewModelScope.launch {
            observeLinkedCardsUseCase().collect { linkedCards ->
                setState {
                    copy(
                        items = linkedCards.map { card ->
                            CardItem(
                                card = card,
                                isSwipeRevealed = card.id == revealedCardId
                            )
                        }.toImmutableList(),
                        isLoading = if (linkedCards.isNotEmpty()) false else isLoading
                    )
                }
            }
        }
    }

    override fun onIntent(intent: ListCardIntent) {
        when (intent) {
            is ListCardIntent.OnCardAdded -> {
                if (intent.cardId.isNotBlank() && intent.cardId != lastNotifiedCardId) {
                    lastNotifiedCardId = intent.cardId
                    sendEffect(ListCardEffect.ShowAddedSuccessNotification)
                }
            }

            ListCardIntent.RefreshCards -> refreshCards()

            is ListCardIntent.ToggleCardSwipe -> {
                revealedCardId = if (intent.revealed) intent.cardId else null
                setState {
                    copy(
                        items = items.map { item ->
                            item.copy(isSwipeRevealed = item.card.id == revealedCardId)
                        }.toImmutableList()
                    )
                }
            }

            is ListCardIntent.RequestDeleteCard -> {
                setState { copy(pendingDeleteCard = intent.card) }
            }

            ListCardIntent.ConfirmDeleteCard -> confirmDeleteCard()

            ListCardIntent.DismissDeleteDialog -> {
                setState { copy(pendingDeleteCard = null) }
            }

            ListCardIntent.AddNewCardClick -> {
                sendEffect(ListCardEffect.NavigateToAddCard)
            }
        }
    }

    private fun refreshCards() {
        viewModelScope.launch {
            setState { copy(isLoading = items.isEmpty()) }
            fetchLinkedCardsUseCase().onFailure { error ->
                val message = error.message?.takeIf { it.isNotBlank() }
                    ?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(R.string.error_generic)
                sendEffect(ListCardEffect.ShowToast(isSuccess = false, message = message))
            }
            setState { copy(isLoading = false) }
        }
    }

    private fun confirmDeleteCard() {
        val targetCard = currentState.pendingDeleteCard ?: return
        if (currentState.isDeleting) return

        viewModelScope.launch {
            setState { copy(isDeleting = true, pendingDeleteCard = null) }
            deleteCardUseCase(targetCard.id).fold(
                onSuccess = {
                    if (revealedCardId == targetCard.id) revealedCardId = null
                    setState { copy(isDeleting = false) }
                    sendEffect(
                        ListCardEffect.ShowToast(
                            isSuccess = true,
                            message = UiText.StringResource(R.string.card_deleted_success)
                        )
                    )
                },
                onFailure = { error ->
                    setState { copy(isDeleting = false) }
                    val message = error.message?.takeIf { it.isNotBlank() }
                        ?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(R.string.error_generic)
                    sendEffect(ListCardEffect.ShowToast(isSuccess = false, message = message))
                }
            )
        }
    }
}
