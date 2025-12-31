package com.estebanl.talktomeappmobile.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path
import okio.SYSTEM
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock

class UserPreferencesManagerTest {

    private fun createTestDataStore(): Pair<DataStore<Preferences>, Path> {
        val tempDir = FileSystem.SYSTEM_TEMPORARY_DIRECTORY
        val path = tempDir / "test_preferences_${Clock.System.now().toEpochMilliseconds()}.preferences_pb"
        val dataStore = PreferenceDataStoreFactory.createWithPath(
            produceFile = { path }
        )
        return dataStore to path
    }

    private fun cleanupTestFile(path: Path) {
        try {
            FileSystem.SYSTEM.delete(path, mustExist = false)
        } catch (_: Exception) {
            // Ignore cleanup errors
        }
    }

    @Test
    fun `test save and retrieve auth token`() = runTest {
        val (dataStore, path) = createTestDataStore()
        val preferencesManager = UserPreferencesManager(dataStore)
        val testToken = "test_auth_token_123"

        try {
            preferencesManager.saveAuthToken(testToken)
            val retrievedToken = preferencesManager.getAuthTokenOrNull()

            assertEquals(testToken, retrievedToken)
        } finally {
            cleanupTestFile(path)
        }
    }

    @Test
    fun `test save user session`() = runTest {
        val (dataStore, path) = createTestDataStore()
        val preferencesManager = UserPreferencesManager(dataStore)

        try {
            preferencesManager.saveUserSession(
                authToken = "token123",
                userId = "user456",
                email = "test@example.com",
                userName = "testuser"
            )

            assertEquals("token123", preferencesManager.getAuthTokenOrNull())
            assertEquals("user456", preferencesManager.getUserIdOrNull())
            assertTrue(preferencesManager.isUserLoggedIn())
        } finally {
            cleanupTestFile(path)
        }
    }

    @Test
    fun `test clear user session`() = runTest {
        val (dataStore, path) = createTestDataStore()
        val preferencesManager = UserPreferencesManager(dataStore)

        try {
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
        } finally {
            cleanupTestFile(path)
        }
    }
}

