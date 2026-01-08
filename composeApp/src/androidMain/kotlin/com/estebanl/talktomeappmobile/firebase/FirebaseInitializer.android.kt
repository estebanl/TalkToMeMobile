package com.estebanl.talktomeappmobile.firebase

import android.content.Context

/**
 * Android-specific Firebase initialization
 * Note: Requires google-services.json in the composeApp folder
 */
actual class FirebaseInitializer(private val context: Context) {
    
    private var initialized = false
    
    /**
     * Initialize Firebase for Android
     * Uses the google-services.json configuration file
     */
    actual fun initialize() {
        if (initialized) {
            println("Firebase already initialized")
            return
        }
        
        try {
            // Firebase initialization is handled by the Google Services plugin
            // which processes google-services.json at build time
            // The dev.gitlive:firebase-app library will auto-initialize when first used
            initialized = true
            println("Firebase initialization prepared for Android")
        } catch (e: Exception) {
            println("Error initializing Firebase: ${e.message}")
            e.printStackTrace()
        }
    }
    
    /**
     * Check if Firebase is already initialized
     */
    actual fun isInitialized(): Boolean = initialized
}
