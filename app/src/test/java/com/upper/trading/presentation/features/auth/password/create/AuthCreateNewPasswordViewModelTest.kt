package com.upper.trading.presentation.features.auth.password.create

import app.cash.turbine.test
import com.upper.trading.domain.model.AuthResult
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.domain.model.OtpPurpose
import com.upper.trading.domain.model.SignInCredentials
import com.upper.trading.domain.model.SignUpCredentials
import com.upper.trading.domain.repository.AuthRepository
import com.upper.trading.domain.usecase.auth.ResetPasswordUseCase
import com.upper.trading.domain.validator.UserCredentialValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
class AuthCreateNewPasswordViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private lateinit var resetPasswordUseCase: ResetPasswordUseCase
    private lateinit var validator: UserCredentialValidator
    private lateinit var viewModel: AuthCreateNewPasswordViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeAuthRepository = FakeAuthRepository()
        resetPasswordUseCase = ResetPasswordUseCase(fakeAuthRepository)
        validator = UserCredentialValidator()
        viewModel = AuthCreateNewPasswordViewModel(
            actionToken = "mock_action_token",
            validator = validator,
            resetPasswordUseCase = resetPasswordUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `ToggleNewPasswordVisibility toggles state`() {
        assertTrue(viewModel.state.value.isNewPasswordHidden)
        viewModel.onIntent(AuthCreateNewPasswordIntent.ToggleNewPasswordVisibility)
        assertFalse(viewModel.state.value.isNewPasswordHidden)
        viewModel.onIntent(AuthCreateNewPasswordIntent.ToggleNewPasswordVisibility)
        assertTrue(viewModel.state.value.isNewPasswordHidden)
    }

    @Test
    fun `ToggleConfirmPasswordVisibility toggles state`() {
        assertTrue(viewModel.state.value.isConfirmPasswordHidden)
        viewModel.onIntent(AuthCreateNewPasswordIntent.ToggleConfirmPasswordVisibility)
        assertFalse(viewModel.state.value.isConfirmPasswordHidden)
        viewModel.onIntent(AuthCreateNewPasswordIntent.ToggleConfirmPasswordVisibility)
        assertTrue(viewModel.state.value.isConfirmPasswordHidden)
    }

    @Test
    fun `Criteria check input criteria independently of password equality`() {
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnNewPasswordChanged("Abc@123"))
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnConfirmPasswordChanged("Different1!"))

        // Both passwords have >= 6 chars, uppercase first letter, numbers, and special chars -> criteria are met
        assertTrue(viewModel.state.value.isMinLengthValid)
        assertTrue(viewModel.state.value.isFirstLetterUppercaseValid)
        assertTrue(viewModel.state.value.isIncludeNumberValid)
        assertTrue(viewModel.state.value.isIncludeSpecialCharValid)
    }

    @Test
    fun `Criteria are false when either password does not meet format requirements`() {
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnNewPasswordChanged("abc"))
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnConfirmPasswordChanged("abc"))

        assertFalse(viewModel.state.value.isMinLengthValid)
        assertFalse(viewModel.state.value.isFirstLetterUppercaseValid)
        assertFalse(viewModel.state.value.isIncludeNumberValid)
        assertFalse(viewModel.state.value.isIncludeSpecialCharValid)
    }

    @Test
    fun `First letter uppercase criteria is false if one password starts with lowercase`() {
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnNewPasswordChanged("secret1!"))
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnConfirmPasswordChanged("Secret1!"))

        assertFalse(viewModel.state.value.isFirstLetterUppercaseValid)
        assertTrue(viewModel.state.value.isMinLengthValid)
        assertTrue(viewModel.state.value.isIncludeNumberValid)
        assertTrue(viewModel.state.value.isIncludeSpecialCharValid)
    }

    @Test
    fun `Criteria are true when passwords match and meet requirements`() {
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnNewPasswordChanged("Secret1!"))
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnConfirmPasswordChanged("Secret1!"))

        assertTrue(viewModel.state.value.isMinLengthValid)
        assertTrue(viewModel.state.value.isFirstLetterUppercaseValid)
        assertTrue(viewModel.state.value.isIncludeNumberValid)
        assertTrue(viewModel.state.value.isIncludeSpecialCharValid)
    }

    @Test
    fun `ResetPassword with invalid input emits error toast`() = runTest(testDispatcher) {
        viewModel.effect.test {
            viewModel.onIntent(AuthCreateNewPasswordIntent.ResetPassword)
            val effect = awaitItem()
            assertTrue(effect is AuthCreateNewPasswordEffect.ShowToast)
            assertTrue((effect as AuthCreateNewPasswordEffect.ShowToast).isError)
        }
    }

    @Test
    fun `ResetPassword with valid matching passwords succeeds`() = runTest(testDispatcher) {
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnNewPasswordChanged("Secret1!"))
        viewModel.onIntent(AuthCreateNewPasswordIntent.OnConfirmPasswordChanged("Secret1!"))

        viewModel.effect.test {
            viewModel.onIntent(AuthCreateNewPasswordIntent.ResetPassword)
            testScheduler.advanceUntilIdle()

            val toastEffect = awaitItem()
            assertTrue(toastEffect is AuthCreateNewPasswordEffect.ShowToast)
            assertFalse((toastEffect as AuthCreateNewPasswordEffect.ShowToast).isError)

            val nextEffect = awaitItem()
            assertEquals(AuthCreateNewPasswordEffect.NavigateNextScreen, nextEffect)
        }
    }

    private class FakeAuthRepository : AuthRepository {
        var resetPasswordResult: Result<Unit> = Result.success(Unit)

        override suspend fun resetPassword(actionToken: String, newPassword: String): Result<Unit> {
            return resetPasswordResult
        }

        override suspend fun signIn(credentials: SignInCredentials): Result<AuthResult> = Result.success(AuthResult("t", "r"))
        override suspend fun getBiometricChallenge(deviceId: String?): Result<String> = Result.success("b")
        override suspend fun isBiometricEnabled(): Boolean = false
        override suspend fun setBiometricEnabled(isEnabled: Boolean): Result<Unit> = Result.success(Unit)
        override fun getDeviceId(): String = "dev"
        override suspend fun signUp(credentials: SignUpCredentials): Result<AuthResult> = Result.success(AuthResult("t", "r"))
        override suspend fun sendOtp(channel: OtpChannel, destination: String, purpose: OtpPurpose): Result<Unit> = Result.success(Unit)
        override suspend fun verifyOtp(channel: OtpChannel, destination: String, purpose: OtpPurpose, code: String): Result<String> = Result.success("token")
        override suspend fun forgotPassword(identifier: String): Result<Unit> = Result.success(Unit)
        override suspend fun signOut(): Result<Unit> = Result.success(Unit)
    }
}
