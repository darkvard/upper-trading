package com.upper.trading.domain.storage

import com.upper.trading.domain.model.OtpChannel
import kotlinx.coroutines.flow.Flow

interface UserSessionDataStorage {
    val accessToken: Flow<String>

    /** Emits the signed-in account ID, or null when no valid account ID is stored. */
    val userId: Flow<String?>

    suspend fun setAccessToken(token: String)

    suspend fun startSession(accessToken: String, refreshToken: String, userId: String)

    val refreshToken: Flow<String>

    suspend fun setRefreshToken(token: String)

    val isBalanceHidden: Flow<Boolean>

    suspend fun setBalanceHidden(isHidden: Boolean)

    fun getDeviceId(): String

    val isBiometricEnabled: Flow<Boolean>

    suspend fun setBiometricEnabled(isEnabled: Boolean)

    val hasPasscode: Flow<Boolean>

    suspend fun setHasPasscode(hasPasscode: Boolean)

    val kycTier: Flow<String>

    suspend fun setKycTier(kycTier: String)

    val kycSelfieLocalPath: Flow<String>

    suspend fun setKycSelfieLocalPath(path: String)

    val kycSelfieFileKey: Flow<String>

    suspend fun setKycSelfieFileKey(fileKey: String)

    val kycDocumentType: Flow<String>

    suspend fun setKycDocumentType(documentType: String)

    val kycIdFrontLocalPath: Flow<String>

    suspend fun setKycIdFrontLocalPath(path: String)

    val kycIdFrontFileKey: Flow<String>

    suspend fun setKycIdFrontFileKey(fileKey: String)

    val kycIdBackLocalPath: Flow<String>

    suspend fun setKycIdBackLocalPath(path: String)

    val kycIdBackFileKey: Flow<String>

    suspend fun setKycIdBackFileKey(fileKey: String)

    val kycSubmittedSignature: Flow<String>

    suspend fun setKycSubmittedSignature(signature: String)

    val cachedProfileJson: Flow<String>

    suspend fun setCachedProfileJson(profileJson: String)

    val hasLinkedCard: Flow<Boolean>

    suspend fun setHasLinkedCard(hasCard: Boolean)

    val hasCompletedContactStep: Flow<Boolean>

    suspend fun setHasCompletedContactStep(completed: Boolean)

    val verifiedContactChannel: Flow<OtpChannel?>

    suspend fun setVerifiedContactChannel(channel: OtpChannel?)

    suspend fun clearSession()
}
