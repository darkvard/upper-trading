package com.upper.trading.data.local.datasource

import com.upper.trading.R
import com.upper.trading.domain.model.CardBrand
import com.upper.trading.domain.model.CardType

/**
 * Local provider for card brand display metadata, icons, and fallback popular list.
 */
object CardBrandLocalDataSource {

    val CARD_ICONS: Map<CardType, Int> = mapOf(
        CardType.VISA to R.drawable.img_card_global_visa,
        CardType.MASTER_CARD to R.drawable.img_card_global_mastercard,
        CardType.AMERICAN_EXPRESS to R.drawable.img_card_global_american_express,
        CardType.DISCOVER to R.drawable.img_card_global_discover,
        CardType.DINERS_CLUB to R.drawable.img_card_global_diners,
        CardType.JCB to R.drawable.img_card_global_jcb,
        CardType.MAESTRO to R.drawable.img_card_debit_maestro,
        CardType.V_PAY to R.drawable.img_card_debit_vpay,
        CardType.UNION_PAY to R.drawable.img_card_regional_unionpay,
        CardType.RU_PAY to R.drawable.img_card_regional_rupay,
        CardType.ELO to R.drawable.img_card_regional_elo,
        CardType.HIPERCARD to R.drawable.img_card_regional_hipercard,
        CardType.CARTES_BANCAIRES to R.drawable.img_card_regional_cartes_bancaires,
        CardType.DANKORT to R.drawable.img_card_regional_dankort,
        CardType.UATP to R.drawable.img_card_specialty_uatp
    )

    val CARD_BRANDS: List<CardBrand> = CardType.selectableTypes.map { type ->
        CardBrand(
            type = type,
            displayName = type.displayName,
            group = type.group,
            iconRes = CARD_ICONS[type]
        )
    }

    val POPULAR_CARD_TYPES: List<CardType> = listOf(
        CardType.VISA,
        CardType.MASTER_CARD,
        CardType.AMERICAN_EXPRESS,
        CardType.JCB,
        CardType.UNION_PAY
    )

    val POPULAR_CARD_BRANDS: List<CardBrand> = POPULAR_CARD_TYPES.mapNotNull { type ->
        CARD_BRANDS.firstOrNull { it.type == type }
    }

    val DEFAULT_CARD_BRAND: CardBrand = CardBrand(
        type = CardType.UNKNOWN,
        displayName = CardType.UNKNOWN.displayName,
        group = CardType.UNKNOWN.group,
        iconRes = null
    )

    fun iconFor(type: CardType): Int? = CARD_ICONS[type]
}
