package com.estebanl.talktomeappmobile.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

private const val USER_PREFERENCES_NAME = "user_preferences"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

actual fun createDataStore(context: Any?): DataStore<Preferences> {
    requireNotNull(context) { "Context must not be null on Android" }
    require(context is Context) { "Context must be an Android Context" }
    return context.dataStore
}

