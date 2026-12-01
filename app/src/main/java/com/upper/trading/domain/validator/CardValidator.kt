package com.upper.trading.domain.validator

import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.CardType
import com.upper.trading.domain.model.ValidationResult
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Domain-level validator and IIN/BIN detector for payment card fields (PAN, Name, Expiry, CVV).
 */
@Singleton
class CardValidator @Inject constructor() {

    /**
     * Detects the most specific [CardType] matching the numeric prefix (IIN/BIN) of [rawInput].
     * Longer/more specific prefixes are evaluated before shorter ones.
     */
    fun detectCardType(rawInput: String): CardType {
        val digits = rawInput.filter { it.isDigit() }
        if (digits.isEmpty()) return CardType.UNKNOWN

        return when {
            digits.hasExactPrefix(HIPERCARD_6_PREFIXES) -> CardType.HIPERCARD
            digits.hasIntRangePrefix(6, 622126..622925) -> CardType.DISCOVER

            digits.hasExactPrefix(ELO_4_PREFIXES) -> CardType.ELO
            digits.hasExactPrefix(DANKORT_4_PREFIXES) -> CardType.DANKORT
            digits.hasExactPrefix(MAESTRO_4_PREFIXES) ||
                digits.hasIntRangePrefix(4, 6761..6763) -> CardType.MAESTRO
            digits.hasIntRangePrefix(4, 6521..6522) ||
                digits.hasIntRangePrefix(4, 5085..5089) -> CardType.RU_PAY
            digits.startsWith("6011") -> CardType.DISCOVER
            digits.hasIntRangePrefix(4, 3528..3589) &&
                !digits.hasExactPrefix(RUPAY_3_PREFIXES) -> CardType.JCB
            digits.hasIntRangePrefix(4, 2221..2720) -> CardType.MASTER_CARD

            digits.hasExactPrefix(ELO_3_PREFIXES) -> CardType.ELO
            digits.hasExactPrefix(RUPAY_3_PREFIXES) -> CardType.RU_PAY
            digits.hasIntRangePrefix(3, 644..649) -> CardType.DISCOVER
            digits.hasIntRangePrefix(3, 300..305) -> CardType.DINERS_CLUB

            digits.hasExactPrefix(AMEX_PREFIXES) -> CardType.AMERICAN_EXPRESS
            digits.hasExactPrefix(DINERS_2_PREFIXES) -> CardType.DINERS_CLUB
            digits.hasIntRangePrefix(2, 51..55) -> CardType.MASTER_CARD
            digits.hasExactPrefix(UNIONPAY_PREFIXES) -> CardType.UNION_PAY
            digits.startsWith("65") -> CardType.DISCOVER
            digits.startsWith("60") -> CardType.RU_PAY

            digits.startsWith("4") -> CardType.VISA
            digits.startsWith("1") -> CardType.UATP
            else -> CardType.UNKNOWN
        }
    }

    /**
     * Checks whether [digits] is compatible with a user-selected [selectedType], supporting co-branded BINs.
     */
    fun isPrefixCompatible(digits: String, selectedType: CardType): Boolean {
        if (digits.isEmpty() || selectedType == CardType.UNKNOWN) return true
        return when (selectedType) {
            CardType.VISA, CardType.V_PAY -> digits.startsWith("4")
            CardType.CARTES_BANCAIRES -> digits.startsWith("4") || digits.startsWith("5")
            CardType.MASTER_CARD -> digits.hasIntRangePrefix(2, 51..55) ||
                (digits.length >= 4 && digits.hasIntRangePrefix(4, 2221..2720)) ||
                (digits.length < 4 && (digits.startsWith("2") || digits.startsWith("5")))
            CardType.AMERICAN_EXPRESS -> (digits.length == 1 && digits == "3") ||
                digits.hasExactPrefix(AMEX_PREFIXES)
            CardType.UATP -> digits.startsWith("1")
            CardType.UNION_PAY -> (digits.length == 1 && (digits == "6" || digits == "8")) ||
                digits.hasExactPrefix(UNIONPAY_PREFIXES)
            CardType.JCB -> (digits.length < 4 && digits.startsWith("3")) ||
                digits.hasIntRangePrefix(4, 3528..3589)
            CardType.RU_PAY -> detectCardType(digits) == CardType.RU_PAY ||
                digits.hasExactPrefix(RUPAY_3_PREFIXES) ||
                (digits.length < 4 && digits.firstOrNull() in listOf('3', '5', '6'))
            CardType.DANKORT -> (digits.length < 4 && digits.firstOrNull() in listOf('4', '5')) ||
                digits.hasExactPrefix(DANKORT_4_PREFIXES)
            else -> {
                val detected = detectCardType(digits)
                detected == CardType.UNKNOWN || detected == selectedType || digits.length < 4
            }
        }
    }

    fun validateCardNumber(
        rawNumber: String,
        cardType: CardType,
        isSubmit: Boolean = false
    ): ValidationResult {
        val digits = rawNumber.filter { it.isDigit() }
        if (digits.isEmpty()) {
            return if (isSubmit) {
                ValidationResult(false, UiText.StringResource(R.string.error_empty_card_number))
            } else {
                ValidationResult(false, null)
            }
        }
        if (!isPrefixCompatible(digits, cardType)) {
            return ValidationResult(
                false,
                UiText.StringResource(R.string.error_card_number_brand_mismatch, cardType.displayName)
            )
        }
        if (digits.length !in cardType.allowedPanLengths) {
            return ValidationResult(false, UiText.StringResource(R.string.error_invalid_card_number_length))
        }
        if (cardType.requiresLuhn && !passesLuhnCheck(digits)) {
            return ValidationResult(false, UiText.StringResource(R.string.error_invalid_card_number_luhn))
        }
        return ValidationResult(true)
    }

    fun validateNameOnCard(rawName: String, isSubmit: Boolean = false): ValidationResult {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) {
            return if (isSubmit) {
                ValidationResult(false, UiText.StringResource(R.string.error_empty_card_name))
            } else {
                ValidationResult(false, null)
            }
        }
        return if (trimmed.length >= 2 && NAME_REGEX.matches(trimmed)) {
            ValidationResult(true)
        } else {
            ValidationResult(false, UiText.StringResource(R.string.error_invalid_card_name))
        }
    }

    fun validateExpiry(rawExp: String, isSubmit: Boolean = false): ValidationResult {
        val digits = rawExp.filter { it.isDigit() }
        if (digits.isEmpty()) {
            return if (isSubmit) {
                ValidationResult(false, UiText.StringResource(R.string.error_empty_card_expiry))
            } else {
                ValidationResult(false, null)
            }
        }
        if (digits.length != 4) {
            return ValidationResult(false, UiText.StringResource(R.string.error_invalid_card_expiry))
        }
        val month = digits.substring(0, 2).toIntOrNull()
        val yearTwoDigits = digits.substring(2, 4).toIntOrNull()
        if (month == null || yearTwoDigits == null || month !in 1..12) {
            return ValidationResult(false, UiText.StringResource(R.string.error_invalid_card_expiry))
        }
        val currentYm = YearMonth.now()
        val centuryBase = (currentYm.year / 100) * 100
        val cardYm = YearMonth.of(centuryBase + yearTwoDigits, month)
        if (cardYm.isBefore(currentYm)) {
            return ValidationResult(false, UiText.StringResource(R.string.error_expired_card))
        }
        return ValidationResult(true)
    }

    fun validateCvv(
        rawCvv: String,
        cardType: CardType,
        isSubmit: Boolean = false
    ): ValidationResult {
        val digits = rawCvv.filter { it.isDigit() }
        if (digits.isEmpty()) {
            if (cardType.isCvvOptional) return ValidationResult(true)
            return if (isSubmit) {
                ValidationResult(false, UiText.StringResource(R.string.error_empty_card_cvv))
            } else {
                ValidationResult(false, null)
            }
        }
        return if (digits.length == cardType.cvvLength) {
            ValidationResult(true)
        } else {
            ValidationResult(
                false,
                UiText.StringResource(R.string.error_invalid_card_cvv, cardType.cvvLength)
            )
        }
    }

    fun formatCardNumber(digits: String, cardType: CardType): String {
        val clean = digits.filter { it.isDigit() }.take(cardType.maxPanLength)
        val grouping = cardType.groupingForLength(clean.length)
        val result = StringBuilder()
        var index = 0
        for (groupSize in grouping) {
            if (index >= clean.length) break
            if (result.isNotEmpty()) result.append(' ')
            val end = (index + groupSize).coerceAtMost(clean.length)
            result.append(clean.substring(index, end))
            index = end
        }
        if (index < clean.length) {
            if (result.isNotEmpty()) result.append(' ')
            result.append(clean.substring(index))
        }
        return result.toString()
    }

    fun formatExpiry(
        digits: String,
        appendTrailingSlashAtTwo: Boolean = true
    ): String {
        val clean = digits.filter { it.isDigit() }.take(4)
        return when {
            clean.length < 2 -> clean
            clean.length == 2 -> if (appendTrailingSlashAtTwo) "$clean/" else clean
            else -> "${clean.substring(0, 2)}/${clean.substring(2)}"
        }
    }

    private fun passesLuhnCheck(digits: String): Boolean {
        var sum = 0
        var alternate = false
        for (i in digits.length - 1 downTo 0) {
            var n = digits[i] - '0'
            if (alternate) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            alternate = !alternate
        }
        return sum % 10 == 0
    }

    private fun String.hasExactPrefix(prefixes: List<String>): Boolean =
        prefixes.any { startsWith(it) }

    private fun String.hasIntRangePrefix(length: Int, range: IntRange): Boolean {
        if (this.length < length) return false
        val value = substring(0, length).toIntOrNull() ?: return false
        return value in range
    }

    private companion object {
        val NAME_REGEX = Regex("^[A-Za-z][A-Za-z\\s.'-]{1,49}$")
        val AMEX_PREFIXES = listOf("34", "37")
        val DINERS_2_PREFIXES = listOf("36", "38", "39")
        val UNIONPAY_PREFIXES = listOf("62", "81")
        val MAESTRO_4_PREFIXES = listOf("5018", "5020", "5038", "5893", "6304", "6759")
        val DANKORT_4_PREFIXES = listOf("5019", "4571")
        val RUPAY_3_PREFIXES = listOf("353", "356")
        val ELO_3_PREFIXES = listOf("509", "650")
        val ELO_4_PREFIXES = listOf(
            "4011", "4312", "4389", "4514", "4576", "5041",
            "5066", "5067", "6277", "6362", "6363", "6516", "6550"
        )
        val HIPERCARD_6_PREFIXES = listOf("606282", "384100", "384140", "384160")
    }
}
