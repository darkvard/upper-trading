package com.upper.trading.domain.validator

import com.upper.trading.R
import com.upper.trading.core.utils.UiText
import com.upper.trading.domain.model.ValidationResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Domain-level validator for account personal profile fields (Full Name, Username).
 */
@Singleton
class AccountProfileValidator @Inject constructor() {

    fun validateFullName(fullName: String): ValidationResult {
        val isValid = fullName.trim().length >= MIN_FULL_NAME_LENGTH
        val error = if (fullName.isNotEmpty() && !isValid) {
            UiText.StringResource(R.string.error_invalid_full_name)
        } else {
            null
        }
        return ValidationResult(successful = isValid, errorMessage = error)
    }

    fun validateUsername(username: String): ValidationResult {
        val isValid = USERNAME_REGEX.matches(normalizeUsername(username))
        val error = if (username.isNotEmpty() && !isValid) {
            UiText.StringResource(R.string.error_invalid_username)
        } else {
            null
        }
        return ValidationResult(successful = isValid, errorMessage = error)
    }

    fun normalizeUsername(username: String): String =
        username.trim().removePrefix("@")

    fun formatUsernameHandle(username: String): String =
        "@${normalizeUsername(username)}"

    private companion object {
        const val MIN_FULL_NAME_LENGTH = 2
        val USERNAME_REGEX = Regex("^[A-Za-z0-9._]{3,30}$")
    }
}
