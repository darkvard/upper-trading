package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockProfileConstants
import com.upper.trading.core.network.mock.MockProfileData
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import okio.Buffer
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dispatcher that maps User Profile API endpoints (Module 02) to simulated responses.
 */
@Singleton
class ProfileSimulationDispatcher @Inject constructor(
    private val json: Json
) {
    private var email: String = MockProfileConstants.DEFAULT_EMAIL
    private var phoneNumber: String = ""
    private var fullName: String = MockProfileConstants.DEFAULT_FULL_NAME
    private var username: String = MockProfileConstants.DEFAULT_USERNAME
    private var dateOfBirth: String = MockProfileConstants.DEFAULT_DATE_OF_BIRTH
    private var addressLine: String = MockProfileConstants.DEFAULT_ADDRESS_LINE
    private var city: String = MockProfileConstants.DEFAULT_CITY
    private var postcode: String = MockProfileConstants.DEFAULT_POSTCODE
    private var countryCode: String = MockProfileConstants.DEFAULT_COUNTRY_CODE

    fun dispatch(request: Request): SimulationResult? {
        val path = request.url.encodedPath
        val method = request.method

        if (!path.contains("/users/me/profile") && !path.contains("/users/me/address")) {
            return null
        }

        val bodyString = readBody(request)

        return when {
            path.endsWith("/users/me/profile") && method == "GET" -> {
                SimulationResult(200, currentProfileJson())
            }

            path.endsWith("/users/me/profile") && method == "PATCH" -> {
                if (bodyString.contains(MockProfileConstants.TRIGGER_INVALID_EMAIL)) {
                    SimulationResult(400, MockProfileData.ERROR_VALIDATION_JSON)
                } else {
                    applyProfilePatch(bodyString)
                    SimulationResult(200, currentProfileJson())
                }
            }

            path.endsWith("/users/me/address") && method == "PUT" -> {
                applyAddressUpdate(bodyString)
                SimulationResult(200, currentProfileJson())
            }

            else -> null
        }
    }

    private fun applyProfilePatch(bodyString: String) {
        val obj = runCatching { json.parseToJsonElement(bodyString).jsonObject }.getOrNull() ?: return
        obj["email"]?.jsonPrimitive?.contentOrNull?.let { email = it }
        obj["phone_number"]?.jsonPrimitive?.contentOrNull?.let { phoneNumber = it }
        obj["full_name"]?.jsonPrimitive?.contentOrNull?.let { fullName = it }
        obj["username"]?.jsonPrimitive?.contentOrNull?.let { username = it }
        obj["date_of_birth"]?.jsonPrimitive?.contentOrNull?.let { dateOfBirth = it }
    }

    private fun applyAddressUpdate(bodyString: String) {
        val obj = runCatching { json.parseToJsonElement(bodyString).jsonObject }.getOrNull() ?: return
        obj["address_line"]?.jsonPrimitive?.contentOrNull?.let { addressLine = it }
        obj["city"]?.jsonPrimitive?.contentOrNull?.let { city = it }
        obj["postcode"]?.jsonPrimitive?.contentOrNull?.let { postcode = it }
        obj["country_code"]?.jsonPrimitive?.contentOrNull?.let { countryCode = it }
    }

    private fun currentProfileJson(): String = MockProfileData.buildProfileJson(
        email = email,
        phoneNumber = phoneNumber,
        fullName = fullName,
        username = username,
        dateOfBirth = dateOfBirth,
        addressLine = addressLine,
        city = city,
        postcode = postcode,
        countryCode = countryCode
    )

    private fun readBody(request: Request): String = runCatching {
        val buffer = Buffer()
        request.body?.writeTo(buffer)
        buffer.readUtf8()
    }.getOrDefault("")
}
