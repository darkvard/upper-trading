package com.upper.trading.presentation.features.account.address

import app.cash.turbine.test
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.model.UserSecurityFlags
import com.upper.trading.domain.repository.CountryRepository
import com.upper.trading.domain.repository.ProfileRepository
import com.upper.trading.domain.usecase.country.GetCountryUseCase
import com.upper.trading.domain.usecase.country.SearchCountryUseCase
import com.upper.trading.domain.usecase.profile.GetProfileUseCase
import com.upper.trading.domain.usecase.profile.UpdateAddressUseCase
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountAddressViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeProfileRepository: FakeProfileRepository
    private lateinit var fakeCountryRepository: FakeCountryRepository
    private lateinit var viewModel: AccountAddressViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeProfileRepository = FakeProfileRepository()
        fakeCountryRepository = FakeCountryRepository()
        viewModel = AccountAddressViewModel(
            getProfileUseCase = GetProfileUseCase(fakeProfileRepository),
            updateProfileUseCase = UpdateProfileUseCase(fakeProfileRepository),
            updateAddressUseCase = UpdateAddressUseCase(fakeProfileRepository),
            getCountryUseCase = GetCountryUseCase(testDispatcher, fakeCountryRepository),
            searchCountryUseCase = SearchCountryUseCase(testDispatcher, fakeCountryRepository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `picker becomes ready when opened before countries finish loading`() = runTest {
        viewModel.onIntent(AccountAddressIntent.ToggleCountryBottomSheetVisibility)
        assertTrue(viewModel.state.value.isCountryLoading)

        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.isShowCountryBottomSheet)
        assertFalse(state.isCountryLoading)
        assertTrue(state.country.pickerData.groupedCountries.isNotEmpty())
    }

    @Test
    fun `submit sends selected country code and address fields`() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isContinueEnabled)

        val france = Country(code = "FR", name = "France", dialCode = "+33", flagRes = 0)
        viewModel.onIntent(AccountAddressIntent.SelectedCountry(france))
        viewModel.onIntent(AccountAddressIntent.OnCityChanged("Paris"))
        viewModel.onIntent(AccountAddressIntent.OnAddressLineChanged("123 Rue de Rivoli"))
        viewModel.onIntent(AccountAddressIntent.OnPostcodeChanged("75001"))

        assertTrue(viewModel.state.value.isContinueEnabled)

        viewModel.effect.test {
            viewModel.onIntent(AccountAddressIntent.Submit)
            advanceUntilIdle()
            assertEquals(AccountAddressEffect.NavigateNext, awaitItem())
            assertEquals("FR", fakeProfileRepository.lastAddress?.countryCode)
            assertEquals("Paris", fakeProfileRepository.lastAddress?.city)
            assertEquals("123 Rue de Rivoli", fakeProfileRepository.lastAddress?.addressLine)
            assertEquals("75001", fakeProfileRepository.lastAddress?.postcode)
        }
    }

    @Test
    fun `prefills address only when step 1 is already completed`() = runTest {
        val completedRepo = FakeProfileRepository(
            cachedProfile = UserProfile(
                userId = "u1", email = null, phoneNumber = null, fullName = "Robert Robson",
                username = "@robert.robson", avatarUrl = null, dateOfBirth = "2000-05-15",
                address = UserAddress("123 Le Loi", "Ho Chi Minh", "700000", "VN"),
                security = UserSecurityFlags(), kycTier = KycTier.TIER_0_UNVERIFIED, createdAt = null
            )
        )
        val completedVm = AccountAddressViewModel(
            getProfileUseCase = GetProfileUseCase(completedRepo),
            updateProfileUseCase = UpdateProfileUseCase(completedRepo),
            updateAddressUseCase = UpdateAddressUseCase(completedRepo),
            getCountryUseCase = GetCountryUseCase(testDispatcher, fakeCountryRepository),
            searchCountryUseCase = SearchCountryUseCase(testDispatcher, fakeCountryRepository)
        )
        advanceUntilIdle()
        assertEquals("VN", completedVm.state.value.country.defaultCountry.code)
        assertEquals("Ho Chi Minh", completedVm.state.value.city)
        assertEquals("123 Le Loi", completedVm.state.value.addressLine)
        assertEquals("700000", completedVm.state.value.postcode)
        assertTrue(completedVm.state.value.isContinueEnabled)

        completedVm.effect.test {
            completedVm.onIntent(AccountAddressIntent.Submit)
            advanceUntilIdle()
            assertEquals(AccountAddressEffect.NavigateNext, awaitItem())
            assertEquals(0, completedRepo.updateAddressCalls)

            completedVm.onIntent(AccountAddressIntent.OnCityChanged("Da Nang"))
            completedVm.onIntent(AccountAddressIntent.Submit)
            advanceUntilIdle()
            assertEquals(AccountAddressEffect.NavigateNext, awaitItem())
            assertEquals(1, completedRepo.updateAddressCalls)
            assertEquals("Da Nang", completedRepo.lastAddress?.city)
        }
    }

    private class FakeProfileRepository(
        cachedProfile: UserProfile? = null
    ) : ProfileRepository {
        var lastAddress: UserAddress? = null
        var updateAddressCalls: Int = 0
        private val dummy = cachedProfile ?: UserProfile(
            userId = "u1", email = null, phoneNumber = null, fullName = null, username = null,
            avatarUrl = null, dateOfBirth = null, address = null, security = UserSecurityFlags(),
            kycTier = KycTier.TIER_0_UNVERIFIED, createdAt = null
        )

        override suspend fun getProfile(): Result<UserProfile> = Result.success(dummy)
        override suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile> = Result.success(dummy)
        override suspend fun updateAddress(address: UserAddress): Result<UserProfile> {
            updateAddressCalls++
            lastAddress = address
            return Result.success(dummy)
        }
        override fun observeCachedProfile(): Flow<UserProfile?> = flowOf(dummy)
    }

    private class FakeCountryRepository : CountryRepository {
        private val vn = Country(code = "VN", name = "Vietnam", dialCode = "+84", flagRes = 0)
        override suspend fun getCountries(): List<Country> = listOf(vn)
        override suspend fun getDefaultCountry(): Country = vn
        override suspend fun getGroupedCountries(): Map<Char, List<Country>> = mapOf('V' to listOf(vn))
        override suspend fun getPopularCountries(): List<Country> = listOf(vn)
        override fun getCountryByCode(code: String): Country? = if (code == "VN") vn else null
        override suspend fun getDeviceCountryCode(): String = "VN"
    }
}
