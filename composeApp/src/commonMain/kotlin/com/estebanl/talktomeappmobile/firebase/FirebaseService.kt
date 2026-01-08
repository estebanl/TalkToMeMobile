package com.estebanl.talktomeappmobile.firebase

/**
 * Wrapper for Firebase operations that can be mocked or disabled
 */
class FirebaseService(private val firebaseInitializer: FirebaseInitializer) {
    
    private var isEnabled = true
    
    /**
     * Initialize Firebase if enabled
     * Returns true if successful or already initialized
     */
    fun initialize(): Boolean {
        if (!isEnabled) {
            println("Firebase service is disabled")
            return false
        }
        
        return try {
            firebaseInitializer.initialize()
            true
        } catch (e: Exception) {
            println("Failed to initialize Firebase: ${e.message}")
            false
        }
    }
    
    /**
     * Check if Firebase is initialized
     */
    fun isInitialized(): Boolean = isEnabled && firebaseInitializer.isInitialized()
    
    /**
     * Enable or disable Firebase service
     * Useful for testing or conditional initialization
     */
    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
    }
}
