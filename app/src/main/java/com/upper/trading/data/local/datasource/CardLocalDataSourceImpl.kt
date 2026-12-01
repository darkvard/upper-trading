package com.upper.trading.data.local.datasource

import com.upper.trading.data.local.db.dao.CardDao
import com.upper.trading.data.local.db.entity.CardEntity
import com.upper.trading.data.remote.dto.card.CardItemDto
import com.upper.trading.domain.storage.UserSessionDataStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CardLocalDataSourceImpl @Inject constructor(
    private val cardDao: CardDao,
    private val userSessionDataStorage: UserSessionDataStorage
) : CardLocalDataSource {

    override val cachedCards: Flow<List<CardItemDto>> =
        cardDao.observeAllCards().map { entities -> entities.map { it.toDto() } }

    override suspend fun existsCardByNumber(rawCardNumber: String): Boolean {
        val digits = rawCardNumber.filter { it.isDigit() }
        if (digits.isEmpty()) return false
        return cardDao.existsByFingerprint(hashPan(digits))
    }

    override suspend fun saveCards(cards: List<CardItemDto>) {
        cardDao.replaceAllPreservingFingerprints(cards.map { it.toEntity() })
        userSessionDataStorage.setHasLinkedCard(cards.any { it.isVerified })
    }

    override suspend fun upsertCard(card: CardItemDto, rawCardNumber: String?) {
        val fingerprint = rawCardNumber?.filter { it.isDigit() }
            ?.takeIf { it.isNotEmpty() }
            ?.let(::hashPan)
        cardDao.upsert(card.toEntity(fingerprint))
        val allCards = cardDao.getAllCardsOnce()
        userSessionDataStorage.setHasLinkedCard(allCards.any { it.isVerified })
    }

    override suspend fun removeCard(cardId: String) {
        cardDao.deleteById(cardId)
        val allCards = cardDao.getAllCardsOnce()
        userSessionDataStorage.setHasLinkedCard(allCards.any { it.isVerified })
    }

    override suspend fun clearCards() {
        cardDao.deleteAll()
        userSessionDataStorage.setHasLinkedCard(false)
    }

    private fun hashPan(digits: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(digits.toByteArray())
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }

    private fun CardEntity.toDto(): CardItemDto = CardItemDto(
        id = id,
        brand = brand,
        maskedNumber = maskedNumber,
        nameOnCard = nameOnCard,
        expiryMmYy = expiryMmYy,
        isVerified = isVerified,
        isDefault = isDefault
    )

    private fun CardItemDto.toEntity(fingerprint: String? = null): CardEntity = CardEntity(
        id = id,
        brand = brand,
        maskedNumber = maskedNumber,
        nameOnCard = nameOnCard,
        expiryMmYy = expiryMmYy,
        isVerified = isVerified,
        isDefault = isDefault,
        cardFingerprint = fingerprint
    )
}
