package com.upper.trading.data.local.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import com.upper.trading.core.network.config.NetworkConfig
import com.upper.trading.data.local.datastore.TradingCacheSession
import com.upper.trading.data.local.db.dao.TradingSnapshotDao
import com.upper.trading.data.local.db.entity.TradingSnapshotEntity
import com.upper.trading.data.remote.dto.wallet.WalletBalanceDto
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradingCacheTest {
    @Test
    fun `snapshot is scoped to its session and network mode`() = runTest {
        val originalMode = NetworkConfig.isMockEnabled
        val store = MemoryPreferences()
        val dao = MemorySnapshotDao()
        val cache = TradingCache(dao, TradingCacheSession(store), Json)
        val balances = listOf(WalletBalanceDto(asset = "USDT", availableBalance = "50"))
        try {
            NetworkConfig.isMockEnabled = true
            store.setSession("first")
            cache.walletBalances { balances }
            assertEquals(balances, cache.observeWalletBalances().first())

            NetworkConfig.isMockEnabled = false
            assertTrue(cache.observeWalletBalances().first().isEmpty())
            NetworkConfig.isMockEnabled = true

            val release = CompletableDeferred<Unit>()
            val requestStarted = CompletableDeferred<Unit>()
            val pending = launch {
                cache.walletBalances {
                    requestStarted.complete(Unit)
                    release.await()
                    balances
                }
            }
            requestStarted.await()
            store.setSession("second")
            cache.deleteSession("first")
            release.complete(Unit)
            pending.join()

            assertTrue(cache.observeWalletBalances().first().isEmpty())
            assertTrue(dao.rows.value.isEmpty())
        } finally {
            NetworkConfig.isMockEnabled = originalMode
        }
    }

    private class MemoryPreferences : DataStore<Preferences> {
        override val data = MutableStateFlow<Preferences>(emptyPreferences())

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            transform(data.value).also { data.value = it }

        fun setSession(session: String) {
            data.value = mutablePreferencesOf(TradingCacheSession.ACCESS_TOKEN to "demo-token", TradingCacheSession.KEY to session)
        }
    }

    private class MemorySnapshotDao : TradingSnapshotDao {
        val rows = MutableStateFlow<List<TradingSnapshotEntity>>(emptyList())

        override fun observe(session: String, mode: String, dataset: String) = rows.map { rows ->
            rows.firstOrNull { it.session == session && it.mode == mode && it.dataset == dataset }?.payload
        }

        override suspend fun upsert(snapshot: TradingSnapshotEntity) {
            rows.value = rows.value.filterNot {
                it.session == snapshot.session && it.mode == snapshot.mode && it.dataset == snapshot.dataset
            } + snapshot
        }

        override suspend fun deleteSession(session: String) {
            rows.value = rows.value.filterNot { it.session == session }
        }
    }
}
