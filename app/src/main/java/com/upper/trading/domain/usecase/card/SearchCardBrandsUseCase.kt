package com.upper.trading.domain.usecase.card

import com.upper.trading.di.qualifier.DefaultDispatcher
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardGroup
import com.upper.trading.domain.repository.CardRepository
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SearchCardBrandsUseCase @Inject constructor(
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
    private val repository: CardRepository
) {
    suspend operator fun invoke(query: String = ""): Map<CardGroup, List<CardBrand>> =
        withContext(defaultDispatcher) {
            if (query.isBlank()) {
                return@withContext repository.getGroupedCardBrands().toImmutableMap()
            }
            val trimmed = query.trim()
            repository.getCardBrands()
                .filter { brand ->
                    brand.displayName.contains(trimmed, ignoreCase = true) ||
                        brand.type.apiCode.contains(trimmed, ignoreCase = true) ||
                        brand.group.name.contains(trimmed, ignoreCase = true)
                }
                .groupBy { it.group }
                .toImmutableMap()
        }
}
