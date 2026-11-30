package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockSecurityConstants
import com.upper.trading.data.remote.dto.security.ActiveDeviceDto
import com.upper.trading.data.remote.dto.security.PasscodeVerifyResponseDto
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SecuritySimulationDispatcherTest {

    private lateinit var json: Json
    private lateinit var dispatcher: SecuritySimulationDispatcher

    @Before
    fun setUp() {
        json = Json { ignoreUnknownKeys = true; isLenient = true }
        dispatcher = SecuritySimulationDispatcher(json)
    }

    @Test
    fun `dispatch POST passcode returns 201 and allows verification`() {
        val createReq = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/security/passcode")
            .post("""{"passcode":"9042"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val createRes = dispatcher.dispatch(createReq)
        assertEquals(201, createRes!!.statusCode)

        val verifyReq = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/security/passcode/verify")
            .post("""{"passcode":"9042"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val verifyRes = dispatcher.dispatch(verifyReq)
        assertEquals(200, verifyRes!!.statusCode)
        val dto = json.decodeFromString<PasscodeVerifyResponseDto>(verifyRes.jsonBody)
        assertEquals(MockSecurityConstants.SAMPLE_STEP_UP_TOKEN, dto.stepUpToken)
    }

    @Test
    fun `dispatch verify passcode with trigger error returns 401`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/security/passcode/verify")
            .post("""{"passcode":"${MockSecurityConstants.TRIGGER_ERROR_PASSCODE}"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertEquals(401, result!!.statusCode)
        assertTrue(result.jsonBody.contains(MockSecurityConstants.CODE_INVALID_PASSCODE))
    }

    @Test
    fun `dispatch GET devices returns 200 and decodes device list`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/devices")
            .get()
            .build()

        val result = dispatcher.dispatch(request)

        assertNotNull(result)
        assertEquals(200, result!!.statusCode)
        val devices = json.decodeFromString<List<ActiveDeviceDto>>(result.jsonBody)
        assertTrue(devices.isNotEmpty())
        assertTrue(devices.any { it.isCurrent })
    }
}
