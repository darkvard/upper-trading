package com.upper.trading.domain.validator

import com.upper.trading.core.network.mock.MockCardConstants
import com.upper.trading.domain.model.CardType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CardValidatorTest {

    private lateinit var validator: CardValidator

    @Before
    fun setUp() {
        validator = CardValidator()
    }

    @Test
    fun `detectCardType identifies all major and regional BIN prefixes accurately`() {
        assertEquals(CardType.VISA, validator.detectCardType("4111"))
        assertEquals(CardType.MASTER_CARD, validator.detectCardType("5412"))
        assertEquals(CardType.MASTER_CARD, validator.detectCardType("2221"))
        assertEquals(CardType.AMERICAN_EXPRESS, validator.detectCardType("3714"))
        assertEquals(CardType.DISCOVER, validator.detectCardType("6011"))
        assertEquals(CardType.DISCOVER, validator.detectCardType("622126"))
        assertEquals(CardType.DINERS_CLUB, validator.detectCardType("3005"))
        assertEquals(CardType.JCB, validator.detectCardType("3528"))
        assertEquals(CardType.MAESTRO, validator.detectCardType("5018"))
        assertEquals(CardType.MAESTRO, validator.detectCardType("6761"))
        assertEquals(CardType.UNION_PAY, validator.detectCardType("6212"))
        assertEquals(CardType.RU_PAY, validator.detectCardType("6521"))
        assertEquals(CardType.RU_PAY, validator.detectCardType("3531"))
        assertEquals(CardType.ELO, validator.detectCardType("4011"))
        assertEquals(CardType.HIPERCARD, validator.detectCardType("606282"))
        assertEquals(CardType.DANKORT, validator.detectCardType("5019"))
        assertEquals(CardType.UATP, validator.detectCardType("1001"))
    }

    @Test
    fun `visa validates only 13, 16, or 19 digits and passes Luhn`() {
        // 16-digit valid Visa
        assertTrue(validator.validateCardNumber("4111111111111111", CardType.VISA).successful)
        // 14-digit Visa is invalid according to spec
        assertFalse(validator.validateCardNumber("41111111111112", CardType.VISA).successful)
        // 16-digit fails Luhn
        assertFalse(validator.validateCardNumber("4111111111111112", CardType.VISA).successful)
    }

    @Test
    fun `amex requires 15 digits, 4-6-5 formatting, and 4 digit CVV`() {
        assertTrue(validator.validateCardNumber("378282246310005", CardType.AMERICAN_EXPRESS).successful)
        assertEquals("3782 822463 10005", validator.formatCardNumber("378282246310005", CardType.AMERICAN_EXPRESS))
        assertFalse(validator.validateCvv("123", CardType.AMERICAN_EXPRESS).successful)
        assertTrue(validator.validateCvv("1234", CardType.AMERICAN_EXPRESS).successful)
    }

    @Test
    fun `unionpay and uatp skip luhn and uatp allows optional cvv`() {
        // UnionPay 16 digits not passing Luhn still valid when requiresLuhn=false
        assertTrue(validator.validateCardNumber("6200000000000001", CardType.UNION_PAY).successful)
        // UATP 15 digits & optional CVV
        assertTrue(validator.validateCardNumber("100000000000001", CardType.UATP).successful)
        assertTrue(validator.validateCvv("", CardType.UATP).successful)
        assertEquals("1000 00000 000001", validator.formatCardNumber("100000000000001", CardType.UATP))
    }

    @Test
    fun `expiry validation rejects past dates and invalid months`() {
        assertFalse(validator.validateExpiry("13/28").successful)
        assertFalse(validator.validateExpiry("01/20").successful)
        assertTrue(validator.validateExpiry("12/30").successful)
    }

    @Test
    fun `all MockCardConstants test cards pass CardValidator for their target brand`() {
        val validCases = listOf(
            MockCardConstants.TEST_VISA_16 to CardType.VISA,
            MockCardConstants.TEST_VISA_13 to CardType.VISA,
            MockCardConstants.TEST_MASTERCARD_55 to CardType.MASTER_CARD,
            MockCardConstants.TEST_MASTERCARD_2221 to CardType.MASTER_CARD,
            MockCardConstants.TEST_AMEX to CardType.AMERICAN_EXPRESS,
            MockCardConstants.TEST_DISCOVER to CardType.DISCOVER,
            MockCardConstants.TEST_DINERS_CLUB to CardType.DINERS_CLUB,
            MockCardConstants.TEST_JCB to CardType.JCB,
            MockCardConstants.TEST_MAESTRO to CardType.MAESTRO,
            MockCardConstants.TEST_V_PAY to CardType.V_PAY,
            MockCardConstants.TEST_UNIONPAY to CardType.UNION_PAY,
            MockCardConstants.TEST_RUPAY to CardType.RU_PAY,
            MockCardConstants.TEST_ELO to CardType.ELO,
            MockCardConstants.TEST_HIPERCARD to CardType.HIPERCARD,
            MockCardConstants.TEST_CARTES_BANCAIRES to CardType.CARTES_BANCAIRES,
            MockCardConstants.TEST_DANKORT to CardType.DANKORT,
            MockCardConstants.TEST_UATP to CardType.UATP,
        )

        validCases.forEach { (number, type) ->
            val result = validator.validateCardNumber(number, type, isSubmit = true)
            assertTrue("Expected $type ($number) to be valid", result.successful)
        }

        assertFalse(
            validator.validateCardNumber(MockCardConstants.TEST_INVALID_LUHN_VISA, CardType.VISA, isSubmit = true).successful
        )
        assertFalse(
            validator.validateCardNumber(MockCardConstants.TEST_INVALID_LENGTH_VISA, CardType.VISA, isSubmit = true).successful
        )
        assertFalse(validator.validateExpiry(MockCardConstants.TEST_EXPIRED_MM_YY, isSubmit = true).successful)

        // Server-side mock error trigger numbers must pass client validation so they reach mock API
        val serverTriggerCards = listOf(
            MockCardConstants.TRIGGER_DECLINED_CARD_NUMBER,
            MockCardConstants.TRIGGER_DUPLICATE_CARD_NUMBER,
            MockCardConstants.TRIGGER_ERROR_500_CARD_NUMBER,
            MockCardConstants.TRIGGER_ERROR_503_CARD_NUMBER
        )
        serverTriggerCards.forEach { number ->
            assertTrue(
                "Expected server trigger card $number to pass client validation",
                validator.validateCardNumber(number, CardType.VISA, isSubmit = true).successful
            )
        }
    }

    @Test
    fun `every selectable CardType placeholderHint is valid for its CardType`() {
        CardType.selectableTypes.forEach { type ->
            val result = validator.validateCardNumber(type.placeholderHint, type, isSubmit = true)
            assertTrue("Expected placeholderHint '${type.placeholderHint}' for $type to be valid", result.successful)
        }
    }
}
