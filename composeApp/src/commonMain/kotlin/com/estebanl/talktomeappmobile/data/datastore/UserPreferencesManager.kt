package com.estebanl.talktomeappmobile.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.estebanl.talktomeappmobile.data.model.UserBeaconData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

open class UserPreferencesManager(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val AUTH_TOKEN = stringPreferencesKey("auth_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val TOKEN_EXPIRATION = stringPreferencesKey("token_expiration")
        private val USER_ID = stringPreferencesKey("user_id")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val FCM_TOKEN = stringPreferencesKey("fcm_token")
        private val GENDER_ID = stringPreferencesKey("gender_id")
        private val NAME = stringPreferencesKey("name")
        private val SURNAME = stringPreferencesKey("surname")
        private val HASH_ID = stringPreferencesKey("hash_id")
        private val PROFILE_PHOTO_URL = stringPreferencesKey("profile_photo_url")
    }

    open val authToken: Flow<String?> = dataStore.data.map { preferences ->
        preferences[AUTH_TOKEN]
    }

    open val refreshToken: Flow<String?> = dataStore.data.map { preferences ->
        preferences[REFRESH_TOKEN]
    }

    open val tokenExpiration: Flow<String?> = dataStore.data.map { preferences ->
        preferences[TOKEN_EXPIRATION]
    }

    val userId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USER_ID]
    }

    val userEmail: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USER_EMAIL]
    }

    open val userName: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USER_NAME]
    }

    val isLoggedIn: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }

    val isAdminTester: Flow<Boolean> = dataStore.data.map { preferences ->
       preferences[IS_LOGGED_IN] ?: false && preferences[USER_ID] == "admin"
    }

    open val fcmToken: Flow<String?> = dataStore.data.map { preferences ->
        preferences[FCM_TOKEN]
    }

    suspend fun saveProfilePhotoUrl(url: String?) {
        dataStore.edit { preferences ->
            if (url == null) {
                preferences.remove(PROFILE_PHOTO_URL)
            } else {
                preferences[PROFILE_PHOTO_URL] = url
            }
        }
    }

    val profilePhotoUrl: Flow<String?> = dataStore.data.map { preferences ->
        preferences[PROFILE_PHOTO_URL]
    }

    val genderId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[GENDER_ID]
    }

    val name: Flow<String?> = dataStore.data.map { preferences ->
        preferences[NAME]
    }

    val surName: Flow<String?> = dataStore.data.map { preferences ->
        preferences[SURNAME]
    }

    val hashId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[HASH_ID]
    }

    val beaconData: Flow<(UserBeaconData)> = dataStore.data.map { preferences ->
        val userId = preferences[USER_ID]
        val hashId = preferences[HASH_ID]
        val fcmToken = preferences[FCM_TOKEN]
        val email = preferences[USER_EMAIL]
        val userName = preferences[USER_NAME]
        val genderId = preferences[GENDER_ID]
        UserBeaconData(userId, hashId?.toLongOrNull(),fcmToken,email,userName,genderId)
    }

    suspend fun saveAuthToken(token: String) {
        dataStore.edit { preferences ->
            preferences[AUTH_TOKEN] = token
        }
    }

    suspend fun saveRefreshToken(token: String) {
        dataStore.edit { preferences ->
            preferences[REFRESH_TOKEN] = token
        }
    }

    suspend fun saveTokenExpiration(expiration: String) {
        dataStore.edit { preferences ->
            preferences[TOKEN_EXPIRATION] = expiration
        }
    }

    suspend fun saveUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[USER_ID] = userId
        }
    }

    suspend fun saveUserEmail(email: String) {
        dataStore.edit { preferences ->
            preferences[USER_EMAIL] = email
        }
    }

    suspend fun saveUserName(name: String) {
        dataStore.edit { preferences ->
            preferences[USER_NAME] = name
        }
    }

    suspend fun setLoggedIn(isLoggedIn: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = isLoggedIn
        }
    }

    suspend fun saveFcmToken(token: String) {
        dataStore.edit { preferences ->
            preferences[FCM_TOKEN] = token
        }
    }

    suspend fun saveUserSession(
        authToken: String,
        userId: String,
        email: String,
        userName: String,
        refreshToken: String? = null,
        tokenExpiration: String? = null,
        genderId: String? = null,
        name: String? = null,
        surName: String? = null,
        hashId: Long? = null,
        fcmToken: String? = null,
        profilePhotoUrl: String? = null
    ) {
        dataStore.edit { preferences ->
            preferences[AUTH_TOKEN] = authToken
            preferences[USER_ID] = userId
            preferences[USER_EMAIL] = email
            preferences[USER_NAME] = userName
            preferences[IS_LOGGED_IN] = true
            refreshToken?.let { preferences[REFRESH_TOKEN] = it }
            tokenExpiration?.let { preferences[TOKEN_EXPIRATION] = it }
            genderId?.let { preferences[GENDER_ID] = it }
            name?.let { preferences[NAME] = it }
            surName?.let { preferences[SURNAME] = it }
            hashId?.let { preferences[HASH_ID] = it.toString() }
            fcmToken?.let { preferences[FCM_TOKEN] = it }
            profilePhotoUrl?.let { preferences[PROFILE_PHOTO_URL] = it }
        }
    }

    suspend fun logout() {
        clearUserSession()
    }

    suspend fun clearUserSession() {
        dataStore.edit { preferences ->
            preferences.remove(AUTH_TOKEN)
            preferences.remove(REFRESH_TOKEN)
            preferences.remove(TOKEN_EXPIRATION)
            preferences.remove(USER_ID)
            preferences.remove(USER_EMAIL)
            preferences.remove(USER_NAME)
            preferences.remove(GENDER_ID)
            preferences.remove(NAME)
            preferences.remove(SURNAME)
            preferences.remove(HASH_ID)
            preferences[IS_LOGGED_IN] = false
        }
    }

    suspend fun clearAll() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

