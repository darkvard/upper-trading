package com.upper.trading.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.upper.trading.data.local.db.entity.SymbolEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TradingSymbolDao {
    @Query(
        """SELECT * FROM trading_symbols
            WHERE (:assetCategory IS NULL OR asset_category = :assetCategory)
            ORDER BY symbol COLLATE NOCASE ASC""",
    )
    suspend fun list(assetCategory: String?): List<SymbolEntity>

    @Query(
        """SELECT * FROM trading_symbols
            WHERE (:assetCategory IS NULL OR asset_category = :assetCategory)
            ORDER BY symbol COLLATE NOCASE ASC""",
    )
    fun observeAll(assetCategory: String?): Flow<List<SymbolEntity>>

    @Upsert
    suspend fun upsertAll(symbols: List<SymbolEntity>)

    @Query("DELETE FROM trading_symbols WHERE id NOT IN (:ids)")
    suspend fun deleteMissingFromAll(ids: List<String>)

    @Query("DELETE FROM trading_symbols")
    suspend fun deleteAll()

    @Query("DELETE FROM trading_symbols WHERE asset_category = :assetCategory AND id NOT IN (:ids)")
    suspend fun deleteMissingFromAssetCategory(assetCategory: String, ids: List<String>)

    @Query("DELETE FROM trading_symbols WHERE asset_category = :assetCategory")
    suspend fun deleteAssetCategory(assetCategory: String)

    @Transaction
    suspend fun replaceAll(symbols: List<SymbolEntity>) {
        if (symbols.isEmpty()) {
            deleteAll()
            return
        }
        upsertAll(symbols)
        deleteMissingFromAll(symbols.map(SymbolEntity::id))
    }

    @Transaction
    suspend fun replaceAssetCategory(assetCategory: String, symbols: List<SymbolEntity>) {
        if (symbols.isEmpty()) {
            deleteAssetCategory(assetCategory)
            return
        }
        upsertAll(symbols)
        deleteMissingFromAssetCategory(assetCategory, symbols.map(SymbolEntity::id))
    }
}
