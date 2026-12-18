package com.upper.trading.data.local.datastore

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.upper.trading.data.local.datastore.UserSessionDataStorageImpl.PreferencesKeys.ACCESS_TOKEN
import com.upper.trading.data.local.datastore.UserSessionDataStorageImpl.PreferencesKeys.REFRESH_TOKEN
import com.upper.trading.di.qualifier.IoDispatcher
import com.upper.trading.di.qualifier.UserSessionDataStore
import com.upper.trading.domain.model.OtpChannel
import com.upper.trading.domain.storage.UserSessionDataStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class UserSessionDataStorageImpl @Inject constructor(
    @param:UserSessionDataStore private val dataStore: DataStore<Preferences>,
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : UserSessionDataStorage {

    override val accessToken: Flow<String>
        get() = dataStore.getPreference(ACCESS_TOKEN, "").flowOn(ioDispatcher)

    override val userId: Flow<String?>
        get() = dataStore.data
            .map { preferences ->
                preferences[PreferencesKeys.USER_ID]
                    ?.takeIf { !preferences[ACCESS_TOKEN].isNullOrBlank() && it.isNotBlank() }
            }
            .distinctUntilChanged()
            .flowOn(ioDispatcher)

    override suspend fun setAccessToken(token: String) = withContext(ioDispatcher) {
        dataStore.setPreference(ACCESS_TOKEN, token)
    }

    override suspend fun startSession(accessToken: String, refreshToken: String, userId: String) {
        withContext(ioDispatcher) {
            require(userId.isNotBlank()) { "Authenticated session requires a user ID" }
            dataStore.edit { preferences ->
                preferences[ACCESS_TOKEN] = accessToken
                preferences[REFRESH_TOKEN] = refreshToken
                preferences[PreferencesKeys.USER_ID] = userId
            }
        }
    }

    override val refreshToken: Flow<String>
        get() = dataStore.getPreference(REFRESH_TOKEN, "").flowOn(ioDispatcher)

    override suspend fun setRefreshToken(token: String) = withContext(ioDispatcher) {
        dataStore.setPreference(REFRESH_TOKEN, token)
    }

    override val isBalanceHidden: Flow<Boolean>
        get() = dataStore.getPreference(PreferencesKeys.BALANCE_HIDDEN, false).flowOn(ioDispatcher)

    override suspend fun setBalanceHidden(isHidden: Boolean) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.BALANCE_HIDDEN, isHidden)
    }

    @SuppressLint("HardwareIds")
    override fun getDeviceId(): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID).orEmpty()
    }

    override val isBiometricEnabled: Flow<Boolean>
        get() = dataStore.getPreference(PreferencesKeys.BIOMETRIC_ENABLED, false).flowOn(ioDispatcher)

    override suspend fun setBiometricEnabled(isEnabled: Boolean) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.BIOMETRIC_ENABLED, isEnabled)
    }

    override val hasPasscode: Flow<Boolean>
        get() = dataStore.getPreference(PreferencesKeys.HAS_PASSCODE, false).flowOn(ioDispatcher)

    override suspend fun setHasPasscode(hasPasscode: Boolean) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.HAS_PASSCODE, hasPasscode)
    }

    override val kycTier: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_TIER, "TIER_0_UNVERIFIED").flowOn(ioDispatcher)

    override suspend fun setKycTier(kycTier: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_TIER, kycTier)
    }

    override val kycSelfieLocalPath: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_SELFIE_LOCAL_PATH, "").flowOn(ioDispatcher)

    override suspend fun setKycSelfieLocalPath(path: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_SELFIE_LOCAL_PATH, path)
    }

    override val kycSelfieFileKey: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_SELFIE_FILE_KEY, "").flowOn(ioDispatcher)

    override suspend fun setKycSelfieFileKey(fileKey: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_SELFIE_FILE_KEY, fileKey)
    }

    override val kycDocumentType: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_DOCUMENT_TYPE, "").flowOn(ioDispatcher)

    override suspend fun setKycDocumentType(documentType: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_DOCUMENT_TYPE, documentType)
    }

    override val kycIdFrontLocalPath: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_ID_FRONT_LOCAL_PATH, "").flowOn(ioDispatcher)

    override suspend fun setKycIdFrontLocalPath(path: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_ID_FRONT_LOCAL_PATH, path)
    }

    override val kycIdFrontFileKey: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_ID_FRONT_FILE_KEY, "").flowOn(ioDispatcher)

    override suspend fun setKycIdFrontFileKey(fileKey: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_ID_FRONT_FILE_KEY, fileKey)
    }

    override val kycIdBackLocalPath: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_ID_BACK_LOCAL_PATH, "").flowOn(ioDispatcher)

    override suspend fun setKycIdBackLocalPath(path: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_ID_BACK_LOCAL_PATH, path)
    }

    override val kycIdBackFileKey: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_ID_BACK_FILE_KEY, "").flowOn(ioDispatcher)

    override suspend fun setKycIdBackFileKey(fileKey: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_ID_BACK_FILE_KEY, fileKey)
    }

    override val kycSubmittedSignature: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.KYC_SUBMITTED_SIGNATURE, "").flowOn(ioDispatcher)

    override suspend fun setKycSubmittedSignature(signature: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.KYC_SUBMITTED_SIGNATURE, signature)
    }

    override val cachedProfileJson: Flow<String>
        get() = dataStore.getPreference(PreferencesKeys.CACHED_PROFILE_JSON, "").flowOn(ioDispatcher)

    override suspend fun setCachedProfileJson(profileJson: String) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.CACHED_PROFILE_JSON, profileJson)
    }

    override val hasLinkedCard: Flow<Boolean>
        get() = dataStore.getPreference(PreferencesKeys.HAS_LINKED_CARD, false).flowOn(ioDispatcher)

    override suspend fun setHasLinkedCard(hasCard: Boolean) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.HAS_LINKED_CARD, hasCard)
    }

    override val hasCompletedContactStep: Flow<Boolean>
        get() = dataStore.getPreference(PreferencesKeys.HAS_COMPLETED_CONTACT_STEP, false).flowOn(ioDispatcher)

    override suspend fun setHasCompletedContactStep(completed: Boolean) = withContext(ioDispatcher) {
        dataStore.setPreference(PreferencesKeys.HAS_COMPLETED_CONTACT_STEP, completed)
    }

    override val verifiedContactChannel: Flow<OtpChannel?>
        get() = dataStore.getPreference(PreferencesKeys.VERIFIED_CONTACT_CHANNEL, "")
            .map { value ->
                when (value) {
                    "EMAIL" -> OtpChannel.Email
                    "SMS" -> OtpChannel.Sms
                    else -> null
                }
            }
            .flowOn(ioDispatcher)

    override suspend fun setVerifiedContactChannel(channel: OtpChannel?) = withContext(ioDispatcher) {
        if (channel == null) {
            dataStore.edit { it.remove(PreferencesKeys.VERIFIED_CONTACT_CHANNEL) }
        } else {
            dataStore.setPreference(
                PreferencesKeys.VERIFIED_CONTACT_CHANNEL,
                if (channel == OtpChannel.Email) "EMAIL" else "SMS"
            )
        }
        Unit
    }

    override suspend fun clearSession() {
        withContext(ioDispatcher) {
            dataStore.edit { preferences ->
                preferences.remove(ACCESS_TOKEN)
                preferences.remove(REFRESH_TOKEN)
                preferences.remove(PreferencesKeys.USER_ID)
                preferences.remove(PreferencesKeys.HAS_PASSCODE)
                preferences.remove(PreferencesKeys.KYC_TIER)
                preferences.remove(PreferencesKeys.KYC_SELFIE_LOCAL_PATH)
                preferences.remove(PreferencesKeys.KYC_SELFIE_FILE_KEY)
                preferences.remove(PreferencesKeys.KYC_DOCUMENT_TYPE)
                preferences.remove(PreferencesKeys.KYC_ID_FRONT_LOCAL_PATH)
                preferences.remove(PreferencesKeys.KYC_ID_FRONT_FILE_KEY)
                preferences.remove(PreferencesKeys.KYC_ID_BACK_LOCAL_PATH)
                preferences.remove(PreferencesKeys.KYC_ID_BACK_FILE_KEY)
                preferences.remove(PreferencesKeys.KYC_SUBMITTED_SIGNATURE)
                preferences.remove(PreferencesKeys.CACHED_PROFILE_JSON)
                preferences.remove(PreferencesKeys.HAS_LINKED_CARD)
                preferences.remove(PreferencesKeys.HAS_COMPLETED_CONTACT_STEP)
                preferences.remove(PreferencesKeys.VERIFIED_CONTACT_CHANNEL)
            }
        }
    }

    private object PreferencesKeys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val BALANCE_HIDDEN = booleanPreferencesKey("is_balance_hidden")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("is_biometric_enabled")
        val HAS_PASSCODE = booleanPreferencesKey("has_passcode")
        val KYC_TIER = stringPreferencesKey("kyc_tier")
        val KYC_SELFIE_LOCAL_PATH = stringPreferencesKey("kyc_selfie_local_path")
        val KYC_SELFIE_FILE_KEY = stringPreferencesKey("kyc_selfie_file_key")
        val KYC_DOCUMENT_TYPE = stringPreferencesKey("kyc_document_type")
        val KYC_ID_FRONT_LOCAL_PATH = stringPreferencesKey("kyc_id_front_local_path")
        val KYC_ID_FRONT_FILE_KEY = stringPreferencesKey("kyc_id_front_file_key")
        val KYC_ID_BACK_LOCAL_PATH = stringPreferencesKey("kyc_id_back_local_path")
        val KYC_ID_BACK_FILE_KEY = stringPreferencesKey("kyc_id_back_file_key")
        val KYC_SUBMITTED_SIGNATURE = stringPreferencesKey("kyc_submitted_signature")
        val CACHED_PROFILE_JSON = stringPreferencesKey("cached_profile_json")
        val HAS_LINKED_CARD = booleanPreferencesKey("has_linked_card")
        val HAS_COMPLETED_CONTACT_STEP = booleanPreferencesKey("has_completed_contact_step")
        val VERIFIED_CONTACT_CHANNEL = stringPreferencesKey("verified_contact_channel")
    }
}
