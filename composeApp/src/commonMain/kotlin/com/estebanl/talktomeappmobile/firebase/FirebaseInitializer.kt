package com.estebanl.talktomeappmobile.firebase

/**
 * Firebase initialization interface
 * Platform-specific implementations will handle the actual initialization
 */
expect class FirebaseInitializer {
    /**
     * Initialize Firebase for the platform
     * Should be called during app startup
     */
    fun initialize()
    
    /**
     * Check if Firebase is already initialized
     */
    fun isInitialized(): Boolean
}
