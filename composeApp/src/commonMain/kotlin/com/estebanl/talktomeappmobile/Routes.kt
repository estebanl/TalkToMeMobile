package com.estebanl.talktomeappmobile

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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

