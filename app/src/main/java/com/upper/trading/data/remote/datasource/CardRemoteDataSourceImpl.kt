package com.upper.trading.data.remote.datasource

import com.upper.trading.core.network.util.safeApiCall
import com.upper.trading.data.remote.api.CardApi
import com.upper.trading.data.remote.dto.card.AddCardRequestDto
import com.upper.trading.data.remote.dto.card.AddCardResponseDto
import com.upper.trading.data.remote.dto.card.CardItemDto
import com.upper.trading.data.remote.dto.card.VerifyCardOtpRequestDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CardRemoteDataSourceImpl @Inject constructor(
    private val cardApi: CardApi,
    private val json: Json
) : CardRemoteDataSource {

    override suspend fun listLinkedCards(): List<CardItemDto> = safeApiCall(json) {
        cardApi.listLinkedCards()
    }

    override suspend fun addLinkedCard(
        idempotencyKey: String,
        request: AddCardRequestDto
    ): AddCardResponseDto = safeApiCall(json) {
        cardApi.addLinkedCard(idempotencyKey, request)
    }

    override suspend fun verifyLinkedCardOtp(
        cardId: String,
        request: VerifyCardOtpRequestDto
    ): CardItemDto = safeApiCall(json) {
        cardApi.verifyLinkedCardOtp(cardId, request)
    }

    override suspend fun deleteLinkedCard(cardId: String): Unit = safeApiCall(json) {
        val res = cardApi.deleteLinkedCard(cardId)
        if (!res.isSuccessful) throw HttpException(res)
    }
}
