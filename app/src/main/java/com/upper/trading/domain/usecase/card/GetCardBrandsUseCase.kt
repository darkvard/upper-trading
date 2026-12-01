package com.upper.trading.domain.usecase.card

import com.upper.trading.di.qualifier.DefaultDispatcher
import com.upper.trading.domain.model.CardPickerData
import com.upper.trading.domain.model.CardSelectionData
import com.upper.trading.domain.repository.CardRepository
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetCardBrandsUseCase @Inject constructor(
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
    private val repository: CardRepository
) {
    suspend operator fun invoke(): CardSelectionData = withContext(defaultDispatcher) {
        val defaultCard = repository.getDefaultCardBrand()
        val groupedMap = repository.getGroupedCardBrands().toImmutableMap()
        val popularList = repository.getPopularCardBrands().toImmutableList()

        CardSelectionData(
            defaultCard = defaultCard,
            pickerData = CardPickerData(
                popularCards = popularList,
                groupedCards = groupedMap
            )
        )
    }
}
