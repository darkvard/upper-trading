package com.upper.trading.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.data.local.db.entity.CardEntity

@Database(
    entities = [CardEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
}
