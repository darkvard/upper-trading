package com.upper.trading.presentation.features.account.personal

import app.cash.turbine.test
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.model.UserSecurityFlags
import com.upper.trading.domain.repository.ProfileRepository
import com.upper.trading.domain.usecase.profile.GetProfileUseCase
import com.upper.trading.domain.usecase.profile.UpdateProfileUseCase
import com.upper.trading.domain.validator.AccountProfileValidator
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
        viewModel = AccountPersonalViewModel(
            getProfileUseCase = GetProfileUseCase(fakeProfileRepository),
            updateProfileUseCase = UpdateProfileUseCase(fakeProfileRepository),
            profileValidator = AccountProfileValidator()
        )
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
    fun `any selected date passes validation without age restriction`() {
        val recentDate = LocalDate.now().minusYears(5)
        viewModel.onIntent(AccountPersonalIntent.OnDatePickerSelected(recentDate.toUtcMillis()))

        assertNull(viewModel.state.value.dobError)
        assertTrue(viewModel.state.value.isDobValid)
        assertEquals(recentDate.toString(), viewModel.state.value.dobIso)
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

    @Test
    fun `prefills personal info only when step 1 is already completed`() = runTest {
        val incompleteRepo = FakeProfileRepository(
            cachedProfile = UserProfile(
                userId = "u1", email = null, phoneNumber = null, fullName = "Partial User",
                username = "@partial", avatarUrl = null, dateOfBirth = "2000-05-15",
                address = null, security = UserSecurityFlags(),
                kycTier = KycTier.TIER_0_UNVERIFIED, createdAt = null
            )
        )
        val incompleteVm = AccountPersonalViewModel(
            getProfileUseCase = GetProfileUseCase(incompleteRepo),
            updateProfileUseCase = UpdateProfileUseCase(incompleteRepo),
            profileValidator = AccountProfileValidator()
        )
        advanceUntilIdle()
        assertEquals("", incompleteVm.state.value.fullName)
        assertFalse(incompleteVm.state.value.isContinueEnabled)

        val completedRepo = FakeProfileRepository(
            cachedProfile = UserProfile(
                userId = "u1", email = null, phoneNumber = null, fullName = "Robert Robson",
                username = "@robert.robson", avatarUrl = null, dateOfBirth = "2000-05-15",
                address = UserAddress("123 Main St", "Hanoi", "100000", "VN"),
                security = UserSecurityFlags(), kycTier = KycTier.TIER_0_UNVERIFIED, createdAt = null
            )
        )
        val completedVm = AccountPersonalViewModel(
            getProfileUseCase = GetProfileUseCase(completedRepo),
            updateProfileUseCase = UpdateProfileUseCase(completedRepo),
            profileValidator = AccountProfileValidator()
        )
        advanceUntilIdle()
        assertEquals("Robert Robson", completedVm.state.value.fullName)
        assertEquals("@robert.robson", completedVm.state.value.username)
        assertEquals("05/15/2000", completedVm.state.value.dobDisplay)
        assertEquals("2000-05-15", completedVm.state.value.dobIso)
        assertTrue(completedVm.state.value.isContinueEnabled)
        assertFalse(completedVm.state.value.hasUnsavedInput)

        completedVm.effect.test {
            completedVm.onIntent(AccountPersonalIntent.Submit)
            advanceUntilIdle()
            assertEquals(AccountPersonalEffect.NavigateNext, awaitItem())
            assertEquals(0, completedRepo.updateProfileCalls)

            completedVm.onIntent(AccountPersonalIntent.OnFullNameChanged("Robert Updated"))
            assertTrue(completedVm.state.value.hasUnsavedInput)
            completedVm.onIntent(AccountPersonalIntent.Submit)
            advanceUntilIdle()
            assertEquals(AccountPersonalEffect.NavigateNext, awaitItem())
            assertEquals(1, completedRepo.updateProfileCalls)
            assertEquals("Robert Updated", completedRepo.lastParams?.fullName)
            assertFalse(completedVm.state.value.hasUnsavedInput)
        }
    }

    private class FakeProfileRepository(
        cachedProfile: UserProfile? = null
    ) : ProfileRepository {
        var lastParams: UpdateProfileParams? = null
        var updateProfileCalls: Int = 0
        private val dummy = cachedProfile ?: UserProfile(
            userId = "u1", email = null, phoneNumber = null, fullName = null, username = null,
            avatarUrl = null, dateOfBirth = null, address = null, security = UserSecurityFlags(),
            kycTier = KycTier.TIER_0_UNVERIFIED, createdAt = null
        )

        override suspend fun getProfile(): Result<UserProfile> = Result.success(dummy)
        override suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile> {
            updateProfileCalls++
            lastParams = params
            return Result.success(dummy)
        }
        override suspend fun updateAddress(address: UserAddress): Result<UserProfile> = Result.success(dummy)
        override fun observeCachedProfile(): Flow<UserProfile?> = flowOf(dummy)
    }
}
