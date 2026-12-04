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
}
