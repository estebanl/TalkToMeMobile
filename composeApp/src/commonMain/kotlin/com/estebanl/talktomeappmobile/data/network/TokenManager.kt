package com.estebanl.talktomeappmobile.data.network

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.network.models.RefreshTokenRequest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Instant
import com.estebanl.talktomeappmobile.logging.Logger


class TokenManager(
    private val preferencesManager: UserPreferencesManager,
    private val userApiService: UserApiService,
    private val logger: Logger
) {
    private val refreshMutex = Mutex()

    suspend fun getValidToken(): String? {
        val currentToken = preferencesManager.authToken.firstOrNull()
        val expiration = preferencesManager.tokenExpiration.firstOrNull()

        logger.d("TokenManager", "Current token: $currentToken, expiration: $expiration")

        if (currentToken.isNullOrBlank()) {
            return null
        }

        if (isTokenExpired(expiration)) {
            return refreshTokenIfNeeded()
        }

        return currentToken
    }

    private fun isTokenExpired(expirationString: String?): Boolean {
        if (expirationString.isNullOrBlank()) {
            return false
        }

        return try {
            val expirationInstant = Instant.parse(expirationString)
            val currentTimeMillis = kotlin.time.Clock.System.now().toEpochMilliseconds()
            val expirationMillis = expirationInstant.toEpochMilliseconds()
            val bufferMillis = 300_000L
            val millisUntilExpiration = expirationMillis - currentTimeMillis
            millisUntilExpiration < bufferMillis
        } catch (e: Exception) {
            logger.w("TokenManager", "Error parsing expiration date: ${e.message}", e)
            false
        }
    }

    suspend fun refreshTokenIfNeeded(): String? = refreshMutex.withLock {
        val currentToken = preferencesManager.authToken.firstOrNull()
        val expiration = preferencesManager.tokenExpiration.firstOrNull()

        if (!isTokenExpired(expiration)) {
            return currentToken
        }

        val refreshToken = preferencesManager.refreshToken.firstOrNull()
        if (refreshToken.isNullOrBlank()) {
            logger.w("TokenManager", "No refresh token available")
            return null
        }

        return try {
            val request = RefreshTokenRequest(refreshToken = refreshToken)
            val response = userApiService.refreshToken(request)

            if (response.isSuccess && response.data != null) {
                val authData = response.data
                preferencesManager.saveAuthToken(authData.token ?: "")
                authData.refreshToken?.let { preferencesManager.saveRefreshToken(it) }
                authData.expiration?.let { preferencesManager.saveTokenExpiration(it) }
                authData.token
            } else {
                logger.e("TokenManager", "Token refresh failed: ${response.message}")
                preferencesManager.clearUserSession()
                null
            }
        } catch (e: Exception) {
            logger.e("TokenManager", "Error refreshing token: ${e.message}", e)
            preferencesManager.clearUserSession()
            null
        }
    }
}

