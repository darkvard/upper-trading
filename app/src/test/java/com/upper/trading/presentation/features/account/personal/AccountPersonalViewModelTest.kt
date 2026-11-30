package com.upper.trading.presentation.features.account.personal

import app.cash.turbine.test
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.model.UserSecurityFlags
import com.upper.trading.domain.repository.ProfileRepository
import com.upper.trading.domain.usecase.profile.UpdateProfileUseCase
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class AccountPersonalViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeProfileRepository: FakeProfileRepository
    private lateinit var viewModel: AccountPersonalViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeProfileRepository = FakeProfileRepository()
        viewModel = AccountPersonalViewModel(UpdateProfileUseCase(fakeProfileRepository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun LocalDate.toUtcMillis(): Long =
        atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    @Test
    fun `continue stays disabled until all 3 fields are valid`() {
        assertFalse(viewModel.state.value.isContinueEnabled)

        viewModel.onIntent(AccountPersonalIntent.OnFullNameChanged("John Doe"))
        viewModel.onIntent(AccountPersonalIntent.OnUsernameChanged("john_doe"))
        assertFalse(viewModel.state.value.isContinueEnabled)

        viewModel.onIntent(
            AccountPersonalIntent.OnDatePickerSelected(LocalDate.of(2000, 5, 15).toUtcMillis())
        )
        assertTrue(viewModel.state.value.isContinueEnabled)
    }

    @Test
    fun `underage dob fails validation`() {
        val underage = LocalDate.now().minusYears(17)
        viewModel.onIntent(AccountPersonalIntent.OnDatePickerSelected(underage.toUtcMillis()))

        assertNotNull(viewModel.state.value.dobError)
        assertFalse(viewModel.state.value.isDobValid)
        assertEquals("", viewModel.state.value.dobIso)
    }

    @Test
    fun `exact 18th birthday passes validation`() {
        val exact18 = LocalDate.now().minusYears(18)
        viewModel.onIntent(AccountPersonalIntent.OnDatePickerSelected(exact18.toUtcMillis()))

        assertNull(viewModel.state.value.dobError)
        assertTrue(viewModel.state.value.isDobValid)
    }

    @Test
    fun `future and over-120-year dates fail validation`() {
        viewModel.onIntent(
            AccountPersonalIntent.OnDatePickerSelected(LocalDate.now().plusDays(1).toUtcMillis())
        )
        assertFalse(viewModel.state.value.isDobValid)

        viewModel.onIntent(
            AccountPersonalIntent.OnDatePickerSelected(LocalDate.now().minusYears(121).toUtcMillis())
        )
        assertFalse(viewModel.state.value.isDobValid)
    }

    @Test
    fun `selecting a new date overwrites previously selected dob`() {
        viewModel.onIntent(
            AccountPersonalIntent.OnDatePickerSelected(LocalDate.of(2000, 5, 15).toUtcMillis())
        )
        assertEquals("05/15/2000", viewModel.state.value.dobDisplay)
        assertEquals("2000-05-15", viewModel.state.value.dobIso)

        viewModel.onIntent(
            AccountPersonalIntent.OnDatePickerSelected(LocalDate.of(1995, 12, 1).toUtcMillis())
        )
        assertEquals("12/01/1995", viewModel.state.value.dobDisplay)
        assertEquals("1995-12-01", viewModel.state.value.dobIso)
        assertTrue(viewModel.state.value.isDobValid)
    }

    @Test
    fun `submit normalizes username and formats ISO dob`() = runTest {
        viewModel.onIntent(AccountPersonalIntent.OnFullNameChanged("Robert Robson"))
        viewModel.onIntent(AccountPersonalIntent.OnUsernameChanged("robert.robson"))
        viewModel.onIntent(
            AccountPersonalIntent.OnDatePickerSelected(LocalDate.of(2000, 5, 15).toUtcMillis())
        )

        viewModel.effect.test {
            viewModel.onIntent(AccountPersonalIntent.Submit)
            advanceUntilIdle()
            assertEquals(AccountPersonalEffect.NavigateNext, awaitItem())
            assertEquals("Robert Robson", fakeProfileRepository.lastParams?.fullName)
            assertEquals("@robert.robson", fakeProfileRepository.lastParams?.username)
            assertEquals("2000-05-15", fakeProfileRepository.lastParams?.dateOfBirth)
        }
    }

    private class FakeProfileRepository : ProfileRepository {
        var lastParams: UpdateProfileParams? = null
        private val dummy = UserProfile(
            userId = "u1", email = null, phoneNumber = null, fullName = null, username = null,
            avatarUrl = null, dateOfBirth = null, address = null, security = UserSecurityFlags(),
            kycTier = KycTier.TIER_0_UNVERIFIED, createdAt = null
        )

        override suspend fun getProfile(): Result<UserProfile> = Result.success(dummy)
        override suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile> {
            lastParams = params
            return Result.success(dummy)
        }
        override suspend fun updateAddress(address: UserAddress): Result<UserProfile> = Result.success(dummy)
        override fun observeCachedProfile(): Flow<UserProfile?> = flowOf(dummy)
    }
}
