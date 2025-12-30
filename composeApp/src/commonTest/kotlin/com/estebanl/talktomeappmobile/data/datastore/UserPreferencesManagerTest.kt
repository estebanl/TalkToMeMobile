package com.estebanl.talktomeappmobile.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock

class UserPreferencesManagerTest {

    private fun createTestDataStore(): DataStore<Preferences> {
        return PreferenceDataStoreFactory.createWithPath(
            produceFile = { "test_preferences_${Clock.System.now().toEpochMilliseconds()}.preferences_pb".toPath() }
        )
    }

    @Test
    fun `test save and retrieve auth token`() = runTest {
        val dataStore = createTestDataStore()
        val preferencesManager = UserPreferencesManager(dataStore)
        val testToken = "test_auth_token_123"

        preferencesManager.saveAuthToken(testToken)
        val retrievedToken = preferencesManager.getAuthTokenOrNull()

        assertEquals(testToken, retrievedToken)
    }

    @Test
    fun `test save user session`() = runTest {
        val dataStore = createTestDataStore()
        val preferencesManager = UserPreferencesManager(dataStore)

        preferencesManager.saveUserSession(
            authToken = "token123",
            userId = "user456",
            email = "test@example.com",
            userName = "testuser"
        )

        assertEquals("token123", preferencesManager.getAuthTokenOrNull())
        assertEquals("user456", preferencesManager.getUserIdOrNull())
        assertTrue(preferencesManager.isUserLoggedIn())
    }

    @Test
    fun `test clear user session`() = runTest {
        val dataStore = createTestDataStore()
        val preferencesManager = UserPreferencesManager(dataStore)

        preferencesManager.saveUserSession(
            authToken = "token123",
            userId = "user456",
            email = "test@example.com",
            userName = "testuser"
        )

        preferencesManager.clearUserSession()

        assertEquals(null, preferencesManager.getAuthTokenOrNull())
        assertEquals(null, preferencesManager.getUserIdOrNull())
        assertEquals(false, preferencesManager.isUserLoggedIn())
    }
}

