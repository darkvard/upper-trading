package com.upper.trading.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.data.local.db.dao.TradingSnapshotDao
import com.upper.trading.data.local.db.entity.CardEntity
import com.upper.trading.data.local.db.entity.TradingSnapshotEntity

@Database(
    entities = [CardEntity::class, TradingSnapshotEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun tradingSnapshotDao(): TradingSnapshotDao
}
