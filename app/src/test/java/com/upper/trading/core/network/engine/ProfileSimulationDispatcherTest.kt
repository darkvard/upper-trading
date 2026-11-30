package com.upper.trading.core.network.engine

import com.upper.trading.core.network.mock.MockProfileConstants
import com.upper.trading.data.remote.dto.profile.UserProfileResponseDto
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProfileSimulationDispatcherTest {

    private lateinit var json: Json
    private lateinit var dispatcher: ProfileSimulationDispatcher

    @Before
    fun setUp() {
        json = Json { ignoreUnknownKeys = true; isLenient = true }
        dispatcher = ProfileSimulationDispatcher(json)
    }

    @Test
    fun `dispatch GET profile returns 200 and decodes UserProfileResponseDto`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/profile")
            .get()
            .build()

        val result = dispatcher.dispatch(request)

        assertNotNull(result)
        assertEquals(200, result!!.statusCode)
        val dto = json.decodeFromString<UserProfileResponseDto>(result.jsonBody)
        assertEquals(MockProfileConstants.DEFAULT_FULL_NAME, dto.fullName)
        assertEquals(MockProfileConstants.DEFAULT_COUNTRY_CODE, dto.address?.countryCode)
    }

    @Test
    fun `dispatch PATCH profile updates state for subsequent GET`() {
        val patchRequest = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/profile")
            .patch("""{"full_name":"Alice Nguyen","username":"@alicenguyen"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val patchResult = dispatcher.dispatch(patchRequest)
        assertEquals(200, patchResult!!.statusCode)

        val getResult = dispatcher.dispatch(
            Request.Builder().url("http://localhost:8080/api/v1/users/me/profile").get().build()
        )
        val dto = json.decodeFromString<UserProfileResponseDto>(getResult!!.jsonBody)
        assertEquals("Alice Nguyen", dto.fullName)
        assertEquals("@alicenguyen", dto.username)
    }

    @Test
    fun `dispatch PATCH profile with trigger invalid email returns 400`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/profile")
            .patch("""{"email":"${MockProfileConstants.TRIGGER_INVALID_EMAIL}"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertEquals(400, result!!.statusCode)
        assertTrue(result.jsonBody.contains(MockProfileConstants.CODE_VALIDATION_ERROR))
    }

    @Test
    fun `dispatch PUT address updates residential address`() {
        val request = Request.Builder()
            .url("http://localhost:8080/api/v1/users/me/address")
            .put("""{"address_line":"10 Le Loi","city":"Ho Chi Minh","postcode":"700000","country_code":"VN"}""".toRequestBody("application/json".toMediaType()))
            .build()

        val result = dispatcher.dispatch(request)

        assertEquals(200, result!!.statusCode)
        val dto = json.decodeFromString<UserProfileResponseDto>(result.jsonBody)
        assertEquals("Ho Chi Minh", dto.address?.city)
        assertEquals("VN", dto.address?.countryCode)
    }
}
