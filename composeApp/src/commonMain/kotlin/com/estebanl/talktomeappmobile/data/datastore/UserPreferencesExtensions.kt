package com.estebanl.talktomeappmobile.data.datastore

import kotlinx.coroutines.flow.first

suspend fun UserPreferencesManager.getAuthTokenOrNull(): String? {
    return authToken.first()
}

suspend fun UserPreferencesManager.getUserIdOrNull(): String? {
    return userId.first()
}

suspend fun UserPreferencesManager.isUserLoggedIn(): Boolean {
    return isLoggedIn.first()
}

suspend fun UserPreferencesManager.getFcmTokenOrNull(): String? {
    return fcmToken.first()
}

