package com.upper.trading.data.repository

import com.upper.trading.data.local.datasource.AuthLocalDataSource
import com.upper.trading.data.local.datasource.CardLocalDataSource
import com.upper.trading.data.local.datasource.ProfileLocalDataSource
import com.upper.trading.data.remote.datasource.AuthRemoteDataSource
import com.upper.trading.data.remote.dto.card.CardItemDto
import com.upper.trading.data.remote.dto.auth.AccountCompletionStateDto
import com.upper.trading.data.remote.dto.auth.AuthTokenResponseDto
import com.upper.trading.data.remote.dto.auth.BiometricChallengeRequestDto
import com.upper.trading.data.remote.dto.auth.BiometricChallengeResponseDto
import com.upper.trading.data.remote.dto.auth.BiometricVerifyRequestDto
import com.upper.trading.data.remote.dto.auth.ForgotPasswordRequestDto
import com.upper.trading.data.remote.dto.auth.OAuthSignInRequestDto
import com.upper.trading.data.remote.dto.auth.OtpSendRequestDto
import com.upper.trading.data.remote.dto.auth.OtpVerifyRequestDto
import com.upper.trading.data.remote.dto.auth.OtpVerifyResponseDto
import com.upper.trading.data.remote.dto.auth.RefreshTokenRequestDto
import com.upper.trading.data.remote.dto.auth.ResetPasswordRequestDto
import com.upper.trading.data.remote.dto.auth.SignInRequestDto
import com.upper.trading.data.remote.dto.auth.SignUpRequestDto
import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import com.upper.trading.domain.model.ActionTokenExpiredException
import com.upper.trading.domain.model.SignInCredentials
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryImplTest {

    private lateinit var fakeRemoteDataSource: FakeAuthRemoteDataSource
    private lateinit var fakeLocalDataSource: FakeAuthLocalDataSource
    private lateinit var fakeCardLocalDataSource: FakeCardLocalDataSource
    private lateinit var fakeProfileLocalDataSource: FakeProfileLocalDataSource
    private lateinit var repository: AuthRepositoryImpl
    private val saveEvents = mutableListOf<String>()

    @Before
    fun setUp() {
        fakeRemoteDataSource = FakeAuthRemoteDataSource()
        saveEvents.clear()
        fakeLocalDataSource = FakeAuthLocalDataSource(saveEvents)
        fakeCardLocalDataSource = FakeCardLocalDataSource()
        fakeProfileLocalDataSource = FakeProfileLocalDataSource(saveEvents)
        repository = AuthRepositoryImpl(
            fakeRemoteDataSource,
            fakeLocalDataSource,
            fakeCardLocalDataSource,
            fakeProfileLocalDataSource
        )
    }

    @Test
    fun `signIn stores tokens in local data source on success`() = runTest {
        val result = repository.signIn(SignInCredentials.Email("user@example.com", "Password@123"))

        assertTrue(result.isSuccess)
        val authResult = result.getOrNull()
        assertEquals("test_access_token", authResult?.accessToken)
        assertEquals("test_refresh_token", authResult?.refreshToken)

        // Verify tokens stored locally
        assertEquals("test_access_token", fakeLocalDataSource.savedAccessToken)
        assertEquals("test_refresh_token", fakeLocalDataSource.savedRefreshToken)
        assertEquals("user-1", fakeLocalDataSource.savedUserId)
        assertEquals("user@example.com", fakeProfileLocalDataSource.savedProfile?.email)
        assertEquals(listOf("profile", "tokens"), saveEvents)
    }

    @Test
    fun `signUp stores returned phone profile in local data source`() = runTest {
        val result = repository.signUp(
            com.upper.trading.domain.model.SignUpCredentials.Phone(
                countryDialCode = "+84",
                phone = "912345678",
                password = "Password@123"
            )
        )

        assertTrue(result.isSuccess)
        assertEquals("+84912345678", fakeProfileLocalDataSource.savedProfile?.phoneNumber)
        assertEquals(null, fakeProfileLocalDataSource.savedProfile?.email)
    }

    @Test
    fun `signIn with biometric credentials stores tokens in local data source on success`() = runTest {
        val result = repository.signIn(
            SignInCredentials.Biometric(
                challengeNonce = "nonce",
                signature = "sig",
                deviceId = "device-1"
            )
        )

        assertTrue(result.isSuccess)
        val authResult = result.getOrNull()
        assertEquals("test_biometric_access_token", authResult?.accessToken)
        assertEquals("test_biometric_refresh_token", authResult?.refreshToken)
        assertEquals("test_biometric_access_token", fakeLocalDataSource.savedAccessToken)
        assertTrue(fakeLocalDataSource.isBiometricEnabledValue)
    }

    @Test
    fun `getBiometricChallenge uses deviceId from local data source when not provided`() = runTest {
        fakeLocalDataSource.deviceIdValue = "my_custom_device_id"
        val result = repository.getBiometricChallenge()

        assertTrue(result.isSuccess)
        assertEquals("mock_nonce_123", result.getOrNull())
    }

    @Test
    fun `signOut clears session in local data source`() = runTest {
        fakeLocalDataSource.savedAccessToken = "existing_token"
        val result = repository.signOut()

        assertTrue(result.isSuccess)
        assertEquals("", fakeLocalDataSource.savedAccessToken)
        assertEquals("", fakeLocalDataSource.savedRefreshToken)
    }

    @Test
    fun `resetPassword fails fast with ActionTokenExpiredException when actionToken is blank`() = runTest {
        val result = repository.resetPassword(actionToken = "", newPassword = "NewPassword1!")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ActionTokenExpiredException)
    }

    private class FakeAuthRemoteDataSource : AuthRemoteDataSource {
        override suspend fun signIn(request: SignInRequestDto): AuthTokenResponseDto {
            return AuthTokenResponseDto(
                accessToken = "test_access_token",
                refreshToken = "test_refresh_token",
                user = UserProfileResponseDto(
                    userId = "user-1",
                    email = "user@example.com"
                ),
                accountCompletionState = AccountCompletionStateDto(isPhoneVerified = true)
            )
        }

        override suspend fun signUp(request: SignUpRequestDto): AuthTokenResponseDto {
            return AuthTokenResponseDto(
                accessToken = "test_access_token",
                refreshToken = "test_refresh_token",
                user = UserProfileResponseDto(
                    userId = "user-1",
                    email = null,
                    phoneNumber = "${request.identifier}"
                )
            )
        }

        override suspend fun oauthSignIn(request: OAuthSignInRequestDto): AuthTokenResponseDto {
            return AuthTokenResponseDto(
                accessToken = "oauth_token",
                refreshToken = "oauth_refresh",
                user = UserProfileResponseDto(userId = "oauth-user")
            )
        }

        override suspend fun getBiometricChallenge(request: BiometricChallengeRequestDto): BiometricChallengeResponseDto {
            return BiometricChallengeResponseDto(challengeNonce = "mock_nonce_123", expiresIn = 60)
        }

        override suspend fun verifyBiometric(request: BiometricVerifyRequestDto): AuthTokenResponseDto {
            return AuthTokenResponseDto(
                accessToken = "test_biometric_access_token",
                refreshToken = "test_biometric_refresh_token",
                user = UserProfileResponseDto(userId = "biometric-user")
            )
        }

        override suspend fun sendOtp(request: OtpSendRequestDto) {}
        override suspend fun verifyOtp(request: OtpVerifyRequestDto) = OtpVerifyResponseDto(true, "action_123")
        override suspend fun forgotPassword(request: ForgotPasswordRequestDto) {}
        override suspend fun resetPassword(request: ResetPasswordRequestDto) {}
        override suspend fun refreshToken(request: RefreshTokenRequestDto) = AuthTokenResponseDto(
            accessToken = "new_token",
            refreshToken = "new_refresh",
            user = UserProfileResponseDto(userId = "refreshed-user")
        )
        override suspend fun signOut(token: String) {}
    }

    private class FakeAuthLocalDataSource(private val saveEvents: MutableList<String>) : AuthLocalDataSource {
        var savedAccessToken: String = ""
        var savedRefreshToken: String = ""
        var savedUserId: String = ""
        var isBiometricEnabledValue: Boolean = false
        var deviceIdValue: String = "test_device_id"
        private val _accessTokenFlow = MutableStateFlow("")
        private val _refreshTokenFlow = MutableStateFlow("")
        private val _biometricEnabledFlow = MutableStateFlow(false)

        override val accessToken: Flow<String> get() = _accessTokenFlow
        override val refreshToken: Flow<String> get() = _refreshTokenFlow
        override val isBiometricEnabled: Flow<Boolean> get() = _biometricEnabledFlow

        override suspend fun saveTokens(accessToken: String, refreshToken: String, userId: String) {
            saveEvents += "tokens"
            savedAccessToken = accessToken
            savedRefreshToken = refreshToken
            savedUserId = userId
            _accessTokenFlow.value = accessToken
            _refreshTokenFlow.value = refreshToken
        }

        override suspend fun setBiometricEnabled(isEnabled: Boolean) {
            isBiometricEnabledValue = isEnabled
            _biometricEnabledFlow.value = isEnabled
        }

        override fun getDeviceId(): String = deviceIdValue

        override suspend fun clearSession() {
            savedAccessToken = ""
            savedRefreshToken = ""
            _accessTokenFlow.value = ""
            _refreshTokenFlow.value = ""
        }
    }

    private class FakeCardLocalDataSource : CardLocalDataSource {
        override val cachedCards: Flow<List<CardItemDto>> = MutableStateFlow(emptyList())
        override suspend fun existsCardByNumber(rawCardNumber: String): Boolean = false
        override suspend fun saveCards(cards: List<CardItemDto>) {}
        override suspend fun upsertCard(card: CardItemDto, rawCardNumber: String?) {}
        override suspend fun removeCard(cardId: String) {}
        override suspend fun clearCards() {}
    }

    private class FakeProfileLocalDataSource(private val saveEvents: MutableList<String>) : ProfileLocalDataSource {
        private val profileFlow = MutableStateFlow<UserProfileResponseDto?>(null)
        override val cachedProfile: Flow<UserProfileResponseDto?> = profileFlow
        var savedProfile: UserProfileResponseDto? = null
            private set

        override fun getCachedProfileSync(): UserProfileResponseDto? = savedProfile

        override suspend fun saveProfile(profile: UserProfileResponseDto) {
            saveEvents += "profile"
            savedProfile = profile
            profileFlow.value = profile
        }
    }
}
