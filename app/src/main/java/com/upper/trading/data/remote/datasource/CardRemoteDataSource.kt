package com.upper.trading.data.remote.datasource

import com.upper.trading.data.remote.dto.card.AddCardRequestDto
import com.upper.trading.data.remote.dto.card.AddCardResponseDto
import com.upper.trading.data.remote.dto.card.CardItemDto
import com.upper.trading.data.remote.dto.card.VerifyCardOtpRequestDto

interface CardRemoteDataSource {
    suspend fun listLinkedCards(): List<CardItemDto>
    suspend fun addLinkedCard(idempotencyKey: String, request: AddCardRequestDto): AddCardResponseDto
    suspend fun verifyLinkedCardOtp(cardId: String, request: VerifyCardOtpRequestDto): CardItemDto
    suspend fun deleteLinkedCard(cardId: String)
}
