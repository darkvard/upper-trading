package com.upper.trading.core.network.mock

/**
 * Constants used exclusively for User Profile mock responses and validation error triggers.
 */
object MockProfileConstants {
    const val DEFAULT_USER_ID = "550e8400-e29b-41d4-a716-446655440000"
    const val DEFAULT_EMAIL = "robert.robson@gmail.com"
    const val DEFAULT_PHONE_NUMBER = "+88886709902"
    const val DEFAULT_FULL_NAME = "Robert Robson"
    const val DEFAULT_USERNAME = "@robertrobson"
    const val DEFAULT_AVATAR_URL = "https://cdn.trading-superapp.dev/avatars/u1.jpg"
    const val DEFAULT_DATE_OF_BIRTH = "2000-05-15"
    const val DEFAULT_CREATED_AT = "2026-11-01T08:00:00Z"

    const val DEFAULT_ADDRESS_LINE = "123 Rue de Rivoli"
    const val DEFAULT_CITY = "Paris"
    const val DEFAULT_POSTCODE = "75001"
    const val DEFAULT_COUNTRY_CODE = "FR"

    const val TRIGGER_INVALID_EMAIL = "invalid@error"
    const val CODE_VALIDATION_ERROR = "VALIDATION_ERROR"
    const val MSG_VALIDATION_ERROR = "Invalid profile input data."
}
