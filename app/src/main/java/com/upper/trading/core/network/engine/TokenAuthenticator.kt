package com.upper.trading.core.network.engine

import com.upper.trading.core.network.config.NetworkConfig
import com.upper.trading.data.remote.api.AuthApi
import com.upper.trading.data.remote.dto.auth.RefreshTokenRequestDto
import com.upper.trading.domain.storage.UserSessionDataStorage
import dagger.Lazy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp Authenticator that transparently refreshes an expired access token upon HTTP 401
 * and retries the failed request using double-checked locking to prevent concurrent refresh calls.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage,
    // Lazy injection breaks the Hilt circular dependency: OkHttpClient -> TokenAuthenticator -> AuthApi -> Retrofit -> OkHttpClient
    private val authApi: Lazy<AuthApi>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Never attempt to refresh if the refresh endpoint itself returned 401 or if host is third-party
        val requestUrl = response.request.url
        if (!isFirstPartyHost(requestUrl.host) || requestUrl.encodedPath.endsWith("/auth/token/refresh")) {
            return null
        }

        // Prevent infinite retry loops if the newly refreshed token is still rejected
        if (responseCount(response) >= MAX_RETRY_COUNT) {
            return null
        }

        val failedToken = response.request.header("Authorization")
            ?.removePrefix("Bearer ")
            .orEmpty()

        // Synchronize so parallel 401 responses share a single refresh call instead of triggering refresh-token reuse
        synchronized(this) {
            val currentAccessToken = runBlocking { userSessionDataStorage.accessToken.first() }

            // Another thread already refreshed the token while this thread was waiting; retry with the new token
            if (currentAccessToken.isNotBlank() && currentAccessToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = runBlocking { userSessionDataStorage.refreshToken.first() }
            if (refreshToken.isBlank()) {
                runBlocking { userSessionDataStorage.clearSession() }
                return null
            }

            val newTokens = runCatching {
                runBlocking {
                    authApi.get().refreshToken(RefreshTokenRequestDto(refreshToken))
                }
            }.getOrNull()

            return if (newTokens != null) {
                runBlocking {
                    userSessionDataStorage.setAccessToken(newTokens.accessToken)
                    userSessionDataStorage.setRefreshToken(newTokens.refreshToken)
                }
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${newTokens.accessToken}")
                    .build()
            } else {
                // Refresh token is expired or revoked; clear local session so UI routes back to Sign In
                runBlocking { userSessionDataStorage.clearSession() }
                null
            }
        }
    }

    private fun isFirstPartyHost(host: String): Boolean {
        val realHost = NetworkConfig.REAL_BASE_URL.toHttpUrlOrNull()?.host
        val mockHost = NetworkConfig.MOCK_BASE_URL.toHttpUrlOrNull()?.host
        return host == realHost || host == mockHost
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private companion object {
        const val MAX_RETRY_COUNT = 2
    }
}
