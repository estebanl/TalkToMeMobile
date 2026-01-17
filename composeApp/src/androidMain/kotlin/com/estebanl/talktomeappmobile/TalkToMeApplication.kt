package com.estebanl.talktomeappmobile

import android.app.Application
import com.estebanl.talktomeappmobile.firebase.FirebaseInitializer

class TalkToMeApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Note: Koin is initialized in MainActivity via KoinApplication for the KMP UI.
        // Do NOT call startKoin here to avoid duplicate startup and lifecycle issues.
        // Initialize Firebase early (safe and idempotent) using the Android implementation directly.
        try {
            val firebaseInitializer = FirebaseInitializer(this)
            firebaseInitializer.initialize()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
