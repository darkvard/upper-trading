package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockAuthConstants
import com.upper.trading.core.network.mock.MockAuthData
import com.upper.trading.data.remote.dto.auth.AuthTokenResponseDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.decodeFromString
import okhttp3.Request
import okio.Buffer
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dispatcher that maps API endpoints to simulated responses based on [MockAuthData].
 * Engine dependency — no 'Mock' prefix as per naming rules.
 */
@Singleton
class AuthSimulationDispatcher @Inject constructor(
    private val json: Json,
    private val profileSimulationDispatcher: ProfileSimulationDispatcher
) {

    fun dispatch(request: Request): SimulationResult? {
        val path = request.url.encodedPath
        val method = request.method

        if (!path.contains("/auth")) return null

        val bodyString = runCatching {
            val buffer = Buffer()
            request.body?.writeTo(buffer)
            buffer.readUtf8()
        }.getOrDefault("")

        return when {
            path.endsWith("/auth/sign-in") && method == "POST" -> {
                if (bodyString.contains(MockAuthConstants.TRIGGER_ERROR_EMAIL) ||
                    bodyString.contains(MockAuthConstants.TRIGGER_ERROR_PASSWORD)
                ) {
                    SimulationResult(401, MockAuthData.ERROR_CREDENTIALS_JSON)
                } else {
                    val (loginType, identifier) = bodyString.readLoginIdentity()
                    authenticatedResponse(
                        statusCode = 200,
                        responseJson = MockAuthData.buildEmailOrPhoneSignInSuccessJson(loginType, identifier)
                    )
                }
            }

            path.endsWith("/auth/sign-up") && method == "POST" -> {
                val (loginType, identifier) = bodyString.readLoginIdentity()
                authenticatedResponse(
                    statusCode = 201,
                    responseJson = MockAuthData.buildEmailOrPhoneSignUpSuccessJson(loginType, identifier)
                )
            }

            path.endsWith("/auth/oauth") && method == "POST" -> {
                authenticatedResponse(200, MockAuthData.OAUTH_SIGN_IN_SUCCESS_JSON)
            }

            path.endsWith("/auth/biometric/challenge") && method == "POST" -> {
                SimulationResult(200, MockAuthData.BIOMETRIC_CHALLENGE_JSON)
            }

            path.endsWith("/auth/biometric/verify") && method == "POST" -> {
                authenticatedResponse(200, MockAuthData.BIOMETRIC_SIGN_IN_SUCCESS_JSON)
            }

            path.endsWith("/auth/otp/send") && method == "POST" -> {
                MockAuthConstants.generateNewOtp()
                SimulationResult(200, """{"message":"OTP dispatched successfully"}""")
            }

            path.endsWith("/auth/otp/verify") && method == "POST" -> {
                val isMatchingOtp = bodyString.contains(MockAuthConstants.currentActiveOtp) ||
                        bodyString.contains(MockAuthConstants.DEV_BYPASS_OTP) ||
                        bodyString.contains(MockAuthConstants.SAMPLE_VALID_OTP)
                val isTriggerError = bodyString.contains(MockAuthConstants.TRIGGER_ERROR_OTP)
                if (isMatchingOtp && !isTriggerError) {
                    SimulationResult(200, MockAuthData.OTP_VERIFY_SUCCESS_JSON)
                } else {
                    SimulationResult(400, MockAuthData.ERROR_OTP_JSON)
                }
            }

            path.endsWith("/auth/password/forgot") && method == "POST" -> {
                SimulationResult(200, """{"message":"Password reset OTP sent"}""")
            }

            path.endsWith("/auth/password/reset") && method == "POST" -> {
                SimulationResult(200, """{"message":"Password updated successfully"}""")
            }

            path.endsWith("/auth/token/refresh") && method == "POST" -> {
                authenticatedResponse(200, MockAuthData.TOKEN_REFRESH_SUCCESS_JSON)
            }

            path.endsWith("/auth/sign-out") && method == "POST" -> {
                SimulationResult(204, "")
            }

            else -> null
        }
    }

    private fun String.readLoginIdentity(): Pair<String?, String?> {
        val request = runCatching { json.parseToJsonElement(this).jsonObject }.getOrNull()
        return request?.get("login_type")?.jsonPrimitive?.contentOrNull to
            request?.get("identifier")?.jsonPrimitive?.contentOrNull
    }

    private fun authenticatedResponse(statusCode: Int, responseJson: String): SimulationResult {
        runCatching { json.decodeFromString<AuthTokenResponseDto>(responseJson).user }
            .getOrNull()
            ?.let(profileSimulationDispatcher::setCurrentProfile)
        return SimulationResult(statusCode, responseJson)
    }
}
