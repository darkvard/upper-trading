package com.upper.trading.di

import com.upper.trading.data.kyc.MlKitDocumentOcrExtractor
import com.upper.trading.data.repository.AuthRepositoryImpl
import com.upper.trading.data.repository.CardRepositoryImpl
import com.upper.trading.data.repository.CountryRepositoryImpl
import com.upper.trading.data.repository.KycRepositoryImpl
import com.upper.trading.data.repository.OnboardingRepositoryImpl
import com.upper.trading.data.repository.ProfileRepositoryImpl
import com.upper.trading.data.repository.SecurityRepositoryImpl
import com.upper.trading.domain.kyc.DocumentOcrExtractor
import com.upper.trading.domain.repository.AuthRepository
import com.upper.trading.domain.repository.CardRepository
import com.upper.trading.domain.repository.CountryRepository
import com.upper.trading.domain.repository.KycRepository
import com.upper.trading.domain.repository.OnboardingRepository
import com.upper.trading.domain.repository.ProfileRepository
import com.upper.trading.domain.repository.SecurityRepository
import com.upper.trading.data.repository.WalletRepositoryImpl
import com.upper.trading.domain.repository.WalletRepository
import com.upper.trading.data.repository.MarketRepositoryImpl
import com.upper.trading.data.repository.TradingSymbolRepositoryImpl
import com.upper.trading.domain.repository.MarketRepository
import com.upper.trading.domain.repository.TradingSymbolRepository
import com.upper.trading.data.repository.SpotRepositoryImpl
import com.upper.trading.domain.repository.SpotRepository
import com.upper.trading.data.repository.P2PRepositoryImpl
import com.upper.trading.domain.repository.P2PRepository
import com.upper.trading.data.repository.StrategyRepositoryImpl
import com.upper.trading.domain.repository.StrategyRepository
import com.upper.trading.data.repository.AnalyticsRepositoryImpl
import com.upper.trading.domain.repository.AnalyticsRepository
import com.upper.trading.data.repository.NotificationRepositoryImpl
import com.upper.trading.domain.repository.NotificationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindOnboardingRepository(
        impl: OnboardingRepositoryImpl
    ): OnboardingRepository

    @Binds
    @Singleton
    abstract fun bindCountryRepository(
        impl: CountryRepositoryImpl
    ): CountryRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: ProfileRepositoryImpl
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindSecurityRepository(
        impl: SecurityRepositoryImpl
    ): SecurityRepository

    @Binds
    @Singleton
    abstract fun bindKycRepository(
        impl: KycRepositoryImpl
    ): KycRepository

    @Binds
    @Singleton
    abstract fun bindCardRepository(
        impl: CardRepositoryImpl
    ): CardRepository

    @Binds
    @Singleton
    abstract fun bindDocumentOcrExtractor(
        impl: MlKitDocumentOcrExtractor
    ): DocumentOcrExtractor

    @Binds
    @Singleton
    abstract fun bindWalletRepository(impl: WalletRepositoryImpl): WalletRepository

    @Binds
    @Singleton
    abstract fun bindMarketRepository(impl: MarketRepositoryImpl): MarketRepository

    @Binds
    @Singleton
    abstract fun bindTradingSymbolRepository(impl: TradingSymbolRepositoryImpl): TradingSymbolRepository

    @Binds
    @Singleton
    abstract fun bindSpotRepository(impl: SpotRepositoryImpl): SpotRepository

    @Binds
    @Singleton
    abstract fun bindP2PRepository(impl: P2PRepositoryImpl): P2PRepository

    @Binds
    @Singleton
    abstract fun bindStrategyRepository(impl: StrategyRepositoryImpl): StrategyRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(impl: AnalyticsRepositoryImpl): AnalyticsRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
}
