package com.upper.trading.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.upper.trading.data.local.db.entity.TradingSnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TradingSnapshotDao {
    @Query("SELECT payload FROM trading_snapshots WHERE session = :session AND mode = :mode AND dataset = :dataset")
    fun observe(session: String, mode: String, dataset: String): Flow<String?>

    @Upsert
    suspend fun upsert(snapshot: TradingSnapshotEntity)

    @Query("DELETE FROM trading_snapshots WHERE session = :session")
    suspend fun deleteSession(session: String)
}
