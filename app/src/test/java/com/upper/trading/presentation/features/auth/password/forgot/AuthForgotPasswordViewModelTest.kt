package com.upper.trading.presentation.features.auth.password.forgot

import app.cash.turbine.test
import com.upper.trading.domain.model.AuthResult
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.domain.model.OtpPurpose
import com.upper.trading.domain.model.SignInCredentials
import com.upper.trading.domain.model.SignUpCredentials
import com.upper.trading.domain.repository.AuthRepository
import com.upper.trading.domain.repository.CountryRepository
import com.upper.trading.domain.usecase.auth.SendOtpUseCase
import com.upper.trading.domain.usecase.country.GetCountryUseCase
import com.upper.trading.domain.usecase.country.SearchCountryUseCase
import com.upper.trading.domain.validator.UserCredentialValidator
import com.upper.trading.presentation.features.auth.signin.AuthInputMode
import com.upper.trading.presentation.navigation.OtpFlowType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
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
class AuthForgotPasswordViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private lateinit var fakeCountryRepository: FakeCountryRepository
    private lateinit var validator: UserCredentialValidator
    private lateinit var getCountryUseCase: GetCountryUseCase
    private lateinit var searchCountryUseCase: SearchCountryUseCase
    private lateinit var sendOtpUseCase: SendOtpUseCase
    private lateinit var viewModel: AuthForgotPasswordViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeAuthRepository = FakeAuthRepository()
        fakeCountryRepository = FakeCountryRepository()
        validator = UserCredentialValidator()
        getCountryUseCase = GetCountryUseCase(testDispatcher, fakeCountryRepository)
        searchCountryUseCase = SearchCountryUseCase(testDispatcher, fakeCountryRepository)
        sendOtpUseCase = SendOtpUseCase(fakeAuthRepository)

        viewModel = AuthForgotPasswordViewModel(
            validator = validator,
            getCountryUseCase = getCountryUseCase,
            searchCountryUseCase = searchCountryUseCase,
            sendOtpUseCase = sendOtpUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `ToggleInputMode switches input mode and preserves email and phone values`() {
        viewModel.onIntent(AuthForgotPasswordIntent.OnEmailChanged("user@example.com"))
        viewModel.onIntent(AuthForgotPasswordIntent.OnPhoneNumberChanged("0987654321"))

        viewModel.onIntent(AuthForgotPasswordIntent.ToggleInputMode(AuthInputMode.PHONE))
        assertEquals(AuthInputMode.PHONE, viewModel.state.value.inputMode)
        assertEquals("user@example.com", viewModel.state.value.email)
        assertEquals("0987654321", viewModel.state.value.phoneNumber)

        viewModel.onIntent(AuthForgotPasswordIntent.ToggleInputMode(AuthInputMode.EMAIL))
        assertEquals(AuthInputMode.EMAIL, viewModel.state.value.inputMode)
        assertEquals("user@example.com", viewModel.state.value.email)
        assertEquals("0987654321", viewModel.state.value.phoneNumber)
    }

    @Test
    fun `SendCode with invalid email emits error toast`() = runTest(testDispatcher) {
        viewModel.onIntent(AuthForgotPasswordIntent.OnEmailChanged("invalid-email"))

        viewModel.effect.test {
            viewModel.onIntent(AuthForgotPasswordIntent.SendCode)
            val effect = awaitItem()
            assertTrue(effect is AuthForgotPasswordEffect.ShowToast)
            assertTrue((effect as AuthForgotPasswordEffect.ShowToast).isError)
        }
    }

    @Test
    fun `SendCode with valid email sends OTP and navigates to OTP screen`() = runTest(testDispatcher) {
        viewModel.onIntent(AuthForgotPasswordIntent.OnEmailChanged("valid@example.com"))

        viewModel.effect.test {
            viewModel.onIntent(AuthForgotPasswordIntent.SendCode)
            testScheduler.advanceUntilIdle()

            val toast = awaitItem()
            assertTrue(toast is AuthForgotPasswordEffect.ShowToast)
            assertFalse((toast as AuthForgotPasswordEffect.ShowToast).isError)

            val navEffect = awaitItem()
            assertTrue(navEffect is AuthForgotPasswordEffect.NavigateOtp)
            val otpNavKey = (navEffect as AuthForgotPasswordEffect.NavigateOtp).otp
            assertEquals("valid@example.com", otpNavKey.email)
            assertEquals(OtpFlowType.FORGOT_PASSWORD, otpNavKey.flowType)
        }
    }

    private class FakeCountryRepository : CountryRepository {
        val vietnam = Country("VN", "Vietnam", "+84")
        val usa = Country("US", "United States", "+1")

        override suspend fun getCountries(): List<Country> = listOf(vietnam, usa)
        override suspend fun getGroupedCountries(): Map<Char, List<Country>> = mapOf('V' to listOf(vietnam), 'U' to listOf(usa))
        override suspend fun getPopularCountries(): List<Country> = listOf(vietnam)
        override fun getCountryByCode(code: String): Country? = if (code == "VN") vietnam else usa
        override suspend fun getDeviceCountryCode(): String = "VN"
        override suspend fun getDefaultCountry(): Country = vietnam
    }

    private class FakeAuthRepository : AuthRepository {
        override suspend fun sendOtp(channel: OtpChannel, destination: String, purpose: OtpPurpose): Result<Unit> {
            return Result.success(Unit)
        }

        override suspend fun signIn(credentials: SignInCredentials): Result<AuthResult> = Result.success(AuthResult("t", "r"))
        override suspend fun getBiometricChallenge(deviceId: String?): Result<String> = Result.success("b")
        override suspend fun isBiometricEnabled(): Boolean = false
        override suspend fun setBiometricEnabled(isEnabled: Boolean): Result<Unit> = Result.success(Unit)
        override fun getDeviceId(): String = "dev"
        override suspend fun signUp(credentials: SignUpCredentials): Result<AuthResult> = Result.success(AuthResult("t", "r"))
        override suspend fun verifyOtp(channel: OtpChannel, destination: String, purpose: OtpPurpose, code: String) = Result.success("token")
        override suspend fun resetPassword(actionToken: String, newPassword: String) = Result.success(Unit)
        override suspend fun forgotPassword(identifier: String): Result<Unit> = Result.success(Unit)
        override suspend fun signOut(): Result<Unit> = Result.success(Unit)
    }
}
