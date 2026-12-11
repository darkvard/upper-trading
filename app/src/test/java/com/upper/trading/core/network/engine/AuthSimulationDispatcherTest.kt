package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockAuthConstants
import com.upper.trading.di.NetworkModule
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthSimulationDispatcherTest {

    private lateinit var json: kotlinx.serialization.json.Json
    private lateinit var dispatcher: AuthSimulationDispatcher
    private lateinit var profileSimulationDispatcher: ProfileSimulationDispatcher

    @Before
    fun setUp() {
        json = NetworkModule.provideNetworkJson()
        profileSimulationDispatcher = ProfileSimulationDispatcher(json)
        dispatcher = AuthSimulationDispatcher(json, profileSimulationDispatcher)
    }

    @Test
    fun `dispatch signIn with valid credentials returns 200 and tokens`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/auth/sign-in")
            .post("""{"login_type":"EMAIL","identifier":"valid@example.com","password":"ValidPass123"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertNotNull(result)
        assertEquals(200, result!!.statusCode)
        assertTrue(result.jsonBody.contains(MockAuthConstants.SAMPLE_ACCESS_TOKEN))
        assertTrue(result.jsonBody.contains(MockAuthConstants.SAMPLE_REFRESH_TOKEN))
        assertTrue(result.jsonBody.contains("\"email\": \"valid@example.com\""))
        assertTrue(result.jsonBody.contains("\"phone_number\": \"\""))
    }

    @Test
    fun `phone signIn response contains the registered phone profile`() {
        val phone = "+84912345678"
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/auth/sign-in")
            .post("""{"login_type":"PHONE","identifier":"$phone","password":"ValidPass123"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertNotNull(result)
        assertEquals(200, result!!.statusCode)
        assertTrue(result.jsonBody.contains("\"email\": \"\""))
        assertTrue(result.jsonBody.contains("\"phone_number\": \"$phone\""))
    }

    @Test
    fun `dispatch signIn with trigger error email returns 401 INVALID_CREDENTIALS`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/auth/sign-in")
            .post("""{"identifier":"${MockAuthConstants.TRIGGER_ERROR_EMAIL}","password":"ValidPass123"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertNotNull(result)
        assertEquals(401, result!!.statusCode)
        assertTrue(result.jsonBody.contains(MockAuthConstants.CODE_INVALID_CREDENTIALS))
    }

    @Test
    fun `phone signUp response contains the registered phone profile`() {
        val phone = "+84912345678"
        val result = dispatcher.dispatch(signUpRequest("PHONE", phone))

        assertNotNull(result)
        assertEquals(201, result!!.statusCode)
        assertTrue(result.jsonBody.contains(MockAuthConstants.SAMPLE_PENDING_ACCESS_TOKEN))
        assertTrue(result.jsonBody.contains("\"email\": \"\""))
        assertTrue(result.jsonBody.contains("\"phone_number\": \"$phone\""))

        val profile = profileSimulationDispatcher.dispatch(profileRequest())
        assertTrue(profile!!.jsonBody.contains("\"email\": \"\""))
        assertTrue(profile.jsonBody.contains("\"phone_number\": \"$phone\""))
    }

    @Test
    fun `email signUp response contains the registered email profile`() {
        val email = "newuser@example.com"
        val result = dispatcher.dispatch(signUpRequest("EMAIL", email))

        assertNotNull(result)
        assertTrue(result!!.jsonBody.contains("\"email\": \"$email\""))
        assertTrue(result.jsonBody.contains("\"phone_number\": \"\""))

        val profile = profileSimulationDispatcher.dispatch(profileRequest())
        assertTrue(profile!!.jsonBody.contains("\"email\": \"$email\""))
        assertTrue(profile.jsonBody.contains("\"phone_number\": \"\""))
    }

    @Test
    fun `dispatch verifyOtp with trigger error code returns 400 INVALID_OTP`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/auth/otp/verify")
            .post("""{"otp_code":"${MockAuthConstants.TRIGGER_ERROR_OTP}"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertNotNull(result)
        assertEquals(400, result!!.statusCode)
        assertTrue(result.jsonBody.contains(MockAuthConstants.CODE_INVALID_OTP))
    }

    @Test
    fun `dispatch verifyOtp with valid code returns 200 and action_token`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/auth/otp/verify")
            .post("""{"otp_code":"${MockAuthConstants.SAMPLE_VALID_OTP}"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertNotNull(result)
        assertEquals(200, result!!.statusCode)
        assertTrue(result.jsonBody.contains(MockAuthConstants.SAMPLE_ACTION_TOKEN))
    }

    private fun signUpRequest(loginType: String, identifier: String) = Request.Builder()
        .url("http://localhost:8080/api/v1/auth/sign-up")
        .post(
            """{"login_type":"$loginType","identifier":"$identifier","password":"NewPassword123"}"""
                .toRequestBody("application/json".toMediaType())
        )
        .build()

    private fun profileRequest() = Request.Builder()
        .url("http://localhost:8080/api/v1/users/me/profile")
        .get()
        .build()

}
