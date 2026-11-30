package com.upper.trading.core.network.engine

import com.upper.trading.core.network.config.NetworkConfig
import com.upper.trading.domain.storage.UserSessionDataStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp interceptor that automatically attaches the stored Bearer access token
 * to first-party protected API requests, skipping public authentication endpoints
 * and third-party hosts (e.g., AWS S3 presigned URLs).
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val userSessionDataStorage: UserSessionDataStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        if (original.header("Authorization") != null ||
            !isFirstPartyHost(original.url.host) ||
            isPublicEndpoint(original.url.encodedPath)
        ) {
            return chain.proceed(original)
        }

        val token = runBlocking { userSessionDataStorage.accessToken.first() }
        if (token.isBlank()) {
            return chain.proceed(original)
        }

        val authenticatedRequest = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authenticatedRequest)
    }

    private fun isFirstPartyHost(host: String): Boolean {
        val realHost = NetworkConfig.REAL_BASE_URL.toHttpUrlOrNull()?.host
        val mockHost = NetworkConfig.MOCK_BASE_URL.toHttpUrlOrNull()?.host
        return host == realHost || host == mockHost
    }

    private fun isPublicEndpoint(path: String): Boolean {
        return PUBLIC_AUTH_PREFIXES.any { path.contains(it) }
    }

    private companion object {
        val PUBLIC_AUTH_PREFIXES = listOf(
            "/auth/sign-in",
            "/auth/sign-up",
            "/auth/oauth",
            "/auth/biometric/",
            "/auth/otp/",
            "/auth/password/",
            "/auth/token/refresh"
        )
    }
}
