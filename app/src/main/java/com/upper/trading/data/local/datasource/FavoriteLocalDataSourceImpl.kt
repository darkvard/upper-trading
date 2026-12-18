package com.upper.trading.data.local.datasource

import com.upper.trading.data.local.db.dao.FavoriteSymbolDao
import com.upper.trading.data.local.db.entity.FavoriteSymbolEntity
import com.upper.trading.data.remote.dto.market.TradingSymbolTickerDto
import com.upper.trading.domain.storage.UserSessionDataStorage
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@Singleton
class FavoriteLocalDataSourceImpl @Inject constructor(
    private val dao: FavoriteSymbolDao,
    private val userSessionDataStorage: UserSessionDataStorage,
) : FavoriteLocalDataSource {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeFavorites(): Flow<Map<String, Boolean>> = ownerIds()
        .flatMapLatest { ownerId ->
            dao.observeOwner(ownerId).map { rows -> rows.associate { it.symbolId to it.isFavorite } }
        }
        .distinctUntilChanged()

    override suspend fun getFavorites(): Map<String, Boolean> =
        dao.listOwner(currentOwnerId()).associate { it.symbolId to it.isFavorite }

    override suspend fun updateFromServer(
        tickers: List<TradingSymbolTickerDto>,
        replaceOwnerFavorites: Boolean,
    ) {
        val ownerId = currentOwnerId()
        val favoriteRows = tickers
            .filter { it.id.isNotBlank() && (replaceOwnerFavorites || it.isFavorite) }
            .map { ticker ->
                FavoriteSymbolEntity(
                    ownerId = ownerId,
                    symbolId = ticker.id,
                    isFavorite = ticker.isFavorite,
                    updatedAtMillis = System.currentTimeMillis(),
                )
            }
        if (replaceOwnerFavorites) {
            dao.replaceOwner(ownerId, favoriteRows)
        } else {
            val existingSymbolIds = dao.listOwner(ownerId).mapTo(mutableSetOf()) { it.symbolId }
            favoriteRows
                .filterNot { it.symbolId in existingSymbolIds }
                .forEach { favorite -> dao.upsert(favorite) }
        }
    }

    override suspend fun setFavorite(symbolId: String, isFavorite: Boolean) {
        dao.upsert(
            FavoriteSymbolEntity(
                ownerId = currentOwnerId(),
                symbolId = symbolId,
                isFavorite = isFavorite,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    private fun ownerIds(): Flow<String> = userSessionDataStorage.userId
        .map { userId -> userId ?: userSessionDataStorage.getDeviceId() }
        .distinctUntilChanged()

    private suspend fun currentOwnerId(): String =
        userSessionDataStorage.userId.first() ?: userSessionDataStorage.getDeviceId()
}
