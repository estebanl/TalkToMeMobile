package com.estebanl.talktomeappmobile

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.notifications.FcmManager
import com.estebanl.talktomeappmobile.data.service.GenderCacheService
import com.estebanl.talktomeappmobile.ui.components.AppNavHost
import com.estebanl.talktomeappmobile.ui.components.LoadingScreen
import com.estebanl.talktomeappmobile.ui.theme.AppTheme
import org.koin.compose.koinInject


@Composable
fun App(
    onRequestBluetoothPermissions: (() -> Unit) = {},
    onRequestNotificationPermissions: (() -> Unit) = {}
) {
    AppTheme {
        val navController: NavHostController = rememberNavController()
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

        val showBottomBar =
            isLoggedIn == true && currentDestination?.hierarchy?.any { destination ->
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
                                label = {
                                    Text(
                                        item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.MiddleEllipsis,
                                        fontStyle = MaterialTheme.typography.labelSmall.fontStyle
                                    )
                                },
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
            AppNavHost(
                navController = navController, startDestination = startDestination,
                onRequestNotificationPermissions = onRequestNotificationPermissions,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
