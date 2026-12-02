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
import com.upper.trading.domain.storage.UserSessionDataStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserSessionDataStorageImpl @Inject constructor(
    @param:UserSessionDataStore private val dataStore: DataStore<Preferences>,
    @param:ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : UserSessionDataStorage {

    override val accessToken: Flow<String>
        get() = dataStore.getPreference(ACCESS_TOKEN, "").flowOn(ioDispatcher)

    override suspend fun setAccessToken(token: String) = withContext(ioDispatcher) {
        dataStore.setPreference(ACCESS_TOKEN, token)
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

    override suspend fun clearSession() {
        withContext(ioDispatcher) {
            dataStore.edit { preferences ->
                preferences.remove(ACCESS_TOKEN)
                preferences.remove(REFRESH_TOKEN)
                preferences.remove(PreferencesKeys.HAS_PASSCODE)
                preferences.remove(PreferencesKeys.KYC_TIER)
                preferences.remove(PreferencesKeys.KYC_SELFIE_LOCAL_PATH)
                preferences.remove(PreferencesKeys.KYC_SELFIE_FILE_KEY)
                preferences.remove(PreferencesKeys.CACHED_PROFILE_JSON)
                preferences.remove(PreferencesKeys.HAS_LINKED_CARD)
                preferences.remove(PreferencesKeys.HAS_COMPLETED_CONTACT_STEP)
            }
        }
    }

    private object PreferencesKeys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val BALANCE_HIDDEN = booleanPreferencesKey("is_balance_hidden")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("is_biometric_enabled")
        val HAS_PASSCODE = booleanPreferencesKey("has_passcode")
        val KYC_TIER = stringPreferencesKey("kyc_tier")
        val KYC_SELFIE_LOCAL_PATH = stringPreferencesKey("kyc_selfie_local_path")
        val KYC_SELFIE_FILE_KEY = stringPreferencesKey("kyc_selfie_file_key")
        val CACHED_PROFILE_JSON = stringPreferencesKey("cached_profile_json")
        val HAS_LINKED_CARD = booleanPreferencesKey("has_linked_card")
        val HAS_COMPLETED_CONTACT_STEP = booleanPreferencesKey("has_completed_contact_step")
    }
}