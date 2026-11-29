package com.upper.trading.domain.usecase.country

import com.upper.trading.di.qualifier.DefaultDispatcher
import com.upper.trading.domain.model.Country
import com.upper.trading.domain.repository.CountryRepository
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SearchCountryUseCase @Inject constructor(
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
    private val repository: CountryRepository
) {
    suspend operator fun invoke(query: String = ""): Map<Char, List<Country>> = withContext(defaultDispatcher) {
        if (query.isBlank()) {
            return@withContext repository.getGroupedCountries().toImmutableMap()
        }
        val trimmed = query.trim()
        repository.getCountries()
            .filter { country ->
                country.name.contains(trimmed, ignoreCase = true) ||
                        country.dialCode.contains(trimmed, ignoreCase = true) ||
                        country.code.contains(trimmed, ignoreCase = true)
            }
            .sortedBy { it.name }
            .groupBy { it.name.firstOrNull()?.uppercaseChar() ?: '#' }
            .toImmutableMap()
    }
}
