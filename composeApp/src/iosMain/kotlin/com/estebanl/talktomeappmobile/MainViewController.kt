package com.estebanl.talktomeappmobile

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.ComposeUIViewController
import com.estebanl.talktomeappmobile.di.appModule
import com.estebanl.talktomeappmobile.di.iosModule
import com.estebanl.talktomeappmobile.firebase.FirebaseInitializer
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject

fun MainViewController() = ComposeUIViewController {
    KoinApplication(application = {
        modules(appModule(),iosModule())
    }) {
        // Initialize Firebase
        val firebaseInitializer = koinInject<FirebaseInitializer>()
        LaunchedEffect(Unit) {
            firebaseInitializer.initialize()
        }
        
        App()
    }
}
