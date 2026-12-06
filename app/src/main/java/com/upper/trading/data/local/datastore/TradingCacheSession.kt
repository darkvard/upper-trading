package com.upper.trading.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.upper.trading.di.qualifier.UserSessionDataStore
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TradingCacheSession @Inject constructor(
    @param:UserSessionDataStore private val dataStore: DataStore<Preferences>
) {
    val sessionIds = dataStore.data.map { it.tradingSessionId() }.distinctUntilChanged()

    companion object {
        internal val KEY = stringPreferencesKey("trading_cache_session")
        internal val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private const val LEGACY_SESSION = "legacy"

        internal fun Preferences.tradingSessionId(): String? =
            if (this[ACCESS_TOKEN].isNullOrBlank()) null else this[KEY] ?: LEGACY_SESSION
    }
}
