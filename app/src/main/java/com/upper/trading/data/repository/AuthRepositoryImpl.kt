package com.upper.trading.data.repository

import com.upper.trading.data.local.datasource.AuthLocalDataSource
import com.upper.trading.data.local.datasource.CardLocalDataSource
import com.upper.trading.data.local.datasource.ProfileLocalDataSource
import com.upper.trading.data.remote.datasource.AuthRemoteDataSource
import com.upper.trading.data.remote.dto.auth.AuthTokenResponseDto
import com.upper.trading.data.remote.dto.auth.BiometricChallengeRequestDto
import com.upper.trading.data.remote.dto.auth.BiometricVerifyRequestDto
import com.upper.trading.data.remote.dto.auth.ForgotPasswordRequestDto
import com.upper.trading.data.remote.dto.auth.OAuthSignInRequestDto
import com.upper.trading.data.remote.dto.auth.OtpSendRequestDto
import com.upper.trading.data.remote.dto.auth.OtpVerifyRequestDto
import com.upper.trading.data.remote.dto.auth.ResetPasswordRequestDto
import com.upper.trading.data.remote.dto.auth.SignInRequestDto
import com.upper.trading.data.remote.dto.auth.SignUpRequestDto
import com.upper.trading.domain.model.AccountCompletionState
import com.upper.trading.domain.model.ActionTokenExpiredException
import com.upper.trading.domain.model.AuthResult
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.domain.model.OtpPurpose
import com.upper.trading.domain.model.SignInCredentials
import com.upper.trading.domain.model.SignUpCredentials
import com.upper.trading.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: AuthLocalDataSource,
    private val cardLocalDataSource: CardLocalDataSource,
    private val profileLocalDataSource: ProfileLocalDataSource
) : AuthRepository {

    override suspend fun signIn(credentials: SignInCredentials): Result<AuthResult> = runCatching {
        val resolvedDeviceId = when (credentials) {
            is SignInCredentials.Biometric -> credentials.deviceId.ifBlank { localDataSource.getDeviceId() }
            else -> localDataSource.getDeviceId()
        }

        val response = when (credentials) {
            is SignInCredentials.Email -> remoteDataSource.signIn(
                SignInRequestDto(
                    loginType = AuthApiValues.LOGIN_TYPE_EMAIL,
                    identifier = credentials.email,
                    password = credentials.password,
                    deviceId = resolvedDeviceId
                )
            )
            is SignInCredentials.Phone -> remoteDataSource.signIn(
                SignInRequestDto(
                    loginType = AuthApiValues.LOGIN_TYPE_PHONE,
                    identifier = "${credentials.countryDialCode}${credentials.phone}",
                    password = credentials.password,
                    deviceId = resolvedDeviceId
                )
            )
            is SignInCredentials.Google -> remoteDataSource.oauthSignIn(
                OAuthSignInRequestDto(
                    provider = AuthApiValues.PROVIDER_GOOGLE,
                    idToken = credentials.idToken,
                    deviceId = resolvedDeviceId
                )
            )
            is SignInCredentials.Apple -> remoteDataSource.oauthSignIn(
                OAuthSignInRequestDto(
                    provider = AuthApiValues.PROVIDER_APPLE,
                    idToken = credentials.idToken,
                    deviceId = resolvedDeviceId
                )
            )
            is SignInCredentials.Biometric -> {
                val authResponse = remoteDataSource.verifyBiometric(
                    BiometricVerifyRequestDto(
                        deviceId = resolvedDeviceId,
                        challengeNonce = credentials.challengeNonce,
                        signature = credentials.signature
                    )
                )
                // Mark biometric as enabled upon successful biometric sign-in
                localDataSource.setBiometricEnabled(true)
                authResponse
            }
        }

        saveSessionAndMap(response)
    }

    override suspend fun getBiometricChallenge(deviceId: String?): Result<String> = runCatching {
        val targetDeviceId = deviceId?.takeIf { it.isNotBlank() } ?: localDataSource.getDeviceId()
        val response = remoteDataSource.getBiometricChallenge(BiometricChallengeRequestDto(targetDeviceId))
        response.challengeNonce
    }

    override suspend fun isBiometricEnabled(): Boolean {
        return localDataSource.isBiometricEnabled.first()
    }

    override suspend fun setBiometricEnabled(isEnabled: Boolean): Result<Unit> = runCatching {
        localDataSource.setBiometricEnabled(isEnabled)
    }

    override fun getDeviceId(): String {
        return localDataSource.getDeviceId()
    }

    override suspend fun signUp(credentials: SignUpCredentials): Result<AuthResult> = runCatching {
        val request = when (credentials) {
            is SignUpCredentials.Email -> SignUpRequestDto(
                loginType = AuthApiValues.LOGIN_TYPE_EMAIL,
                identifier = credentials.email,
                password = credentials.password
            )
            is SignUpCredentials.Phone -> SignUpRequestDto(
                loginType = AuthApiValues.LOGIN_TYPE_PHONE,
                identifier = "${credentials.countryDialCode}${credentials.phone}",
                password = credentials.password
            )
        }
        val response = remoteDataSource.signUp(request)
        saveSessionAndMap(response)
    }

    override suspend fun sendOtp(channel: OtpChannel, destination: String, purpose: OtpPurpose): Result<Unit> = runCatching {
        remoteDataSource.sendOtp(
            OtpSendRequestDto(
                channel = channel.toApiChannel(),
                destination = destination,
                purpose = purpose.name
            )
        )
    }

    override suspend fun verifyOtp(channel: OtpChannel, destination: String, purpose: OtpPurpose, code: String): Result<String> = runCatching {
        val res = remoteDataSource.verifyOtp(
            OtpVerifyRequestDto(
                channel = channel.toApiChannel(),
                destination = destination,
                purpose = purpose.name,
                otpCode = code
            )
        )
        res.actionToken.orEmpty()
    }

    override suspend fun forgotPassword(identifier: String): Result<Unit> = runCatching {
        remoteDataSource.forgotPassword(ForgotPasswordRequestDto(identifier))
    }

    override suspend fun resetPassword(actionToken: String, newPassword: String): Result<Unit> = runCatching {
        if (actionToken.isBlank()) throw ActionTokenExpiredException()
        remoteDataSource.resetPassword(ResetPasswordRequestDto(actionToken, newPassword))
    }

    override suspend fun signOut(): Result<Unit> = runCatching {
        val token = localDataSource.accessToken.first()
        if (token.isNotEmpty()) {
            runCatching { remoteDataSource.signOut(token) }
        }
        localDataSource.clearSession()
        cardLocalDataSource.clearCards()
    }

    private suspend fun saveSessionAndMap(response: AuthTokenResponseDto): AuthResult {
        val userProfile = response.user
        profileLocalDataSource.saveProfile(userProfile)
        localDataSource.saveTokens(response.accessToken, response.refreshToken, userProfile.userId)
        return AuthResult(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            userId = userProfile.userId,
            email = userProfile.email,
            accountCompletionState = response.accountCompletionState?.let {
                AccountCompletionState(
                    isPhoneVerified = it.isPhoneVerified,
                    hasPasscode = it.hasPasscode,
                    isProfileCompleted = it.isProfileCompleted,
                    isAddressCompleted = it.isAddressCompleted,
                    kycTier = it.kycTier
                )
            }
        )
    }

    private fun OtpChannel.toApiChannel(): String = when (this) {
        OtpChannel.Sms -> AuthApiValues.CHANNEL_SMS
        OtpChannel.Email -> AuthApiValues.CHANNEL_EMAIL
    }

    private object AuthApiValues {
        const val LOGIN_TYPE_EMAIL = "EMAIL"
        const val LOGIN_TYPE_PHONE = "PHONE"
        const val PROVIDER_GOOGLE = "GOOGLE"
        const val PROVIDER_APPLE = "APPLE"
        const val CHANNEL_SMS = "SMS"
        const val CHANNEL_EMAIL = "EMAIL"
    }
}
