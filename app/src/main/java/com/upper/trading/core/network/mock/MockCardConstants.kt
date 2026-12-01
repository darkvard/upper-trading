package com.upper.trading.core.network.mock

/**
 * Constants used exclusively for Payment Methods (Cards) mock payloads,
 * manual QA test cards for all supported brands, and error triggers.
 */
object MockCardConstants {
    const val DEFAULT_CARD_ID = "8b9f1d2e-4c3a-4b5e-9a1f-123456789034"
    const val DEFAULT_BRAND = "MASTERCARD"
    const val DEFAULT_MASKED_NUMBER = "**** **** **** **34"
    const val DEFAULT_NAME_ON_CARD = "ROBERT ROBSON"
    const val DEFAULT_EXPIRY = "08/28"

    // =========================================================================
    // COMMON TEST FORM VALUES & VALID EXPIRY RANGE (Manual QA)
    // =========================================================================
    const val TEST_NAME_ON_CARD = "ROBERT ROBSON"

    /**
     * Valid MM/YY rule (applies to ALL card types):
     * - Month: 01..12
     * - Year: >= current month/year (up to 12/99; typically 3–5 years forward, e.g. 12/26 .. 12/31)
     */
    const val TEST_EXPIRY_MIN_VALID = "12/26"
    const val TEST_EXPIRY_MM_YY = "08/30"
    const val TEST_EXPIRY_MAX_TYPICAL = "12/31"

    const val TEST_CVV_3_DIGITS = "123"
    const val TEST_CVV_4_DIGITS = "1234"
    const val TEST_OTP_BYPASS = MockAuthConstants.DEV_BYPASS_OTP

    // =========================================================================
    // VALID TEST CARDS BY GROUP & BRAND (Passes BIN Detection + Length + Luhn)
    // =========================================================================

    // --- GLOBAL ---
    /** Visa (16 digits, BIN 4, CVV 3, format 4-4-4-4) */
    const val TEST_VISA_16 = "4111111111111111"

    /** Visa (13 digits, BIN 4, CVV 3) */
    const val TEST_VISA_13 = "4111111111119"

    /** Mastercard (16 digits, BIN 51-55, CVV 3, format 4-4-4-4) */
    const val TEST_MASTERCARD_55 = "5500000000000004"

    /** Mastercard (16 digits, BIN 2221-2720, CVV 3, format 4-4-4-4) */
    const val TEST_MASTERCARD_2221 = "2221000000000009"

    /** American Express (15 digits, BIN 34/37, CVV 4, format 4-6-5) */
    const val TEST_AMEX = "378282246310005"

    /** Discover (16 digits, BIN 6011/65/644-649/622126-622925, CVV 3, format 4-4-4-4) */
    const val TEST_DISCOVER = "6011111111111117"

    /** Diners Club (14 digits, BIN 300-305/36/38-39, CVV 3, format 4-6-4) */
    const val TEST_DINERS_CLUB = "30569309025904"

    /** JCB (16 digits, BIN 3528-3589, CVV 3, format 4-4-4-4) */
    const val TEST_JCB = "3528000000000007"

    // --- DEBIT ---
    /** Maestro (16 digits, BIN 5018/5020/5038/5893/6304/6759/6761-6763, CVV 3, format 4-4-4-4) */
    const val TEST_MAESTRO = "5018000000000009"

    /** V PAY (16 digits, BIN 4 European Visa Debit — select V PAY in BottomSheet, CVV 3) */
    const val TEST_V_PAY = "4000000000000002"

    // --- REGIONAL ---
    /** UnionPay (16 digits, BIN 62/81, CVV 3, non-Luhn) */
    const val TEST_UNIONPAY = "6200000000000001"

    /** RuPay (16 digits, BIN 60/6521-6522/5085-5089/353/356, CVV 3) */
    const val TEST_RUPAY = "6521000000000007"

    /** Elo (16 digits, BIN 4011/4312/..., CVV 3) */
    const val TEST_ELO = "4011000000000009"

    /** Hipercard (16 digits, BIN 606282/384100/384140/384160, CVV 3) */
    const val TEST_HIPERCARD = "6062820000000003"

    /** Cartes Bancaires (16 digits, BIN 4/5 French co-brand — select Cartes Bancaires in BottomSheet, CVV 3) */
    const val TEST_CARTES_BANCAIRES = "4970000000000008"

    /** Dankort (16 digits, BIN 5019/4571, CVV 3) */
    const val TEST_DANKORT = "5019000000000008"

    // --- SPECIALTY ---
    /** UATP (15 digits, BIN 1, CVV 3 or optional, format 4-5-6, non-Luhn) */
    const val TEST_UATP = "100000000000001"

    // =========================================================================
    // INVALID & ERROR TRIGGER TEST CASES (Manual QA)
    // =========================================================================
    /** Fails Luhn check for Visa */
    const val TEST_INVALID_LUHN_VISA = "4111111111111112"

    /** Invalid Visa length (14 digits instead of 13/16/19) */
    const val TEST_INVALID_LENGTH_VISA = "41111111111112"

    /** Expired date trigger */
    const val TEST_EXPIRED_MM_YY = "01/20"

    /**
     * Server-side error triggers (all card-number triggers pass client BIN/Length/Luhn validation
     * so they reach the mock API and return real OpenAPI ErrorResponse payloads):
     * - 400 CARD_DECLINED: number = 4000000000000044 OR name contains "DECLINE"
     * - 409 CARD_ALREADY_EXISTS: number = 4242424242424242 OR duplicate verified card
     * - 500 INTERNAL_SERVER_ERROR: number = 4000000000000010 OR name contains "ERROR500"
     * - 503 SERVICE_UNAVAILABLE: number = 4000000000000028 OR name contains "ERROR503"
     * - Delete error (500/503): delete a card whose name contains "FAILDELETE"
     */
    const val TRIGGER_DECLINED_CARD_NUMBER = "4000000000000044"
    const val TRIGGER_DUPLICATE_CARD_NUMBER = "4242424242424242"
    const val TRIGGER_ERROR_500_CARD_NUMBER = "4000000000000010"
    const val TRIGGER_ERROR_503_CARD_NUMBER = "4000000000000028"

    const val TRIGGER_NAME_DECLINE = "DECLINE"
    const val TRIGGER_NAME_ERROR_500 = "ERROR500"
    const val TRIGGER_NAME_ERROR_503 = "ERROR503"
    const val TRIGGER_NAME_FAIL_DELETE = "FAILDELETE"

    const val CODE_CARD_DECLINED = "CARD_DECLINED"
    const val MSG_CARD_DECLINED = "Your card was declined by the issuing bank."

    const val CODE_CARD_ALREADY_EXISTS = "CARD_ALREADY_EXISTS"
    const val MSG_CARD_ALREADY_EXISTS = "This card is already linked to your account."

    const val CODE_CARD_NOT_FOUND = "CARD_NOT_FOUND"
    const val MSG_CARD_NOT_FOUND = "Linked card not found."

    const val CODE_INTERNAL_ERROR = "INTERNAL_SERVER_ERROR"
    const val MSG_INTERNAL_ERROR = "Unexpected server error. Please try again later."

    const val CODE_SERVICE_UNAVAILABLE = "SERVICE_UNAVAILABLE"
    const val MSG_SERVICE_UNAVAILABLE = "Payment service is temporarily unavailable. Please try again."
}
