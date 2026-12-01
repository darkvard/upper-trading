package com.upper.trading.data.repository

import com.upper.trading.data.config.RemoteConfigManager
import com.upper.trading.data.local.datasource.CardBrandLocalDataSource
import com.upper.trading.data.local.datasource.CardLocalDataSource
import com.upper.trading.data.remote.datasource.CardRemoteDataSource
import com.upper.trading.data.remote.dto.card.AddCardRequestDto
import com.upper.trading.data.remote.dto.card.CardItemDto
import com.upper.trading.data.remote.dto.card.VerifyCardOtpRequestDto
import com.upper.trading.di.qualifier.DefaultDispatcher
import com.upper.trading.domain.model.AddCardParams
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardGroup
import com.upper.trading.domain.model.CardType
import com.upper.trading.domain.model.LinkedCard
import com.upper.trading.domain.repository.CardRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CardRepositoryImpl @Inject constructor(
    private val remoteDataSource: CardRemoteDataSource,
    private val localDataSource: CardLocalDataSource,
    private val remoteConfig: RemoteConfigManager,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : CardRepository {

    private var cachedBrands: List<CardBrand>? = null
    private var cachedGroupedBrands: Map<CardGroup, List<CardBrand>>? = null
    private val pendingCardNumbers = ConcurrentHashMap<String, String>()

    private val brandMap: Map<CardType, CardBrand> by lazy {
        CardBrandLocalDataSource.CARD_BRANDS.associateBy { it.type }
    }

    override suspend fun getCardBrands(): List<CardBrand> = withContext(defaultDispatcher) {
        cachedBrands ?: CardBrandLocalDataSource.CARD_BRANDS.also { cachedBrands = it }
    }

    override suspend fun getGroupedCardBrands(): Map<CardGroup, List<CardBrand>> =
        withContext(defaultDispatcher) {
            cachedGroupedBrands ?: getCardBrands()
                .groupBy { it.group }
                .also { cachedGroupedBrands = it }
        }

    override suspend fun getPopularCardBrands(): List<CardBrand> = withContext(defaultDispatcher) {
        remoteConfig.getConfigOnce(waitForRemote = false).popularCardTypes
            .mapNotNull { raw ->
                val type = CardType.fromRaw(raw)
                if (type == CardType.UNKNOWN) null else brandMap[type]
            }
            .ifEmpty { CardBrandLocalDataSource.POPULAR_CARD_BRANDS }
    }

    override suspend fun getDefaultCardBrand(): CardBrand = withContext(defaultDispatcher) {
        val raw = remoteConfig.getConfigOnce(waitForRemote = false).defaultCardType
        val type = CardType.fromRaw(raw)
        brandMap[type] ?: CardBrandLocalDataSource.DEFAULT_CARD_BRAND
    }

    override fun getCardBrandByType(type: CardType): CardBrand {
        return brandMap[type] ?: CardBrandLocalDataSource.DEFAULT_CARD_BRAND
    }

    override fun observeLinkedCards(): Flow<List<LinkedCard>> {
        return localDataSource.cachedCards.map { list -> list.map { it.toDomain() } }
    }

    override suspend fun isCardAlreadyAddedLocally(cardNumber: String): Boolean {
        return localDataSource.existsCardByNumber(cardNumber)
    }

    override suspend fun fetchLinkedCards(): Result<List<LinkedCard>> = runCatching {
        val remoteCards = remoteDataSource.listLinkedCards()
        localDataSource.saveCards(remoteCards)
        remoteCards.map { it.toDomain() }
    }

    override suspend fun addCard(params: AddCardParams): Result<String> = runCatching {
        val digits = params.cardNumber.filter { it.isDigit() }
        val response = remoteDataSource.addLinkedCard(
            idempotencyKey = UUID.randomUUID().toString(),
            request = AddCardRequestDto(
                cardNumber = digits,
                nameOnCard = params.nameOnCard.trim().uppercase(),
                expiryMmYy = params.expiryMmYy.trim(),
                cvv = params.cvv.filter { it.isDigit() }
            )
        )
        pendingCardNumbers[response.cardId] = digits
        response.cardId
    }

    override suspend fun verifyCardOtp(cardId: String, otpCode: String): Result<LinkedCard> = runCatching {
        val verifiedDto = remoteDataSource.verifyLinkedCardOtp(
            cardId = cardId,
            request = VerifyCardOtpRequestDto(otpCode = otpCode)
        )
        val rawDigits = pendingCardNumbers.remove(cardId)
        localDataSource.upsertCard(verifiedDto, rawCardNumber = rawDigits)
        verifiedDto.toDomain()
    }

    override suspend fun deleteCard(cardId: String): Result<Unit> = runCatching {
        remoteDataSource.deleteLinkedCard(cardId)
        localDataSource.removeCard(cardId)
    }

    private fun CardItemDto.toDomain(): LinkedCard {
        val type = CardType.fromRaw(brand)
        return LinkedCard(
            id = id,
            type = type,
            maskedNumber = maskedNumber,
            nameOnCard = nameOnCard,
            expiryMmYy = expiryMmYy,
            isVerified = isVerified,
            isDefault = isDefault,
            iconRes = CardBrandLocalDataSource.iconFor(type)
        )
    }
}
