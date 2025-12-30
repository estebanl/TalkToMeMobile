package com.estebanl.talktomeappmobile

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.estebanl.talktomeappmobile.ui.screens.RegisterScreen

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        Scaffold { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = RegisterRoute(),
                modifier = Modifier.padding(innerPadding)
            ) {
                composable<RegisterRoute> {
                    RegisterScreen(
                        onRegistrationSuccess = {
                            navController.navigate(LoginRoute())
                            println("Registration successful!")
                        }
                    )
                }

                composable<LoginRoute> {
                    Text("Login Screen")
                }
            }
        }
    }
}

