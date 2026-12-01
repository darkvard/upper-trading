package com.upper.trading.domain.usecase.country

import com.upper.trading.di.qualifier.DefaultDispatcher
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.model.CountryPickerData
import com.upper.trading.domain.model.CountrySelectionData
import com.upper.trading.domain.repository.CountryRepository
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetCountryUseCase @Inject constructor(
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
    private val repository: CountryRepository
) {
    fun getDefaultCountrySync(): Country = repository.getDefaultCountrySync()

    fun getCountriesSync(): List<Country> = repository.getCountriesSync()

    fun getCountryByCode(code: String): Country? = repository.getCountryByCode(code)

    suspend operator fun invoke(): CountrySelectionData = withContext(defaultDispatcher) {
        val defaultCountry = repository.getDefaultCountry()
        val groupedMap = repository.getGroupedCountries().toImmutableMap()
        val popularList = repository.getPopularCountries().toImmutableList()

        CountrySelectionData(
            defaultCountry = defaultCountry,
            pickerData = CountryPickerData(
                popularCountries = popularList,
                groupedCountries = groupedMap
            )
        )
    }
}
