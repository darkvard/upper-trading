package com.upper.trading.data.local.datasource

import com.upper.trading.data.remote.dto.card.CardItemDto
import kotlinx.coroutines.flow.Flow

interface CardLocalDataSource {
    val cachedCards: Flow<List<CardItemDto>>
    suspend fun existsCardByNumber(rawCardNumber: String): Boolean
    suspend fun saveCards(cards: List<CardItemDto>)
    suspend fun upsertCard(card: CardItemDto, rawCardNumber: String? = null)
    suspend fun removeCard(cardId: String)
    suspend fun clearCards()
}
