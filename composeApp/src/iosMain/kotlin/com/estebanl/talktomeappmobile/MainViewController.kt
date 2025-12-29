package com.estebanl.talktomeappmobile

import androidx.compose.ui.window.ComposeUIViewController
import com.estebanl.talktomeappmobile.di.appModule
import com.estebanl.talktomeappmobile.di.iosModule
import org.koin.compose.KoinApplication

fun MainViewController() = ComposeUIViewController {
    KoinApplication(application = {
        modules(appModule(), iosModule())
    }) {
        App()
    }
}
