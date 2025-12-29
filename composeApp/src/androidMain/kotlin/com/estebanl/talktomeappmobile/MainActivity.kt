package com.estebanl.talktomeappmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.estebanl.talktomeappmobile.di.androidModule
import com.estebanl.talktomeappmobile.di.appModule
import org.koin.compose.KoinApplication

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            KoinApplication(application = {
                modules(appModule(), androidModule(applicationContext))
            }) {
                App()
            }
        }
    }
}
