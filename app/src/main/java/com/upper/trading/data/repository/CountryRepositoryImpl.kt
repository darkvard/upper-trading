package com.upper.trading.data.repository

import android.content.Context
import android.telephony.TelephonyManager
import com.upper.trading.data.config.RemoteConfigManager
import com.upper.trading.data.local.datasource.CountryLocalDataSource
import com.upper.trading.di.qualifier.DefaultDispatcher
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.repository.CountryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountryRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
    private val remoteConfig: RemoteConfigManager
) : CountryRepository {

    private var cachedCountries: List<Country>? = null
    private var cachedGroupedCountries: Map<Char, List<Country>>? = null

    private val countryMap: Map<String, Country> by lazy {
        CountryLocalDataSource.COUNTRIES.associateBy { it.code.uppercase() }
    }

    override suspend fun getCountries(): List<Country> = withContext(defaultDispatcher) {
        cachedCountries ?: CountryLocalDataSource.COUNTRIES.also { cachedCountries = it }
    }

    override suspend fun getGroupedCountries(): Map<Char, List<Country>> = withContext(defaultDispatcher) {
        cachedGroupedCountries ?: getCountries()
            .sortedBy { it.name }
            .groupBy { it.name.firstOrNull()?.uppercaseChar() ?: '#' }
            .also { cachedGroupedCountries = it }
    }

    override suspend fun getPopularCountries(): List<Country> = withContext(defaultDispatcher) {
        remoteConfig.getConfigOnce(waitForRemote = false).popularCountryCodes
            .mapNotNull { code -> getCountryByCode(code) }
            .ifEmpty { CountryLocalDataSource.POPULAR_COUNTRY }
    }

    override fun getCountryByCode(code: String): Country? {
        return countryMap[code.trim().uppercase()]
    }

    override suspend fun getDeviceCountryCode(): String? {
        val configuredCode = remoteConfig.getConfigOnce(waitForRemote = false).defaultCountryCode
        return resolveDeviceCountryCode(configuredCode)
    }

    override suspend fun getDefaultCountry(): Country = withContext(defaultDispatcher) {
        getDeviceCountryCode()?.let {
            getCountryByCode(it)
        } ?: CountryLocalDataSource.DEFAULT_COUNTRY
    }

    override fun getDefaultCountrySync(): Country {
        val configuredCode = remoteConfig.configState.value.defaultCountryCode
        return resolveDeviceCountryCode(configuredCode)?.let(::getCountryByCode)
            ?: CountryLocalDataSource.DEFAULT_COUNTRY
    }

    override fun getCountriesSync(): List<Country> = CountryLocalDataSource.COUNTRIES

    private fun resolveDeviceCountryCode(configuredCode: String): String? {
        if (configuredCode.isNotBlank()) return configuredCode

        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val simCountry = telephonyManager?.simCountryIso?.trim().orEmpty()
        if (simCountry.length == 2) return simCountry.uppercase()

        val networkCountry = telephonyManager?.networkCountryIso?.trim().orEmpty()
        if (networkCountry.length == 2) return networkCountry.uppercase()

        val localeCountry = context.resources.configuration.locales[0].country.trim()
        if (localeCountry.length == 2) return localeCountry.uppercase()

        return null
    }
}
