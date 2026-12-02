package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockKycConstants
import com.upper.trading.core.network.mock.MockKycData
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import okio.Buffer
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dispatcher that maps eKYC Verification API endpoints (Module 04) to simulated responses.
 */
@Singleton
class KycSimulationDispatcher @Inject constructor(
    private val json: Json
) {
    private var overallStatus: String = "UNVERIFIED"
    private var idDocumentStatus: String = "NOT_UPLOADED"
    private var selfieStatus: String = "NOT_UPLOADED"

    fun dispatch(request: Request): SimulationResult? {
        val fullUrl = request.url.toString()
        val path = request.url.encodedPath
        val method = request.method

        if (fullUrl.startsWith(MockKycConstants.MOCK_S3_UPLOAD_BASE_URL) && method == "PUT") {
            return SimulationResult(200, "{}")
        }

        if (!path.contains("/users/me/kyc")) {
            return null
        }

        val bodyString = readBody(request)

        return when {
            path.endsWith("/users/me/kyc/status") && method == "GET" -> {
                SimulationResult(
                    200,
                    MockKycData.buildStatusJson(
                        overallStatus = overallStatus,
                        idDocumentStatus = idDocumentStatus,
                        selfieStatus = selfieStatus
                    )
                )
            }

            path.endsWith("/users/me/kyc/presigned-url") && method == "POST" -> {
                val docType = extractString(bodyString, "document_type") ?: "SELFIE"
                SimulationResult(200, MockKycData.buildPresignedUrlJson(docType))
            }

            path.endsWith("/users/me/kyc/submissions") && method == "POST" -> {
                val idFrontKey = extractString(bodyString, "id_front_key")
                val selfieKey = extractString(bodyString, "selfie_key")
                if (idFrontKey.isNullOrBlank() || selfieKey.isNullOrBlank()) {
                    SimulationResult(400, MockKycData.ERROR_INVALID_KYC_JSON)
                } else {
                    overallStatus = "PROCESSING"
                    idDocumentStatus = "PROCESSING"
                    selfieStatus = "PROCESSING"
                    SimulationResult(202, "")
                }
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
