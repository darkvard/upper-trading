package com.upper.trading.di

import android.content.Context
import androidx.room.Room
import com.upper.trading.data.local.db.AppDatabase
import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.data.local.db.dao.FavoriteSymbolDao
import com.upper.trading.data.local.db.dao.TradingSymbolDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "upper_trading.db"
        )
            // Dev mode: wipe and recreate local tables on schema changes instead of manual migrations to prevent crashes.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    fun provideCardDao(database: AppDatabase): CardDao = database.cardDao()

    @Provides
    fun provideTradingSymbolDao(database: AppDatabase): TradingSymbolDao = database.tradingSymbolDao()

    @Provides
    fun provideFavoriteSymbolDao(database: AppDatabase): FavoriteSymbolDao = database.favoriteSymbolDao()
}
