package com.upper.trading.presentation.features.account.contact

import app.cash.turbine.test
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.KycTier
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.domain.model.UpdateProfileParams
import com.upper.trading.domain.model.UserAddress
import com.upper.trading.domain.model.UserProfile
import com.upper.trading.domain.model.UserSecurityFlags
import com.upper.trading.domain.repository.CountryRepository
import com.upper.trading.domain.repository.ProfileRepository
import com.upper.trading.domain.storage.UserSessionDataStorage
import com.upper.trading.domain.usecase.country.GetCountryUseCase
import com.upper.trading.domain.usecase.country.SearchCountryUseCase
import com.upper.trading.domain.usecase.profile.GetProfileUseCase
import com.upper.trading.domain.usecase.profile.UpdateProfileUseCase
import com.upper.trading.domain.validator.UserCredentialValidator
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.navigation.OtpFlowType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
class AccountContactViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when profile has email and no phone, mode is PHONE and submit saves phone then navigates to OTP`() =
        runTest {
            val profileRepo = FakeProfileRepository(email = "user@gmail.com", phone = null)
            val storage = FakeUserSessionDataStorage().apply { contactCompleted = true }
            val vm = createViewModel(profileRepo, storage)
            advanceUntilIdle()

            assertEquals(AuthInputMode.PHONE, vm.state.value.inputMode)

            vm.onIntent(AccountContactIntent.OnPhoneChanged("912345678"))
            assertTrue(vm.state.value.isContinueEnabled)

            vm.effect.test {
                vm.onIntent(AccountContactIntent.Submit)
                advanceUntilIdle()
                val effect = awaitItem() as AccountContactEffect.NavigateToOtp
                assertEquals(OtpFlowType.ACCOUNT_CONTACT, effect.otpKey.flowType)
                assertEquals(AuthInputMode.PHONE, effect.otpKey.inputMode)
                assertEquals("912345678", effect.otpKey.phoneNumber)
                assertFalse(effect.otpKey.autoSendOtp)
                assertEquals("+84912345678", profileRepo.lastUpdateParams?.phoneNumber)
                assertEquals(null, profileRepo.lastUpdateParams?.email)
                assertFalse(storage.contactCompleted)
            }
        }

    @Test
    fun `when profile has phone and no email, mode is EMAIL`() = runTest {
        val profileRepo = FakeProfileRepository(email = null, phone = "+84912345678")
        val vm = createViewModel(profileRepo)
        advanceUntilIdle()

        assertEquals(AuthInputMode.EMAIL, vm.state.value.inputMode)

        vm.onIntent(AccountContactIntent.OnEmailChanged("user@gmail.com"))
        assertTrue(vm.state.value.isContinueEnabled)

        vm.effect.test {
            vm.onIntent(AccountContactIntent.Submit)
            advanceUntilIdle()

            val effect = awaitItem() as AccountContactEffect.NavigateToOtp
            assertEquals(AuthInputMode.EMAIL, effect.otpKey.inputMode)
            assertEquals("user@gmail.com", effect.otpKey.email)
            assertEquals("user@gmail.com", profileRepo.lastUpdateParams?.email)
            assertEquals(null, profileRepo.lastUpdateParams?.phoneNumber)
        }
    }

    @Test
    fun `when profile has neither email nor phone, mode defaults to EMAIL`() = runTest {
        val vm = createViewModel(FakeProfileRepository(email = null, phone = null))
        advanceUntilIdle()
        assertEquals(AuthInputMode.EMAIL, vm.state.value.inputMode)
    }

    @Test
    fun `resume uses verified email when both contacts exist`() = runTest {
        val storage = FakeUserSessionDataStorage().apply {
            contactCompleted = true
        }
        val vm = createViewModel(
            FakeProfileRepository(
                email = "user@gmail.com",
                phone = "+84912345678",
                verifiedChannel = OtpChannel.Email
            ),
            storage
        )
        advanceUntilIdle()

        assertEquals(AuthInputMode.EMAIL, vm.state.value.inputMode)
        assertEquals("user@gmail.com", vm.state.value.email)

        vm.effect.test {
            vm.onIntent(AccountContactIntent.Submit)
            advanceUntilIdle()
            assertEquals(AccountContactEffect.NavigateNext, awaitItem())
        }
    }

    @Test
    fun `legacy profile with both contacts falls back to phone`() = runTest {
        val vm =
            createViewModel(FakeProfileRepository(email = "user@gmail.com", phone = "+84912345678"))
        advanceUntilIdle()
        assertEquals(AuthInputMode.PHONE, vm.state.value.inputMode)
    }

    private fun createViewModel(
        profileRepository: ProfileRepository,
        storage: UserSessionDataStorage = FakeUserSessionDataStorage()
    ): AccountContactViewModel {
        val countryRepo = FakeCountryRepository()
        return AccountContactViewModel(
            getProfileUseCase = GetProfileUseCase(profileRepository),
            updateProfileUseCase = UpdateProfileUseCase(profileRepository),
            getCountryUseCase = GetCountryUseCase(testDispatcher, countryRepo),
            searchCountryUseCase = SearchCountryUseCase(testDispatcher, countryRepo),
            validator = UserCredentialValidator(),
            userSessionDataStorage = storage
        )
    }

    private class FakeProfileRepository(
        email: String?,
        phone: String?,
        private val verifiedChannel: OtpChannel? = null
    ) : ProfileRepository {
        var lastUpdateParams: UpdateProfileParams? = null
        private val profile = UserProfile(
            userId = "u1",
            email = email,
            phoneNumber = phone,
            fullName = "Robert",
            username = "@rob",
            avatarUrl = null,
            dateOfBirth = "2000-01-01",
            address = UserAddress("123 St", "Paris", "75001", "FR"),
            security = UserSecurityFlags(),
            kycTier = KycTier.TIER_0_UNVERIFIED,
            createdAt = null,
            verifiedContactChannel = verifiedChannel
        )

        override suspend fun getProfile(): Result<UserProfile> = Result.success(profile)
        override suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile> {
            lastUpdateParams = params
            return Result.success(profile)
        }

        override suspend fun updateAddress(address: UserAddress): Result<UserProfile> =
            Result.success(profile)

        override fun observeCachedProfile(): Flow<UserProfile?> = flowOf(profile)
    }

    private class FakeCountryRepository : CountryRepository {
        private val vn = Country("VN", "Vietnam", "+84", 0)
        override fun getCountriesSync(): List<Country> = listOf(vn)
        override fun getDefaultCountrySync(): Country = vn
        override suspend fun getCountries(): List<Country> = listOf(vn)
        override suspend fun getDefaultCountry(): Country = vn
        override suspend fun getGroupedCountries(): Map<Char, List<Country>> =
            mapOf('V' to listOf(vn))

        override suspend fun getPopularCountries(): List<Country> = listOf(vn)
        override fun getCountryByCode(code: String): Country? = vn
        override suspend fun getDeviceCountryCode(): String = "VN"
    }

    private class FakeUserSessionDataStorage : UserSessionDataStorage {
        private val completed = MutableStateFlow(false)
        var contactCompleted: Boolean
            get() = completed.value
            set(value) {
                completed.value = value
            }
        val verifiedChannel = MutableStateFlow<OtpChannel?>(null)
        override val accessToken: Flow<String> = MutableStateFlow("")
        override val userId: Flow<String?> = MutableStateFlow(null)
        override suspend fun setAccessToken(token: String) {}
        override suspend fun startSession(accessToken: String, refreshToken: String, userId: String) {}
        override val refreshToken: Flow<String> = MutableStateFlow("")
        override suspend fun setRefreshToken(token: String) {}
        override val isBalanceHidden: Flow<Boolean> = MutableStateFlow(false)
        override suspend fun setBalanceHidden(isHidden: Boolean) {}
        override fun getDeviceId(): String = "dev"
        override val isBiometricEnabled: Flow<Boolean> = MutableStateFlow(false)
        override suspend fun setBiometricEnabled(isEnabled: Boolean) {}
        override val hasPasscode: Flow<Boolean> = MutableStateFlow(false)
        override suspend fun setHasPasscode(hasPasscode: Boolean) {}
        override val kycTier: Flow<String> = MutableStateFlow("TIER_0_UNVERIFIED")
        override suspend fun setKycTier(kycTier: String) {}
        override val kycSelfieLocalPath: Flow<String> = MutableStateFlow("")
        override suspend fun setKycSelfieLocalPath(path: String) {}
        override val kycSelfieFileKey: Flow<String> = MutableStateFlow("")
        override suspend fun setKycSelfieFileKey(fileKey: String) {}
        override val kycDocumentType: Flow<String> = MutableStateFlow("")
        override suspend fun setKycDocumentType(documentType: String) {}
        override val kycIdFrontLocalPath: Flow<String> = MutableStateFlow("")
        override suspend fun setKycIdFrontLocalPath(path: String) {}
        override val kycIdFrontFileKey: Flow<String> = MutableStateFlow("")
        override suspend fun setKycIdFrontFileKey(fileKey: String) {}
        override val kycIdBackLocalPath: Flow<String> = MutableStateFlow("")
        override suspend fun setKycIdBackLocalPath(path: String) {}
        override val kycIdBackFileKey: Flow<String> = MutableStateFlow("")
        override suspend fun setKycIdBackFileKey(fileKey: String) {}
        override val kycSubmittedSignature: Flow<String> = MutableStateFlow("")
        override suspend fun setKycSubmittedSignature(signature: String) {}
        override val cachedProfileJson: Flow<String> = MutableStateFlow("")
        override suspend fun setCachedProfileJson(profileJson: String) {}
        override val hasLinkedCard: Flow<Boolean> = MutableStateFlow(false)
        override suspend fun setHasLinkedCard(hasCard: Boolean) {}
        override val hasCompletedContactStep: Flow<Boolean> = completed
        override suspend fun setHasCompletedContactStep(completed: Boolean) {
            this.completed.value = completed
        }

        override val verifiedContactChannel: Flow<OtpChannel?> = verifiedChannel
        override suspend fun setVerifiedContactChannel(channel: OtpChannel?) {
            verifiedChannel.value = channel
        }

        override suspend fun clearSession() {}
    }
}
