package com.upper.trading.presentation.features.card.add

import app.cash.turbine.test
import com.upper.trading.domain.model.AddCardParams
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardGroup
import com.upper.trading.domain.model.CardType
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.model.UserSecurityFlags
import com.upper.trading.domain.repository.CardRepository
import com.upper.trading.domain.repository.ProfileRepository
import com.upper.trading.domain.usecase.card.AddCardUseCase
import com.upper.trading.domain.usecase.card.CheckDuplicateCardUseCase
import com.upper.trading.domain.usecase.card.GetCardBrandsUseCase
import com.upper.trading.domain.usecase.card.SearchCardBrandsUseCase
import com.upper.trading.domain.usecase.profile.GetProfileUseCase
import com.upper.trading.domain.validator.CardValidator
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.navigation.OtpFlowType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddCardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var cardRepository: FakeCardRepository
    private lateinit var profileRepository: FakeProfileRepository
    private lateinit var viewModel: AddCardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        cardRepository = FakeCardRepository()
        profileRepository = FakeProfileRepository()
        viewModel = AddCardViewModel(
            getCardBrandsUseCase = GetCardBrandsUseCase(testDispatcher, cardRepository),
            searchCardBrandsUseCase = SearchCardBrandsUseCase(testDispatcher, cardRepository),
            checkDuplicateCardUseCase = CheckDuplicateCardUseCase(cardRepository),
            addCardUseCase = AddCardUseCase(cardRepository),
            getProfileUseCase = GetProfileUseCase(profileRepository),
            cardRepository = cardRepository,
            cardValidator = CardValidator()
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `selecting brand from bottom sheet updates CVV length constraints and revalidates`() = runTest {
        advanceUntilIdle()
        viewModel.onIntent(AddCardIntent.OnCVVChanged("123"))
        assertTrue(viewModel.state.value.isCvvValid)

        val amex = CardBrand(type = CardType.AMERICAN_EXPRESS, displayName = "American Express", group = CardGroup.GLOBAL)
        viewModel.onIntent(AddCardIntent.SelectedCardBrand(amex))

        assertEquals(CardType.AMERICAN_EXPRESS, viewModel.state.value.selectedBrand.type)
        assertFalse(viewModel.state.value.isCvvValid)

        viewModel.onIntent(AddCardIntent.OnCVVChanged("1234"))
        assertTrue(viewModel.state.value.isCvvValid)
        assertEquals(CardType.AMERICAN_EXPRESS.placeholderHint, viewModel.state.value.selectedBrand.type.placeholderHint)
    }

    @Test
    fun `expiry input appends slash immediately after 2nd digit and deletes cleanly on backspace`() = runTest {
        advanceUntilIdle()
        viewModel.onIntent(AddCardIntent.OnExpChanged("0"))
        assertEquals("0", viewModel.state.value.exp)

        viewModel.onIntent(AddCardIntent.OnExpChanged("08"))
        assertEquals("08/", viewModel.state.value.exp)

        // Simulate backspace removing the trailing slash
        viewModel.onIntent(AddCardIntent.OnExpChanged("08"))
        assertEquals("0", viewModel.state.value.exp)

        // Full MM/YY input
        viewModel.onIntent(AddCardIntent.OnExpChanged("08"))
        viewModel.onIntent(AddCardIntent.OnExpChanged("08/30"))
        assertEquals("08/30", viewModel.state.value.exp)
        assertTrue(viewModel.state.value.isExpValid)
    }

    @Test
    fun `clearing card number preserves manually selected brand and resets auto-detected brand`() = runTest {
        advanceUntilIdle()

        // 1. Auto-detected mode: typing 4111 detects VISA, clearing resets to UNKNOWN
        viewModel.onIntent(AddCardIntent.OnCardNumberChanged("4111"))
        assertEquals(CardType.VISA, viewModel.state.value.selectedBrand.type)
        viewModel.onIntent(AddCardIntent.OnCardNumberChanged(""))
        assertEquals(CardType.UNKNOWN, viewModel.state.value.selectedBrand.type)

        // 2. Manual selection mode: selecting JCB, typing then clearing preserves JCB
        val jcb = CardBrand(type = CardType.JCB, displayName = "JCB", group = CardGroup.GLOBAL)
        viewModel.onIntent(AddCardIntent.SelectedCardBrand(jcb))
        assertTrue(viewModel.state.value.isManualBrandSelected)

        viewModel.onIntent(AddCardIntent.OnCardNumberChanged("3528"))
        viewModel.onIntent(AddCardIntent.OnCardNumberChanged(""))
        assertEquals(CardType.JCB, viewModel.state.value.selectedBrand.type)
        assertTrue(viewModel.state.value.isManualBrandSelected)
    }

    @Test
    fun `submit valid card calls API and navigates to OTP with ADD_CARD flowType and autoSendOtp false`() = runTest {
        advanceUntilIdle()
        viewModel.onIntent(AddCardIntent.OnCardNumberChanged("4111111111111111"))
        viewModel.onIntent(AddCardIntent.OnNameOfCardChanged("ROBERT ROBSON"))
        viewModel.onIntent(AddCardIntent.OnExpChanged("0830"))
        viewModel.onIntent(AddCardIntent.OnCVVChanged("123"))

        assertEquals(CardType.VISA, viewModel.state.value.selectedBrand.type)
        assertTrue(viewModel.state.value.isContinueEnabled)

        viewModel.effect.test {
            viewModel.onIntent(AddCardIntent.Submit)
            advanceUntilIdle()

            val effect = awaitItem() as AddCardEffect.NavigateToOtp
            assertEquals(OtpFlowType.ADD_CARD, effect.otpKey.flowType)
            assertEquals("card-123", effect.otpKey.cardId)
            assertFalse(effect.otpKey.autoSendOtp)
            assertEquals(AuthInputMode.PHONE, effect.otpKey.inputMode)
            assertEquals("+84912345678", effect.otpKey.phoneNumber)
        }
    }

    @Test
    fun `submit duplicate local card stops before API call and emits error toast`() = runTest {
        advanceUntilIdle()
        cardRepository.duplicateExistsLocally = true
        viewModel.onIntent(AddCardIntent.OnCardNumberChanged("4111111111111111"))
        viewModel.onIntent(AddCardIntent.OnNameOfCardChanged("OTHER NAME"))
        viewModel.onIntent(AddCardIntent.OnExpChanged("12/31"))
        viewModel.onIntent(AddCardIntent.OnCVVChanged("999"))

        viewModel.effect.test {
            viewModel.onIntent(AddCardIntent.Submit)
            advanceUntilIdle()

            val toast = awaitItem() as AddCardEffect.ShowToast
            assertFalse(toast.isSuccess)
            assertEquals(0, cardRepository.addCardCalls)
            assertFalse(viewModel.state.value.isCardNumberValid)
            assertTrue(viewModel.state.value.errorCardNumber != null)
        }
    }

    private class FakeCardRepository : CardRepository {
        var duplicateExistsLocally: Boolean = false
        var addCardCalls: Int = 0
        private val brands = CardType.selectableTypes.map { CardBrand(type = it) }
        override suspend fun getCardBrands(): List<CardBrand> = brands
        override suspend fun getGroupedCardBrands(): Map<CardGroup, List<CardBrand>> = brands.groupBy { it.group }
        override suspend fun getPopularCardBrands(): List<CardBrand> = brands.take(3)
        override suspend fun getDefaultCardBrand(): CardBrand = CardBrand(type = CardType.UNKNOWN)
        override fun getCardBrandByType(type: CardType): CardBrand = CardBrand(type = type)
        override fun observeLinkedCards(): Flow<List<LinkedCard>> = flowOf(emptyList())
        override suspend fun isCardAlreadyAddedLocally(cardNumber: String): Boolean = duplicateExistsLocally
        override suspend fun fetchLinkedCards(): Result<List<LinkedCard>> = Result.success(emptyList())
        override suspend fun addCard(params: AddCardParams): Result<String> {
            addCardCalls++
            return Result.success("card-123")
        }
        override suspend fun verifyCardOtp(cardId: String, otpCode: String): Result<LinkedCard> = error("unused")
        override suspend fun deleteCard(cardId: String): Result<Unit> = Result.success(Unit)
    }

    private class FakeProfileRepository : ProfileRepository {
        private val profile = UserProfile(
            userId = "u1",
            email = "robert@gmail.com",
            phoneNumber = "+84912345678",
            fullName = "Robert Robson",
            username = "@rob",
            avatarUrl = null,
            dateOfBirth = "2000-01-01",
            address = UserAddress("123 St", "Paris", "75001", "FR"),
            security = UserSecurityFlags(),
            kycTier = KycTier.TIER_0_UNVERIFIED,
            createdAt = null
        )
        override suspend fun getProfile(): Result<UserProfile> = Result.success(profile)
        override suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile> = Result.success(profile)
        override suspend fun updateAddress(address: UserAddress): Result<UserProfile> = Result.success(profile)
        override fun observeCachedProfile(): Flow<UserProfile?> = flowOf(profile)
    }
}
