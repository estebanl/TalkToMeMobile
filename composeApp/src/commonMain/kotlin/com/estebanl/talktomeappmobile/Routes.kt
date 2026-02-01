package com.estebanl.talktomeappmobile

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable
@SerialName("RegisterRoute")
data class RegisterRoute(val title: String = "Register")


@Serializable
@SerialName("LoginRoute")
data class LoginRoute(val title: String = "Login")

@Serializable
@SerialName("ResetPasswordRoute")
data class ResetPasswordRoute(val title: String = "Reset Password")

@Serializable
@SerialName("ConfirmAccountRoute")
data class ConfirmAccountRoute(val email: String = "")

@Serializable
@SerialName("FindUsersRoute")
data class FindUsersRoute(val title: String = "Find Users")

@Serializable
@SerialName("StartChatRoute")
data class StartChatRoute(
    val userId: String,
    val fullName: String = "",
    val username: String = "",
    val profilePhotoUrl: String? = null,
    val distance: String? = null,
    val title: String = "Start Chat"
)

@Serializable
@SerialName("ChatRoute")
data class ChatRoute(
    val userId: String? = null,
    val fullName: String = "",
    val username: String = "",
    val title: String = "Chat"
)

@Serializable
@SerialName("ChatMessageRoute")
data class ChatMessageRoute(val chatId: String)

@Serializable
@SerialName("UpdateProfileRoute")
data class UpdateProfileRoute(val title: String = "Update Profile")

@Serializable
@SerialName("ProfileRoute")
data class ProfileRoute(val title: String = "Profile")

@Serializable
@SerialName("RankingRoute")
data class RankingRoute(val title: String = "Ranking")

@Serializable
@SerialName("WalkingRoute")
data class WalkingRoute(val title: String = "Walking")

@Serializable
@SerialName("UsersRoute")
data class UsersRoute(val title: String = "Users")

@Serializable
@SerialName("DemoRoute")
data class DemoRoute(val title: String = "Demo")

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

