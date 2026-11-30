package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockSecurityConstants
import com.upper.trading.core.network.mock.MockSecurityData
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import okio.Buffer
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dispatcher that maps User Security & Devices API endpoints (Module 03) to simulated responses.
 */
@Singleton
class SecuritySimulationDispatcher @Inject constructor(
    private val json: Json
) {
    private var activePasscode: String = MockSecurityConstants.DEFAULT_PASSCODE

    fun dispatch(request: Request): SimulationResult? {
        val path = request.url.encodedPath
        val method = request.method

        if (!path.contains("/users/me/security") && !path.contains("/users/me/devices")) {
            return null
        }

        val bodyString = readBody(request)

        return when {
            path.endsWith("/users/me/security/passcode") && method == "POST" -> {
                extractString(bodyString, "passcode")?.let { activePasscode = it }
                SimulationResult(201, "")
            }

            path.endsWith("/users/me/security/passcode") && method == "PUT" -> {
                val oldPasscode = extractString(bodyString, "old_passcode")
                val newPasscode = extractString(bodyString, "new_passcode")
                if (oldPasscode == MockSecurityConstants.TRIGGER_ERROR_PASSCODE ||
                    (oldPasscode != null && oldPasscode != activePasscode)
                ) {
                    SimulationResult(401, MockSecurityData.ERROR_INVALID_PASSCODE_JSON)
                } else {
                    if (newPasscode != null) activePasscode = newPasscode
                    SimulationResult(200, "")
                }
            }

            path.endsWith("/users/me/security/passcode/verify") && method == "POST" -> {
                val passcode = extractString(bodyString, "passcode")
                if (passcode == MockSecurityConstants.TRIGGER_ERROR_PASSCODE ||
                    (passcode != null && passcode != activePasscode)
                ) {
                    SimulationResult(401, MockSecurityData.ERROR_INVALID_PASSCODE_JSON)
                } else {
                    SimulationResult(200, MockSecurityData.VERIFY_PASSCODE_SUCCESS_JSON)
                }
            }

            path.endsWith("/users/me/security/biometric-key") && method == "POST" -> {
                val passcode = extractString(bodyString, "passcode")
                if (passcode == MockSecurityConstants.TRIGGER_ERROR_PASSCODE ||
                    (passcode != null && passcode != activePasscode)
                ) {
                    SimulationResult(401, MockSecurityData.ERROR_INVALID_PASSCODE_JSON)
                } else {
                    SimulationResult(201, "")
                }
            }

            path.endsWith("/users/me/devices") && method == "GET" -> {
                SimulationResult(200, MockSecurityData.ACTIVE_DEVICES_JSON)
            }

            else -> null
        }
    }

    private fun extractString(bodyString: String, key: String): String? {
        val obj = runCatching { json.parseToJsonElement(bodyString).jsonObject }.getOrNull() ?: return null
        return obj[key]?.jsonPrimitive?.contentOrNull
    }

    private fun readBody(request: Request): String = runCatching {
        val buffer = Buffer()
        request.body?.writeTo(buffer)
        buffer.readUtf8()
    }.getOrDefault("")
}
