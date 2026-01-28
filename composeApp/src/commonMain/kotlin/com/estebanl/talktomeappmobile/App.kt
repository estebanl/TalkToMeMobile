package com.estebanl.talktomeappmobile

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.notifications.FcmManager
import com.estebanl.talktomeappmobile.data.service.GenderCacheService
import com.estebanl.talktomeappmobile.ui.components.LoadingScreen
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
import com.estebanl.talktomeappmobile.ui.theme.AppTheme
import com.estebanl.talktomeappmobile.ui.viewmodel.AppViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import kotlin.reflect.KClass


data class BottomNavItem<T : Any>(
    val route: T,
    val label: String,
    val icon: ImageVector,
    val routeClass: KClass<T>
)

object NavItems {
    val bottomNavItems = listOf(
        BottomNavItem(
            route = FindUsersRoute(),
            label = "Search",
            icon = Icons.Default.Search,
            routeClass = FindUsersRoute::class
        ),
        BottomNavItem(
            route = ChatRoute(),
            label = "Chat",
            icon = Icons.AutoMirrored.Filled.Chat,
            routeClass = ChatRoute::class
        ),
        BottomNavItem(
            route = ProfileRoute(),
            label = "Profile",
            icon = Icons.Default.Person,
            routeClass = ProfileRoute::class
        ),
        BottomNavItem(
            route = RankingRoute(),
            label = "Ranking",
            icon = Icons.Default.Star,
            routeClass = RankingRoute::class
        ),
        BottomNavItem(
            route = WalkingRoute(),
            label = "Walking",
            icon = Icons.AutoMirrored.Filled.DirectionsWalk,
            routeClass = WalkingRoute::class
        )
    )
}

@Composable
fun App(onRequestBluetoothPermissions: (() -> Unit) = {}, onRequestNotificationPermissions: (() -> Unit) = {},
        appViewModel: AppViewModel = koinViewModel()) {
    AppTheme {
        val navController = rememberNavController()
        val preferencesManager: UserPreferencesManager = koinInject()
        val isLoggedIn by preferencesManager.isLoggedIn.collectAsState(initial = null)
        val profilePhotoUrl by preferencesManager.profilePhotoUrl.collectAsState(initial = null)
        val fcmManager: FcmManager = koinInject()
        @Suppress("UnusedVariable") val genderCacheService: GenderCacheService = koinInject()

        LaunchedEffect(isLoggedIn) {
            if (isLoggedIn == true) {
                onRequestBluetoothPermissions.invoke()
                fcmManager.start()
            } else {
                fcmManager.stop()
            }
        }

        if (isLoggedIn == null) {
            LoadingScreen()
            return@AppTheme
        }

        val startDestination = if (isLoggedIn == true) FindUsersRoute() else LoginRoute()

        val bottomNavItems = NavItems.bottomNavItems

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val showBottomBar = isLoggedIn == true && currentDestination?.hierarchy?.any { destination ->
            bottomNavItems.any { item -> destination.hasRoute(item.routeClass) }
        } == true

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        bottomNavItems.forEach { item ->
                            val selected = currentDestination.hierarchy.any {
                                it.hasRoute(item.routeClass)
                            }

                            NavigationBarItem(
                                icon = {
                                    if (item.routeClass == UpdateProfileRoute::class && profilePhotoUrl != null) {
                                        AsyncImage(
                                            model = profilePhotoUrl,
                                            contentDescription = item.label,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                },
                                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.MiddleEllipsis,
                                    fontStyle = MaterialTheme.typography.labelSmall.fontStyle) },
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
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
                            appViewModel.logout()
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
    }
}
