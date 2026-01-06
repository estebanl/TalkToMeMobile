package com.estebanl.talktomeappmobile.data.network

import io.ktor.client.plugins.api.createClientPlugin
import kotlinx.coroutines.runBlocking

val AuthInterceptorPlugin = createClientPlugin("AuthInterceptorPlugin", ::AuthPluginConfig) {
    val tokenManager = pluginConfig.tokenManager

    onRequest { request, _ ->
        val token = runBlocking { tokenManager.getValidToken() }
        if (!token.isNullOrBlank()) {
            request.headers.append("Authorization", "Bearer $token")
        }
    }
}

class AuthPluginConfig {
    lateinit var tokenManager: TokenManager
}

