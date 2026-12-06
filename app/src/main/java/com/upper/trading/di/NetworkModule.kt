package com.upper.trading.di

import com.upper.trading.BuildConfig
import com.upper.trading.core.network.config.NetworkConfig
import com.upper.trading.core.network.engine.AuthInterceptor
import com.upper.trading.core.network.engine.NetworkSimulationInterceptor
import com.upper.trading.core.network.engine.TokenAuthenticator
import com.upper.trading.data.remote.api.AuthApi
import com.upper.trading.data.remote.api.CardApi
import com.upper.trading.data.remote.api.KycApi
import com.upper.trading.data.remote.api.ProfileApi
import com.upper.trading.data.remote.api.SecurityApi
import com.upper.trading.data.remote.api.WalletApi
import com.upper.trading.data.remote.api.MarketApi
import com.upper.trading.data.remote.api.SpotApi
import com.upper.trading.data.remote.api.P2PApi
import com.upper.trading.data.remote.api.StrategyApi
import com.upper.trading.data.remote.api.AnalyticsApi
import com.upper.trading.data.remote.api.NotificationApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideNetworkJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        simulationInterceptor: NetworkSimulationInterceptor,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            // Custom middleware: auto-routes to mock or passes through to real server
            .addInterceptor(simulationInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json; charset=utf-8".toMediaType()
        return Retrofit.Builder()
            .baseUrl(NetworkConfig.getBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProfileApi(retrofit: Retrofit): ProfileApi {
        return retrofit.create(ProfileApi::class.java)
    }

    @Provides
    @Singleton
    fun provideSecurityApi(retrofit: Retrofit): SecurityApi {
        return retrofit.create(SecurityApi::class.java)
    }

    @Provides
    @Singleton
    fun provideKycApi(retrofit: Retrofit): KycApi {
        return retrofit.create(KycApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCardApi(retrofit: Retrofit): CardApi {
        return retrofit.create(CardApi::class.java)
    }

    @Provides
    @Singleton
    fun provideWalletApi(retrofit: Retrofit): WalletApi =
        retrofit.create(WalletApi::class.java)

    @Provides
    @Singleton
    fun provideMarketApi(retrofit: Retrofit): MarketApi =
        retrofit.create(MarketApi::class.java)

    @Provides
    @Singleton
    fun provideSpotApi(retrofit: Retrofit): SpotApi =
        retrofit.create(SpotApi::class.java)

    @Provides
    @Singleton
    fun provideP2PApi(retrofit: Retrofit): P2PApi =
        retrofit.create(P2PApi::class.java)

    @Provides
    @Singleton
    fun provideStrategyApi(retrofit: Retrofit): StrategyApi =
        retrofit.create(StrategyApi::class.java)

    @Provides
    @Singleton
    fun provideAnalyticsApi(retrofit: Retrofit): AnalyticsApi =
        retrofit.create(AnalyticsApi::class.java)

    @Provides
    @Singleton
    fun provideNotificationApi(retrofit: Retrofit): NotificationApi =
        retrofit.create(NotificationApi::class.java)
}
