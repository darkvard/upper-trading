package com.upper.trading.domain.repository

import com.upper.trading.domain.model.AddCardParams
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardGroup
import com.upper.trading.domain.model.CardType
import com.upper.trading.domain.model.LinkedCard
import kotlinx.coroutines.flow.Flow

interface CardRepository {
    suspend fun getCardBrands(): List<CardBrand>
    suspend fun getGroupedCardBrands(): Map<CardGroup, List<CardBrand>>
    suspend fun getPopularCardBrands(): List<CardBrand>
    suspend fun getDefaultCardBrand(): CardBrand
    fun getCardBrandByType(type: CardType): CardBrand

    fun observeLinkedCards(): Flow<List<LinkedCard>>
    suspend fun isCardAlreadyAddedLocally(cardNumber: String): Boolean
    suspend fun fetchLinkedCards(): Result<List<LinkedCard>>
    suspend fun addCard(params: AddCardParams): Result<String>
    suspend fun verifyCardOtp(cardId: String, otpCode: String): Result<LinkedCard>
    suspend fun deleteCard(cardId: String): Result<Unit>
}
