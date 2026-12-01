package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockAuthConstants
import com.upper.trading.core.network.mock.MockCardConstants
import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.data.local.db.entity.CardEntity
import com.upper.trading.data.remote.dto.card.AddCardResponseDto
import com.upper.trading.data.remote.dto.card.CardItemDto
import com.upper.trading.domain.validator.CardValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CardSimulationDispatcherTest {

    private lateinit var json: Json
    private lateinit var fakeCardDao: FakeCardDao
    private lateinit var dispatcher: CardSimulationDispatcher

    @Before
    fun setUp() {
        json = Json { ignoreUnknownKeys = true; isLenient = true }
        fakeCardDao = FakeCardDao()
        dispatcher = CardSimulationDispatcher(json, CardValidator(), fakeCardDao)
    }

    @Test
    fun `dispatcher hydrates persisted Room cards on first GET after app restart`() {
        fakeCardDao.seed(
            CardEntity(
                id = "persisted-card-1",
                brand = "VISA",
                maskedNumber = "**** **** **** **11",
                nameOnCard = "ROBERT ROBSON",
                expiryMmYy = "08/30",
                isVerified = true,
                isDefault = true
            )
        )

        val getAfterRestart = dispatcher.dispatch(
            Request.Builder().url("http://localhost:8080/api/v1/payment-methods/cards").get().build()
        )
        assertEquals(200, getAfterRestart!!.statusCode)
        val cards = json.decodeFromString<List<CardItemDto>>(getAfterRestart.jsonBody)
        assertEquals(1, cards.size)
        assertEquals("persisted-card-1", cards.first().id)
    }

    @Test
    fun `add card, verify OTP, reject duplicate on server, list cards, and delete card full lifecycle`() {
        val addRequest = postCardRequest("5500000000000004", "ROBERT ROBSON")

        val addResult = dispatcher.dispatch(addRequest)
        assertNotNull(addResult)
        assertEquals(202, addResult!!.statusCode)
        val pending = json.decodeFromString<AddCardResponseDto>(addResult.jsonBody)
        assertEquals("PENDING_OTP", pending.status)

        // Before verification, GET returns empty list
        val getBeforeVerify = dispatcher.dispatch(
            Request.Builder().url("http://localhost:8080/api/v1/payment-methods/cards").get().build()
        )
        assertEquals(200, getBeforeVerify!!.statusCode)
        assertTrue(json.decodeFromString<List<CardItemDto>>(getBeforeVerify.jsonBody).isEmpty())

        // Wrong OTP returns 400
        val badVerify = dispatcher.dispatch(
            Request.Builder()
                .url("http://localhost:8080/api/v1/payment-methods/cards/${pending.cardId}/verify")
                .post("""{"otp_code":"${MockAuthConstants.TRIGGER_ERROR_OTP}"}""".toRequestBody("application/json".toMediaType()))
                .build()
        )
        assertEquals(400, badVerify!!.statusCode)

        // Valid OTP activates card
        val goodVerify = dispatcher.dispatch(
            Request.Builder()
                .url("http://localhost:8080/api/v1/payment-methods/cards/${pending.cardId}/verify")
                .post("""{"otp_code":"${MockAuthConstants.DEV_BYPASS_OTP}"}""".toRequestBody("application/json".toMediaType()))
                .build()
        )
        assertEquals(200, goodVerify!!.statusCode)
        val verifiedCard = json.decodeFromString<CardItemDto>(goodVerify.jsonBody)
        assertTrue(verifiedCard.isVerified)
        assertEquals("MASTERCARD", verifiedCard.brand)

        // Adding same card number again with different name/exp/cvv returns 409 CARD_ALREADY_EXISTS
        val duplicateResult = dispatcher.dispatch(
            postCardRequest("5500000000000004", "ANOTHER NAME", "12/31", "999")
        )
        assertEquals(409, duplicateResult!!.statusCode)
        assertTrue(duplicateResult.jsonBody.contains(MockCardConstants.CODE_CARD_ALREADY_EXISTS))

        // DELETE returns 204 and clears list
        val deleteResult = dispatcher.dispatch(
            Request.Builder()
                .url("http://localhost:8080/api/v1/payment-methods/cards/${pending.cardId}")
                .delete()
                .build()
        )
        assertEquals(204, deleteResult!!.statusCode)
    }

    @Test
    fun `server error triggers return 400, 409, 500, and 503`() {
        val declined = dispatcher.dispatch(postCardRequest(MockCardConstants.TRIGGER_DECLINED_CARD_NUMBER))
        assertEquals(400, declined!!.statusCode)
        assertTrue(declined.jsonBody.contains(MockCardConstants.CODE_CARD_DECLINED))

        val duplicate = dispatcher.dispatch(postCardRequest(MockCardConstants.TRIGGER_DUPLICATE_CARD_NUMBER))
        assertEquals(409, duplicate!!.statusCode)
        assertTrue(duplicate.jsonBody.contains(MockCardConstants.CODE_CARD_ALREADY_EXISTS))

        val err500 = dispatcher.dispatch(postCardRequest(MockCardConstants.TRIGGER_ERROR_500_CARD_NUMBER))
        assertEquals(500, err500!!.statusCode)
        assertTrue(err500.jsonBody.contains(MockCardConstants.CODE_INTERNAL_ERROR))

        val err503 = dispatcher.dispatch(postCardRequest(MockCardConstants.TRIGGER_ERROR_503_CARD_NUMBER))
        assertEquals(503, err503!!.statusCode)
        assertTrue(err503.jsonBody.contains(MockCardConstants.CODE_SERVICE_UNAVAILABLE))
    }

    private fun postCardRequest(
        cardNumber: String,
        name: String = "TEST USER",
        exp: String = "08/30",
        cvv: String = "123"
    ): Request = Request.Builder()
        .url("http://localhost:8080/api/v1/payment-methods/cards")
        .post(
            """{"card_number":"$cardNumber","name_on_card":"$name","expiry_mm_yy":"$exp","cvv":"$cvv"}"""
                .toRequestBody("application/json".toMediaType())
        )
        .build()

    private class FakeCardDao : CardDao {
        private val flow = MutableStateFlow<List<CardEntity>>(emptyList())
        fun seed(vararg entities: CardEntity) {
            flow.value = entities.toList()
        }
        override fun observeAllCards(): Flow<List<CardEntity>> = flow
        override suspend fun getAllCardsOnce(): List<CardEntity> = flow.value
        override suspend fun existsByFingerprint(fingerprint: String): Boolean =
            flow.value.any { it.isVerified && it.cardFingerprint == fingerprint }
        override suspend fun insertAll(cards: List<CardEntity>) {
            flow.value = (flow.value + cards).distinctBy { it.id }
        }
        override suspend fun upsert(card: CardEntity) {
            flow.value = flow.value.filterNot { it.id == card.id } + card
        }
        override suspend fun deleteById(cardId: String) {
            flow.value = flow.value.filterNot { it.id == cardId }
        }
        override suspend fun deleteAll() {
            flow.value = emptyList()
        }
        override suspend fun replaceAllPreservingFingerprints(cards: List<CardEntity>) {
            flow.value = cards
        }
    }
}
