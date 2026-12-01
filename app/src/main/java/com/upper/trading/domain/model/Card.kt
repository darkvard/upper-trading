package com.upper.trading.domain.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.upper.trading.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

enum class CardGroup(
    @param:StringRes val titleRes: Int
) {
    GLOBAL(R.string.card_group_global),
    DEBIT(R.string.card_group_debit),
    REGIONAL(R.string.card_group_regional),
    SPECIALTY(R.string.card_group_specialty),
    UNKNOWN(R.string.card_group_unknown);

    companion object {
        val selectableGroups: List<CardGroup> = listOf(GLOBAL, DEBIT, REGIONAL, SPECIALTY)
    }
}

enum class CardType(
    val group: CardGroup,
    val displayName: String,
    val apiCode: String,
    val allowedPanLengths: Set<Int>,
    val cvvLength: Int,
    val isCvvOptional: Boolean = false,
    val requiresLuhn: Boolean = true,
    val defaultGrouping: List<Int> = listOf(4, 4, 4, 4),
    val placeholderHint: String = "0000 0000 0000 0000",
) {
    VISA(
        group = CardGroup.GLOBAL,
        displayName = "Visa",
        apiCode = "VISA",
        allowedPanLengths = setOf(13, 16, 19),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "4111 1111 1111 1111"
    ),
    MASTER_CARD(
        group = CardGroup.GLOBAL,
        displayName = "Mastercard",
        apiCode = "MASTERCARD",
        allowedPanLengths = setOf(16),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "5500 0000 0000 0004"
    ),
    AMERICAN_EXPRESS(
        group = CardGroup.GLOBAL,
        displayName = "American Express",
        apiCode = "AMERICAN_EXPRESS",
        allowedPanLengths = setOf(15),
        cvvLength = 4,
        requiresLuhn = true,
        defaultGrouping = listOf(4, 6, 5),
        placeholderHint = "3782 822463 10005"
    ),
    DISCOVER(
        group = CardGroup.GLOBAL,
        displayName = "Discover",
        apiCode = "DISCOVER",
        allowedPanLengths = (16..19).toSet(),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "6011 1111 1111 1117"
    ),
    DINERS_CLUB(
        group = CardGroup.GLOBAL,
        displayName = "Diners Club",
        apiCode = "DINERS_CLUB",
        allowedPanLengths = (14..19).toSet(),
        cvvLength = 3,
        requiresLuhn = true,
        defaultGrouping = listOf(4, 6, 4),
        placeholderHint = "3056 930902 5904"
    ),
    JCB(
        group = CardGroup.GLOBAL,
        displayName = "JCB",
        apiCode = "JCB",
        allowedPanLengths = (16..19).toSet(),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "3528 0000 0000 0007"
    ),
    MAESTRO(
        group = CardGroup.DEBIT,
        displayName = "Maestro",
        apiCode = "MAESTRO",
        allowedPanLengths = (12..19).toSet(),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "5018 0000 0000 0009"
    ),
    V_PAY(
        group = CardGroup.DEBIT,
        displayName = "V PAY",
        apiCode = "V_PAY",
        allowedPanLengths = (13..19).toSet(),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "4000 0000 0000 0002"
    ),
    UNION_PAY(
        group = CardGroup.REGIONAL,
        displayName = "UnionPay",
        apiCode = "UNION_PAY",
        allowedPanLengths = (16..19).toSet(),
        cvvLength = 3,
        requiresLuhn = false,
        placeholderHint = "6200 0000 0000 0001"
    ),
    RU_PAY(
        group = CardGroup.REGIONAL,
        displayName = "RuPay",
        apiCode = "RU_PAY",
        allowedPanLengths = setOf(16),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "6521 0000 0000 0007"
    ),
    ELO(
        group = CardGroup.REGIONAL,
        displayName = "Elo",
        apiCode = "ELO",
        allowedPanLengths = setOf(16),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "4011 0000 0000 0009"
    ),
    HIPERCARD(
        group = CardGroup.REGIONAL,
        displayName = "Hipercard",
        apiCode = "HIPERCARD",
        allowedPanLengths = setOf(13, 16, 19),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "6062 8200 0000 0003"
    ),
    CARTES_BANCAIRES(
        group = CardGroup.REGIONAL,
        displayName = "Cartes Bancaires",
        apiCode = "CARTES_BANCAIRES",
        allowedPanLengths = setOf(16),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "4970 0000 0000 0008"
    ),
    DANKORT(
        group = CardGroup.REGIONAL,
        displayName = "Dankort",
        apiCode = "DANKORT",
        allowedPanLengths = setOf(16),
        cvvLength = 3,
        requiresLuhn = true,
        placeholderHint = "5019 0000 0000 0008"
    ),
    UATP(
        group = CardGroup.SPECIALTY,
        displayName = "UATP",
        apiCode = "UATP",
        allowedPanLengths = setOf(15),
        cvvLength = 3,
        isCvvOptional = true,
        requiresLuhn = false,
        defaultGrouping = listOf(4, 5, 6),
        placeholderHint = "1000 00000 000001"
    ),
    UNKNOWN(
        group = CardGroup.UNKNOWN,
        displayName = "Card",
        apiCode = "UNKNOWN",
        allowedPanLengths = (12..19).toSet(),
        cvvLength = 3,
        requiresLuhn = true
    );

    val maxPanLength: Int
        get() = allowedPanLengths.maxOrNull() ?: 19

    fun groupingForLength(length: Int): List<Int> = when (DINERS_CLUB) {
        this if length <= 14 -> listOf(4, 6, 4)
        this -> listOf(4, 4, 4, 4, 3)
        else -> defaultGrouping
    }

    companion object {
        val selectableTypes: List<CardType> = entries.filter { it != UNKNOWN }

        fun fromRaw(raw: String?): CardType {
            val normalized = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull {
                it.name == normalized || it.apiCode == normalized
            } ?: UNKNOWN
        }
    }
}

@Immutable
data class CardBrand(
    val type: CardType = CardType.UNKNOWN,
    val displayName: String = type.displayName,
    val group: CardGroup = type.group,
    @param:DrawableRes val iconRes: Int? = null
)

@Immutable
data class CardPickerData(
    val popularCards: ImmutableList<CardBrand> = persistentListOf(),
    val groupedCards: ImmutableMap<CardGroup, List<CardBrand>> = persistentMapOf()
)

@Immutable
data class CardSelectionData(
    val defaultCard: CardBrand = CardBrand(),
    val pickerData: CardPickerData = CardPickerData()
)

@Immutable
data class LinkedCard(
    val id: String,
    val type: CardType,
    val maskedNumber: String,
    val nameOnCard: String,
    val expiryMmYy: String,
    val isVerified: Boolean,
    val isDefault: Boolean,
    @param:DrawableRes val iconRes: Int? = null
)

data class AddCardParams(
    val cardNumber: String,
    val nameOnCard: String,
    val expiryMmYy: String,
    val cvv: String
)
