
package com.estebanl.talktomeappmobile

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.ui.screens.ConfirmAccountScreen
import com.estebanl.talktomeappmobile.ui.screens.LoginScreen
import com.estebanl.talktomeappmobile.ui.screens.UsersAroundScreen
import com.estebanl.talktomeappmobile.ui.screens.RegisterScreen
import org.koin.compose.koinInject

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        val preferencesManager: UserPreferencesManager = koinInject()
        val isLoggedIn by preferencesManager.isLoggedIn.collectAsState(initial = false)

        val startDestination = if (isLoggedIn) PeopleRoute() else LoginRoute()

        Scaffold { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable<LoginRoute> {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(PeopleRoute()) {
                                popUpTo(LoginRoute()) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(RegisterRoute())
                        }
                    )
                }
                composable<RegisterRoute> {
                    RegisterScreen(
                        onRegistrationSuccess = { email ->
                            navController.navigate(ConfirmAccountRoute(email = email))
                            println("Registration successful! Navigating to confirm account for $email")
                        }
                    )
                }
                composable<ConfirmAccountRoute> { backStackEntry ->
                    val route: ConfirmAccountRoute = backStackEntry.toRoute()
                    ConfirmAccountScreen(
                        email = route.email,
                        onVerificationSuccess = {
                            navController.navigate(LoginRoute()) {
                                popUpTo(LoginRoute()) { inclusive = true }
                            }
                        }
                    )
                }
                composable<PeopleRoute> {
                    UsersAroundScreen()
                }
            }
        }
    }
}
