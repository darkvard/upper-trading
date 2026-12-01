package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockAuthConstants
import com.upper.trading.core.network.mock.MockAuthData
import com.upper.trading.core.network.mock.MockCardConstants
import com.upper.trading.core.network.mock.MockCardData
import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.domain.validator.CardValidator
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import okio.Buffer
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dispatcher that maps Payment Methods (Cards) API endpoints (Module 05) to stateful mock responses.
 * Hydrates once from Room [CardDao] on process start so mock data survives app restarts.
 */
@Singleton
class CardSimulationDispatcher @Inject constructor(
    private val json: Json,
    private val cardValidator: CardValidator,
    private val cardDao: CardDao
) {
    private val cards = mutableListOf<MockCardData.MockCardRecord>()

    @Volatile
    private var isHydrated: Boolean = false

    fun dispatch(request: Request): SimulationResult? {
        val path = request.url.encodedPath
        val method = request.method

        if (!path.contains("/payment-methods/cards")) return null

        ensureHydrated()
        val bodyString = readBody(request)

        return synchronized(cards) {
            when {
                path.endsWith("/payment-methods/cards") && method == "GET" -> {
                    val verifiedCards = cards.filter { it.isVerified }
                    SimulationResult(200, MockCardData.buildCardListJson(verifiedCards))
                }

                path.endsWith("/payment-methods/cards") && method == "POST" -> {
                    handleAddCard(bodyString)
                }

                path.matches(VERIFY_PATH_REGEX) && method == "POST" -> {
                    val cardId = VERIFY_PATH_REGEX.find(path)?.groupValues?.getOrNull(1).orEmpty()
                    handleVerifyCard(cardId, bodyString)
                }

                path.matches(CARD_ID_PATH_REGEX) && method == "DELETE" -> {
                    val cardId = CARD_ID_PATH_REGEX.find(path)?.groupValues?.getOrNull(1).orEmpty()
                    handleDeleteCard(cardId)
                }

                else -> null
            }
        }
    }

    private fun ensureHydrated() {
        if (isHydrated) return
        synchronized(cards) {
            if (isHydrated) return
            val persisted = runCatching { runBlocking { cardDao.getAllCardsOnce() } }
                .getOrDefault(emptyList())
            cards.clear()
            cards.addAll(
                persisted.map { entity ->
                    MockCardData.MockCardRecord(
                        id = entity.id,
                        brand = entity.brand,
                        maskedNumber = entity.maskedNumber,
                        nameOnCard = entity.nameOnCard,
                        expiryMmYy = entity.expiryMmYy,
                        isVerified = entity.isVerified,
                        isDefault = entity.isDefault,
                        cardFingerprint = entity.cardFingerprint
                    )
                }
            )
            isHydrated = true
        }
    }

    private fun handleAddCard(bodyString: String): SimulationResult {
        val obj = runCatching { json.parseToJsonElement(bodyString).jsonObject }.getOrNull()
            ?: return SimulationResult(400, MockCardData.ERROR_CARD_DECLINED_JSON)

        val rawNumber = obj["card_number"]?.jsonPrimitive?.contentOrNull.orEmpty().filter { it.isDigit() }
        val nameOnCard = obj["name_on_card"]?.jsonPrimitive?.contentOrNull.orEmpty().trim().uppercase()
        val expiryMmYy = obj["expiry_mm_yy"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()

        // Simulated 500 / 503 / 400 / 409 error triggers
        when {
            rawNumber == MockCardConstants.TRIGGER_ERROR_500_CARD_NUMBER ||
                nameOnCard.contains(MockCardConstants.TRIGGER_NAME_ERROR_500) -> {
                return SimulationResult(500, MockCardData.ERROR_INTERNAL_SERVER_JSON)
            }
            rawNumber == MockCardConstants.TRIGGER_ERROR_503_CARD_NUMBER ||
                nameOnCard.contains(MockCardConstants.TRIGGER_NAME_ERROR_503) -> {
                return SimulationResult(503, MockCardData.ERROR_SERVICE_UNAVAILABLE_JSON)
            }
            rawNumber.isBlank() || nameOnCard.isBlank() || expiryMmYy.isBlank() ||
                rawNumber == MockCardConstants.TRIGGER_DECLINED_CARD_NUMBER ||
                nameOnCard.contains(MockCardConstants.TRIGGER_NAME_DECLINE) -> {
                return SimulationResult(400, MockCardData.ERROR_CARD_DECLINED_JSON)
            }
        }

        val fingerprint = hashPan(rawNumber)
        val isDuplicateOnServer = rawNumber == MockCardConstants.TRIGGER_DUPLICATE_CARD_NUMBER ||
            cards.any { it.isVerified && it.cardFingerprint == fingerprint }
        if (isDuplicateOnServer) {
            return SimulationResult(409, MockCardData.ERROR_CARD_ALREADY_EXISTS_JSON)
        }

        val cardId = UUID.randomUUID().toString()
        val detectedBrand = cardValidator.detectCardType(rawNumber).apiCode
        val maskedNumber = formatMaskedNumber(rawNumber)

        cards.add(
            MockCardData.MockCardRecord(
                id = cardId,
                brand = detectedBrand,
                maskedNumber = maskedNumber,
                nameOnCard = nameOnCard,
                expiryMmYy = expiryMmYy,
                isVerified = false,
                isDefault = cards.none { it.isVerified },
                cardFingerprint = fingerprint
            )
        )
        return SimulationResult(202, MockCardData.buildAddCardPendingJson(cardId))
    }

    private fun handleVerifyCard(cardId: String, bodyString: String): SimulationResult {
        val otpCode = runCatching {
            json.parseToJsonElement(bodyString).jsonObject["otp_code"]?.jsonPrimitive?.contentOrNull
        }.getOrNull().orEmpty()

        val isMatchingOtp = otpCode == MockAuthConstants.currentActiveOtp ||
            otpCode == MockAuthConstants.DEV_BYPASS_OTP ||
            otpCode == MockAuthConstants.SAMPLE_VALID_OTP
        if (!isMatchingOtp || otpCode == MockAuthConstants.TRIGGER_ERROR_OTP) {
            return SimulationResult(400, MockAuthData.ERROR_OTP_JSON)
        }

        val index = cards.indexOfFirst { it.id == cardId }
        if (index == -1) {
            return SimulationResult(404, MockCardData.ERROR_CARD_NOT_FOUND_JSON)
        }

        val verified = cards[index].copy(isVerified = true)
        cards[index] = verified
        return SimulationResult(200, MockCardData.buildCardItemJson(verified))
    }

    private fun handleDeleteCard(cardId: String): SimulationResult {
        val target = cards.firstOrNull { it.id == cardId }
            ?: return SimulationResult(404, MockCardData.ERROR_CARD_NOT_FOUND_JSON)

        if (target.nameOnCard.contains(MockCardConstants.TRIGGER_NAME_FAIL_DELETE)) {
            return SimulationResult(500, MockCardData.ERROR_INTERNAL_SERVER_JSON)
        }

        cards.remove(target)
        if (cards.isNotEmpty() && cards.none { it.isDefault && it.isVerified }) {
            val firstVerifiedIdx = cards.indexOfFirst { it.isVerified }
            if (firstVerifiedIdx >= 0) {
                cards[firstVerifiedIdx] = cards[firstVerifiedIdx].copy(isDefault = true)
            }
        }
        return SimulationResult(204, "")
    }

    private fun formatMaskedNumber(digits: String): String {
        val last2 = digits.takeLast(2).padStart(2, '*')
        return "**** **** **** **$last2"
    }

    private fun hashPan(digits: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(digits.toByteArray())
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }

    private fun readBody(request: Request): String = runCatching {
        val buffer = Buffer()
        request.body?.writeTo(buffer)
        buffer.readUtf8()
    }.getOrDefault("")

    private companion object {
        val VERIFY_PATH_REGEX = Regex(".*/payment-methods/cards/([^/]+)/verify$")
        val CARD_ID_PATH_REGEX = Regex(".*/payment-methods/cards/([^/]+)$")
    }
}
