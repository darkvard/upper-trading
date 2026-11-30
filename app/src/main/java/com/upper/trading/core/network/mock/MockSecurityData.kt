package com.upper.trading.core.network.mock

/**
 * Mock JSON payloads for Module 03 (User Security & Devices) matching OpenAPI 3.0.3 contract.
 */
object MockSecurityData {

    val VERIFY_PASSCODE_SUCCESS_JSON: String = """
    {
        "step_up_token": "${MockSecurityConstants.SAMPLE_STEP_UP_TOKEN}",
        "expires_in": ${MockSecurityConstants.STEP_UP_EXPIRES_IN}
    }
    """.trimIndent()

    val ERROR_INVALID_PASSCODE_JSON: String = """
    {
        "code": "${MockSecurityConstants.CODE_INVALID_PASSCODE}",
        "message": "${MockSecurityConstants.MSG_INVALID_PASSCODE}",
        "trace_id": "trace-security-401"
    }
    """.trimIndent()

    val ACTIVE_DEVICES_JSON: String = """
    [
        {
            "device_id": "android-pixel8-uuid",
            "device_name": "Pixel 8 Pro",
            "ip_address": "113.190.23.11",
            "last_active_at": "2026-11-30T09:30:00Z",
            "is_current": true
        },
        {
            "device_id": "web-chrome-macos-01",
            "device_name": "Chrome on MacBook Pro",
            "ip_address": "14.161.42.88",
            "last_active_at": "2026-11-29T18:15:00Z",
            "is_current": false
        }
    ]
    """.trimIndent()
}
