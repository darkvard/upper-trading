package com.upper.trading.di

import com.upper.trading.data.local.datasource.AuthLocalDataSource
import com.upper.trading.data.local.datasource.AuthLocalDataSourceImpl
import com.upper.trading.data.local.datasource.CardLocalDataSource
import com.upper.trading.data.local.datasource.CardLocalDataSourceImpl
import com.upper.trading.data.local.datasource.FavoriteLocalDataSource
import com.upper.trading.data.local.datasource.FavoriteLocalDataSourceImpl
import com.upper.trading.data.local.datasource.KycLocalDataSource
import com.upper.trading.data.local.datasource.KycLocalDataSourceImpl
import com.upper.trading.data.local.datasource.ProfileLocalDataSource
import com.upper.trading.data.local.datasource.ProfileLocalDataSourceImpl
import com.upper.trading.data.local.datasource.SecurityLocalDataSource
import com.upper.trading.data.local.datasource.SecurityLocalDataSourceImpl
import com.upper.trading.data.local.datasource.TradingSymbolLocalDataSource
import com.upper.trading.data.local.datasource.TradingSymbolLocalDataSourceImpl
import com.upper.trading.data.remote.datasource.AuthRemoteDataSource
import com.upper.trading.data.remote.datasource.AuthRemoteDataSourceImpl
import com.upper.trading.data.remote.datasource.CardRemoteDataSource
import com.upper.trading.data.remote.datasource.CardRemoteDataSourceImpl
import com.upper.trading.data.remote.datasource.KycRemoteDataSource
import com.upper.trading.data.remote.datasource.KycRemoteDataSourceImpl
import com.upper.trading.data.remote.datasource.MarketRemoteDataSource
import com.upper.trading.data.remote.datasource.MarketRemoteDataSourceImpl
import com.upper.trading.data.remote.datasource.ProfileRemoteDataSource
import com.upper.trading.data.remote.datasource.ProfileRemoteDataSourceImpl
import com.upper.trading.data.remote.datasource.SecurityRemoteDataSource
import com.upper.trading.data.remote.datasource.SecurityRemoteDataSourceImpl
import com.upper.trading.data.remote.datasource.TradingSymbolRemoteDataSource
import com.upper.trading.data.remote.datasource.TradingSymbolRemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    abstract fun bindAuthRemoteDataSource(
        impl: AuthRemoteDataSourceImpl
    ): AuthRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindAuthLocalDataSource(
        impl: AuthLocalDataSourceImpl
    ): AuthLocalDataSource

    @Binds
    @Singleton
    abstract fun bindFavoriteLocalDataSource(
        impl: FavoriteLocalDataSourceImpl
    ): FavoriteLocalDataSource

    @Binds
    @Singleton
    abstract fun bindTradingSymbolLocalDataSource(
        impl: TradingSymbolLocalDataSourceImpl
    ): TradingSymbolLocalDataSource

    @Binds
    @Singleton
    abstract fun bindTradingSymbolRemoteDataSource(
        impl: TradingSymbolRemoteDataSourceImpl
    ): TradingSymbolRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindMarketRemoteDataSource(
        impl: MarketRemoteDataSourceImpl
    ): MarketRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindProfileRemoteDataSource(
        impl: ProfileRemoteDataSourceImpl
    ): ProfileRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindProfileLocalDataSource(
        impl: ProfileLocalDataSourceImpl
    ): ProfileLocalDataSource

    @Binds
    @Singleton
    abstract fun bindSecurityRemoteDataSource(
        impl: SecurityRemoteDataSourceImpl
    ): SecurityRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindSecurityLocalDataSource(
        impl: SecurityLocalDataSourceImpl
    ): SecurityLocalDataSource

    @Binds
    @Singleton
    abstract fun bindKycRemoteDataSource(
        impl: KycRemoteDataSourceImpl
    ): KycRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindKycLocalDataSource(
        impl: KycLocalDataSourceImpl
    ): KycLocalDataSource

    @Binds
    @Singleton
    abstract fun bindCardRemoteDataSource(
        impl: CardRemoteDataSourceImpl
    ): CardRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindCardLocalDataSource(
        impl: CardLocalDataSourceImpl
    ): CardLocalDataSource
}
