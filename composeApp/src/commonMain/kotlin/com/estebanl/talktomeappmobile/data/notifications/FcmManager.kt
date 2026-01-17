package com.estebanl.talktomeappmobile.data.notifications

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.repository.ProfileRepository
import com.estebanl.talktomeappmobile.logging.Logger
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.messaging.messaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

/**
 * Multiplatform manager that observes FCM token changes and registers tokens with backend.
 * - On start(): reads initial token and subscribes to token refresh events
 * - On stop(): cancels observation
 */
class FcmManager(
    private val profileRepository: ProfileRepository,
    private val preferencesManager: UserPreferencesManager,
    private val logger: Logger,
    scope: CoroutineScope? = null
) {

    private val scope: CoroutineScope = scope ?: CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            try {
                // initial token (may be null if not yet generated)
                val initialToken = Firebase.messaging.getToken()
                if (initialToken.isNotBlank()) {
                    handleToken(initialToken)
                }

                // NOTE: dev.gitlive firebase-messaging does not expose a stable shared Flow for token refreshes
                // Platform-specific token callbacks should forward tokens into `onNewToken(token)` below

            } catch (e: Exception) {
                logger.e("FcmManager", "Error observing FCM token", e)
            }
        }
    }

    /**
     * Platform code (Android `FirebaseMessagingService.onNewToken` or iOS `messaging:didReceiveRegistrationToken`)
     * should call this method to notify the shared layer about new tokens.
     */
    fun onNewToken(token: String) {
        if (token.isBlank()) return
        scope.launch {
            try {
                handleToken(token)
            } catch (e: Exception) {
                logger.e("FcmManager", "Error handling new token", e)
            }
        }
    }


    fun stop() {
        job?.cancel()
        job = null
    }

    private suspend fun handleToken(token: String) {
        try {
            // Persist locally
            preferencesManager.saveFcmToken(token)

            // If user is logged in, register token with backend
            val loggedIn = preferencesManager.isLoggedIn.firstOrNull() ?: false
            if (loggedIn) {
                val result = profileRepository.updateFcmToken(token)
                if (result.isFailure) {
                    logger.e("FcmManager", "Failed to update token on backend: ${result.exceptionOrNull()?.message}")
                }
            } else {
                logger.d("FcmManager", "Token saved locally, user not logged in yet")
            }
        } catch (e: Exception) {
            logger.e("FcmManager", "Error handling FCM token", e)
        }
    }
}
