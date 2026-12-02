package com.upper.trading.core.network.engine

import com.upper.trading.data.remote.dto.kyc.KycPresignedUrlResponseDto
import com.upper.trading.data.remote.dto.kyc.KycVerificationStatusResponseDto
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class KycSimulationDispatcherTest {

    private lateinit var json: Json
    private lateinit var dispatcher: KycSimulationDispatcher

    @Before
    fun setUp() {
        json = Json { ignoreUnknownKeys = true; isLenient = true }
        dispatcher = KycSimulationDispatcher(json)
    }

    @Test
    fun `dispatch GET kyc status returns 200 and decodes KycVerificationStatusResponseDto`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/kyc/status")
            .get()
            .build()

        val result = dispatcher.dispatch(request)

        assertEquals(200, result!!.statusCode)
        val dto = json.decodeFromString<KycVerificationStatusResponseDto>(result.jsonBody)
        assertEquals("UNVERIFIED", dto.overallStatus)
        assertEquals("COMPLETED", dto.steps.phoneVerified)
    }

    @Test
    fun `dispatch POST presigned url returns 200 with upload_url and file_key`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/kyc/presigned-url")
            .post("""{"document_type":"SELFIE","content_type":"image/jpeg"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertEquals(200, result!!.statusCode)
        val dto = json.decodeFromString<KycPresignedUrlResponseDto>(result.jsonBody)
        assertTrue(dto.fileKey.contains("selfie"))
        assertTrue(dto.uploadUrl.startsWith("https://"))
    }

    @Test
    fun `dispatch POST submissions returns 202 and moves status to PROCESSING`() {
        val submitRequest = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/kyc/submissions")
            .post("""{"id_document_type":"NATIONAL_ID","id_front_key":"front.jpg","selfie_key":"selfie.jpg"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val submitResult = dispatcher.dispatch(submitRequest)
        assertEquals(202, submitResult!!.statusCode)

        val statusResult = dispatcher.dispatch(
            Request.Builder().url("http://localhost:8080/api/v1/users/me/kyc/status").get().build()
        )
        val dto = json.decodeFromString<KycVerificationStatusResponseDto>(statusResult!!.jsonBody)
        assertEquals("PROCESSING", dto.overallStatus)
    }

    @Test
    fun `dispatch PUT mock S3 presigned upload URL returns 200`() {
        val uploadRequest = Request.Builder()
            .url("https://s3.mock.uppertrading.dev/kyc-uploads/kyc/mock-user/selfie-1.jpg?signature=mock_sig")
            .put(byteArrayOf(1, 2, 3).toRequestBody("image/jpeg".toMediaType()))
            .build()

        val result = dispatcher.dispatch(uploadRequest)
        assertEquals(200, result!!.statusCode)
    }
}
