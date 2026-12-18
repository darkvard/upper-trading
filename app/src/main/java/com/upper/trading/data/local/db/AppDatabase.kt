package com.upper.trading.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.data.local.db.dao.FavoriteSymbolDao
import com.upper.trading.data.local.db.dao.TradingSymbolDao
import com.upper.trading.data.local.db.entity.CardEntity
import com.upper.trading.data.local.db.entity.FavoriteSymbolEntity
import com.upper.trading.data.local.db.entity.SymbolEntity

@Database(
    entities = [
        CardEntity::class,
        SymbolEntity::class,
        FavoriteSymbolEntity::class,
    ],
    version = 9,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun tradingSymbolDao(): TradingSymbolDao
    abstract fun favoriteSymbolDao(): FavoriteSymbolDao
}
