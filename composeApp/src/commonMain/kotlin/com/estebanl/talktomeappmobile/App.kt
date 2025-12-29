package com.estebanl.talktomeappmobile

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.estebanl.talktomeappmobile.ui.screens.RegisterScreen

@Composable
fun App() {
    MaterialTheme {
        RegisterScreen(
            onRegistrationSuccess = {
                println("Registration successful!")
            }
        )
    }
}
