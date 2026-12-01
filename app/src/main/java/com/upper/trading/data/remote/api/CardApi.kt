package com.upper.trading.data.remote.api

import com.upper.trading.data.remote.dto.card.AddCardRequestDto
import com.upper.trading.data.remote.dto.card.AddCardResponseDto
import com.upper.trading.data.remote.dto.card.CardItemDto
import com.upper.trading.data.remote.dto.card.VerifyCardOtpRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface CardApi {

    @GET("payment-methods/cards")
    suspend fun listLinkedCards(): List<CardItemDto>

    @POST("payment-methods/cards")
    suspend fun addLinkedCard(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: AddCardRequestDto
    ): AddCardResponseDto

    @POST("payment-methods/cards/{cardId}/verify")
    suspend fun verifyLinkedCardOtp(
        @Path("cardId") cardId: String,
        @Body request: VerifyCardOtpRequestDto
    ): CardItemDto

    @DELETE("payment-methods/cards/{cardId}")
    suspend fun deleteLinkedCard(@Path("cardId") cardId: String): Response<Unit>
}
