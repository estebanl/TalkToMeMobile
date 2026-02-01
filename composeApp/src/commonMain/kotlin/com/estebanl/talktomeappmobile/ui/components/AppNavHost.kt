package com.estebanl.talktomeappmobile.ui.components

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.toRoute
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.estebanl.talktomeappmobile.ChatMessageRoute
import com.estebanl.talktomeappmobile.ChatRoute
import com.estebanl.talktomeappmobile.ConfirmAccountRoute
import com.estebanl.talktomeappmobile.DemoRoute
import com.estebanl.talktomeappmobile.FindUsersRoute
import com.estebanl.talktomeappmobile.LoginRoute
import com.estebanl.talktomeappmobile.ProfileRoute
import com.estebanl.talktomeappmobile.RankingRoute
import com.estebanl.talktomeappmobile.RegisterRoute
import com.estebanl.talktomeappmobile.ResetPasswordRoute
import com.estebanl.talktomeappmobile.StartChatRoute
import com.estebanl.talktomeappmobile.UpdateProfileRoute
import com.estebanl.talktomeappmobile.UsersRoute
import com.estebanl.talktomeappmobile.WalkingRoute
import com.estebanl.talktomeappmobile.ui.screens.ChatMessageScreen
import com.estebanl.talktomeappmobile.ui.screens.ChatScreen
import com.estebanl.talktomeappmobile.ui.screens.ConfirmAccountScreen
import com.estebanl.talktomeappmobile.ui.screens.DemoScreen
import com.estebanl.talktomeappmobile.ui.screens.FindUsersScreen
import com.estebanl.talktomeappmobile.ui.screens.LoginScreen
import com.estebanl.talktomeappmobile.ui.screens.PlatformProfileScreen
import com.estebanl.talktomeappmobile.ui.screens.PlatformUpdateProfileScreen
import com.estebanl.talktomeappmobile.ui.screens.RankingScreen
import com.estebanl.talktomeappmobile.ui.screens.RegisterScreen
import com.estebanl.talktomeappmobile.ui.screens.ResetPasswordScreen
import com.estebanl.talktomeappmobile.ui.screens.StartChatScreen
import com.estebanl.talktomeappmobile.ui.screens.UsersScreen
import com.estebanl.talktomeappmobile.ui.screens.WalkingScreen

@Composable
fun AppNavHost(navController: NavHostController,
               startDestination: Any,
               onRequestNotificationPermissions: (() -> Unit) = {},
               modifier: Modifier = Modifier){
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<DemoRoute> {
            DemoScreen()
        }

        composable<LoginRoute> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(FindUsersRoute()) {
                        popUpTo(LoginRoute()) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(RegisterRoute())
                },
                onNavigateToResetPassword = {
                    navController.navigate(ResetPasswordRoute())
                }
            )
        }
        composable<ResetPasswordRoute> {
            ResetPasswordScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onResetSuccess = {
                    navController.popBackStack()
                }
            )
        }
        composable<RegisterRoute> {
            RegisterScreen(
                onRegistrationSuccess = { _ ->
                    navController.navigate(FindUsersRoute()) {
                        popUpTo(LoginRoute()) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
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
        dialog<StartChatRoute> { backStackEntry ->
            val route: StartChatRoute = backStackEntry.toRoute()
            StartChatScreen(
                userId = route.userId,
                fullName = route.fullName,
                profilePhotoUrl = route.profilePhotoUrl,
                distance = route.distance,
                onDismiss = { navController.popBackStack() }
            )
        }
        composable<FindUsersRoute> {
            FindUsersScreen(
                onSendMessage = { device ->
                    onRequestNotificationPermissions()
                    navController.navigate(
                        StartChatRoute(
                            userId = device.userId ?: "",
                            fullName = device.fullName ?: device.name,
                            username = device.username ?: "",
                            profilePhotoUrl = device.profilePhotoUrl,
                            distance = device.distance
                        )
                    )
                }
            )
        }
        composable<ChatRoute> { _ ->
            ChatScreen(
                onChatClick = { chatId ->
                    navController.navigate(
                        ChatMessageRoute(chatId = chatId)
                    )
                },
                onFindUsersClick = {
                    navController.navigate(FindUsersRoute())
                }
            )
        }
        composable<ChatMessageRoute> { backStackEntry ->
            val route: ChatMessageRoute = backStackEntry.toRoute()
            ChatMessageScreen(
                chatId = route.chatId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<ProfileRoute> {
            PlatformProfileScreen(
                onEditProfileClick = {
                    navController.navigate(UpdateProfileRoute())
                },
                onViewAllPhotosClick = {
                }
            )
        }
        composable<UpdateProfileRoute> {
            PlatformUpdateProfileScreen(
                onBackClick = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(LoginRoute()) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable<RankingRoute> {
            RankingScreen()
        }
        composable<WalkingRoute> {
            WalkingScreen()
        }
        dialog<UsersRoute> {
            UsersScreen(
                onDismiss = { navController.popBackStack() }
            )
        }
    }
}