package com.upper.trading.data.local.datasource

import com.upper.trading.core.network.config.NetworkConfig
import com.upper.trading.data.local.datastore.TradingCacheSession
import com.upper.trading.data.local.db.dao.TradingSnapshotDao
import com.upper.trading.data.local.db.entity.TradingSnapshotEntity
import com.upper.trading.data.remote.dto.market.TickerItemDto
import com.upper.trading.data.remote.dto.notification.NotificationListDto
import com.upper.trading.data.remote.dto.spot.SpotOrderItemDto
import com.upper.trading.data.remote.dto.wallet.WalletBalanceDto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TradingCache @Inject constructor(
    private val dao: TradingSnapshotDao,
    private val sessions: TradingCacheSession,
    private val json: Json
) {
    private val wallet = Dataset("wallet_balances", ListSerializer(WalletBalanceDto.serializer()), emptyList())
    private val watchlist = Dataset("watchlist", ListSerializer(TickerItemDto.serializer()), emptyList())
    private val spot = Dataset("spot_orders", ListSerializer(SpotOrderItemDto.serializer()), emptyList())
    private val notifications = Dataset("notifications", NotificationListDto.serializer(), null)
    private val writes = Mutex()

    fun observeWalletBalances(): Flow<List<WalletBalanceDto>> = observe(wallet).map { it.orEmpty() }
    fun observeWatchlist(): Flow<List<TickerItemDto>> = observe(watchlist).map { it.orEmpty() }
    fun observeSpotOrders(): Flow<List<SpotOrderItemDto>> = observe(spot).map { it.orEmpty() }
    fun observeNotifications(): Flow<NotificationListDto?> = observe(notifications)

    suspend fun walletBalances(fetch: suspend () -> List<WalletBalanceDto>) = refresh(wallet, fetch)
    suspend fun watchlist(fetch: suspend () -> List<TickerItemDto>) = refresh(watchlist, fetch)
    suspend fun spotOrders(fetch: suspend () -> List<SpotOrderItemDto>) = refresh(spot, fetch)
    suspend fun notifications(fetch: suspend () -> NotificationListDto) = refresh(notifications, fetch)

    suspend fun deleteSession(session: String) {
        writes.withLock { dao.deleteSession(session) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> observe(dataset: Dataset<T>): Flow<T?> = sessions.sessionIds.flatMapLatest { session ->
        if (session == null) {
            flowOf(dataset.empty)
        } else {
            dao.observe(session, mode(), dataset.name).map { payload ->
                if (payload == null) {
                    dataset.empty
                } else {
                    try {
                        json.decodeFromString(dataset.serializer, payload)
                    } catch (_: SerializationException) {
                        dataset.empty
                    }
                }
            }
        }
    }

    private suspend fun <T> refresh(dataset: Dataset<T>, fetch: suspend () -> T): T =
        dataset.refreshLock.withLock {
            val scope = currentScope()
            val value = fetch()
            if (scope != null) {
                writes.withLock {
                    if (scope == currentScope()) {
                        dao.upsert(
                            TradingSnapshotEntity(
                                scope.session,
                                scope.mode,
                                dataset.name,
                                json.encodeToString(dataset.serializer, value)
                            )
                        )
                    }
                }
            }
            value
        }

    private suspend fun currentScope(): Scope? = sessions.sessionIds.first()?.let { Scope(it, mode()) }

    private fun mode(): String = if (NetworkConfig.isMockEnabled) "mock" else "backend"

    private data class Scope(val session: String, val mode: String)

    private class Dataset<T>(
        val name: String,
        val serializer: KSerializer<T>,
        val empty: T?,
        val refreshLock: Mutex = Mutex()
    )
}
