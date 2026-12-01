package com.upper.trading.data.remote.dto.card

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddCardRequestDto(
    @SerialName("card_number") val cardNumber: String,
    @SerialName("name_on_card") val nameOnCard: String,
    @SerialName("expiry_mm_yy") val expiryMmYy: String,
    @SerialName("cvv") val cvv: String
)

@Serializable
data class AddCardResponseDto(
    @SerialName("card_id") val cardId: String,
    @SerialName("status") val status: String
)

@Serializable
data class VerifyCardOtpRequestDto(
    @SerialName("otp_code") val otpCode: String
)

@Serializable
data class CardItemDto(
    @SerialName("id") val id: String,
    @SerialName("brand") val brand: String,
    @SerialName("masked_number") val maskedNumber: String,
    @SerialName("name_on_card") val nameOnCard: String,
    @SerialName("expiry_mm_yy") val expiryMmYy: String,
    @SerialName("is_verified") val isVerified: Boolean = false,
    @SerialName("is_default") val isDefault: Boolean = false
)
