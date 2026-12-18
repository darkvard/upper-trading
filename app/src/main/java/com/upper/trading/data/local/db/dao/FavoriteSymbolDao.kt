package com.upper.trading.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.upper.trading.data.local.db.entity.FavoriteSymbolEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteSymbolDao {
    @Query("SELECT * FROM favorite_symbols WHERE owner_id = :ownerId")
    fun observeOwner(ownerId: String): Flow<List<FavoriteSymbolEntity>>

    @Query("SELECT * FROM favorite_symbols WHERE owner_id = :ownerId")
    suspend fun listOwner(ownerId: String): List<FavoriteSymbolEntity>

    @Upsert
    suspend fun upsert(favorite: FavoriteSymbolEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(favorites: List<FavoriteSymbolEntity>)

    @Query("DELETE FROM favorite_symbols WHERE owner_id = :ownerId")
    suspend fun deleteOwner(ownerId: String)

    @Transaction
    suspend fun replaceOwner(ownerId: String, favorites: List<FavoriteSymbolEntity>) {
        deleteOwner(ownerId)
        if (favorites.isNotEmpty()) insertAll(favorites)
    }
}
