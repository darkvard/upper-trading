package com.upper.trading.core.network.mock

/**
 * Constants used exclusively for Module 03 (User Security & Devices) mock responses.
 */
object MockSecurityConstants {
    const val DEFAULT_PASSCODE = "5871"
    const val TRIGGER_ERROR_PASSCODE = "0000"
    const val SAMPLE_STEP_UP_TOKEN = "stp_mock_token_300s"
    const val STEP_UP_EXPIRES_IN = 300

    const val CODE_INVALID_PASSCODE = "INVALID_PASSCODE"
    const val MSG_INVALID_PASSCODE = "The 4-digit passcode entered is incorrect."
}
