package com.upper.trading.core.network.mock

/**
 * Mock JSON payloads for Module 05 (Payment Methods - Cards) matching OpenAPI 3.0.3 schemas.
 */
object MockCardData {

    data class MockCardRecord(
        val id: String,
        val brand: String,
        val maskedNumber: String,
        val nameOnCard: String,
        val expiryMmYy: String,
        val isVerified: Boolean,
        val isDefault: Boolean,
        val cardFingerprint: String? = null
    )

    fun buildCardItemJson(card: MockCardRecord): String = """
        {
            "id": "${card.id}",
            "brand": "${card.brand}",
            "masked_number": "${card.maskedNumber}",
            "name_on_card": "${card.nameOnCard}",
            "expiry_mm_yy": "${card.expiryMmYy}",
            "is_verified": ${card.isVerified},
            "is_default": ${card.isDefault}
        }
    """.trimIndent()

    fun buildCardListJson(cards: List<MockCardRecord>): String {
        val itemsJson = cards.joinToString(separator = ",\n") { buildCardItemJson(it) }
        return "[\n$itemsJson\n]"
    }

    fun buildAddCardPendingJson(cardId: String): String = """
        {
            "card_id": "$cardId",
            "status": "PENDING_OTP"
        }
    """.trimIndent()

    val ERROR_CARD_DECLINED_JSON: String = """
        {
            "code": "${MockCardConstants.CODE_CARD_DECLINED}",
            "message": "${MockCardConstants.MSG_CARD_DECLINED}",
            "trace_id": "trace-card-400"
        }
    """.trimIndent()

    val ERROR_CARD_ALREADY_EXISTS_JSON: String = """
        {
            "code": "${MockCardConstants.CODE_CARD_ALREADY_EXISTS}",
            "message": "${MockCardConstants.MSG_CARD_ALREADY_EXISTS}",
            "trace_id": "trace-card-409"
        }
    """.trimIndent()

    val ERROR_CARD_NOT_FOUND_JSON: String = """
        {
            "code": "${MockCardConstants.CODE_CARD_NOT_FOUND}",
            "message": "${MockCardConstants.MSG_CARD_NOT_FOUND}",
            "trace_id": "trace-card-404"
        }
    """.trimIndent()

    val ERROR_INTERNAL_SERVER_JSON: String = """
        {
            "code": "${MockCardConstants.CODE_INTERNAL_ERROR}",
            "message": "${MockCardConstants.MSG_INTERNAL_ERROR}",
            "trace_id": "trace-card-500"
        }
    """.trimIndent()

    val ERROR_SERVICE_UNAVAILABLE_JSON: String = """
        {
            "code": "${MockCardConstants.CODE_SERVICE_UNAVAILABLE}",
            "message": "${MockCardConstants.MSG_SERVICE_UNAVAILABLE}",
            "trace_id": "trace-card-503"
        }
    """.trimIndent()
}
