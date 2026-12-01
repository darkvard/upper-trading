package com.upper.trading.presentation.features.card.list

import app.cash.turbine.test
import com.upper.trading.domain.model.AddCardParams
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardGroup
import com.upper.trading.domain.model.CardType
import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.domain.repository.CardRepository
import com.upper.trading.domain.usecase.card.DeleteCardUseCase
import com.upper.trading.domain.usecase.card.FetchLinkedCardsUseCase
import com.upper.trading.domain.usecase.card.ObserveLinkedCardsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListCardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var cardRepository: FakeCardRepository
    private lateinit var viewModel: ListCardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        cardRepository = FakeCardRepository()
        viewModel = ListCardViewModel(
            observeLinkedCardsUseCase = ObserveLinkedCardsUseCase(cardRepository),
            fetchLinkedCardsUseCase = FetchLinkedCardsUseCase(cardRepository),
            deleteCardUseCase = DeleteCardUseCase(cardRepository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `swipe reveals only one card at a time and confirm delete removes card`() = runTest {
        advanceUntilIdle()
        assertEquals(2, viewModel.state.value.items.size)

        viewModel.onIntent(ListCardIntent.ToggleCardSwipe("c1", true))
        assertTrue(viewModel.state.value.items[0].isSwipeRevealed)
        assertFalse(viewModel.state.value.items[1].isSwipeRevealed)

        viewModel.onIntent(ListCardIntent.RequestDeleteCard(viewModel.state.value.items[0].card))
        assertEquals("c1", viewModel.state.value.pendingDeleteCard?.id)

        viewModel.effect.test {
            viewModel.onIntent(ListCardIntent.ConfirmDeleteCard)
            advanceUntilIdle()

            val toast = awaitItem() as ListCardEffect.ShowToast
            assertTrue(toast.isSuccess)
            assertNull(viewModel.state.value.pendingDeleteCard)
            assertEquals(1, viewModel.state.value.items.size)
            assertEquals("c2", viewModel.state.value.items[0].card.id)
        }
    }

    @Test
    fun `OnCardAdded emits ShowAddedSuccessNotification once per distinct cardId`() = runTest {
        advanceUntilIdle()
        viewModel.effect.test {
            viewModel.onIntent(ListCardIntent.OnCardAdded("card-1"))
            advanceUntilIdle()
            assertEquals(ListCardEffect.ShowAddedSuccessNotification, awaitItem())

            // Duplicate event for same cardId does not re-trigger
            viewModel.onIntent(ListCardIntent.OnCardAdded("card-1"))
            advanceUntilIdle()
            expectNoEvents()

            // New cardId triggers again
            viewModel.onIntent(ListCardIntent.OnCardAdded("card-2"))
            advanceUntilIdle()
            assertEquals(ListCardEffect.ShowAddedSuccessNotification, awaitItem())
        }
    }

    private class FakeCardRepository : CardRepository {
        private val cardsFlow = MutableStateFlow(
            listOf(
                LinkedCard("c1", CardType.MASTER_CARD, "**** **** **** **34", "ROBERT", "08/28", true, true),
                LinkedCard("c2", CardType.VISA, "**** **** **** **11", "ROBERT", "09/29", true, false)
            )
        )

        override suspend fun getCardBrands(): List<CardBrand> = emptyList()
        override suspend fun getGroupedCardBrands(): Map<CardGroup, List<CardBrand>> = emptyMap()
        override suspend fun getPopularCardBrands(): List<CardBrand> = emptyList()
        override suspend fun getDefaultCardBrand(): CardBrand = CardBrand()
        override fun getCardBrandByType(type: CardType): CardBrand = CardBrand(type)
        override fun observeLinkedCards(): Flow<List<LinkedCard>> = cardsFlow
        override suspend fun isCardAlreadyAddedLocally(cardNumber: String): Boolean = false
        override suspend fun fetchLinkedCards(): Result<List<LinkedCard>> = Result.success(cardsFlow.value)
        override suspend fun addCard(params: AddCardParams): Result<String> = Result.success("c3")
        override suspend fun verifyCardOtp(cardId: String, otpCode: String): Result<LinkedCard> = error("unused")
        override suspend fun deleteCard(cardId: String): Result<Unit> {
            cardsFlow.value = cardsFlow.value.filterNot { it.id == cardId }
            return Result.success(Unit)
        }
    }
}
