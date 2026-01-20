package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
data class RegisterUserRequest(
    val email: String,
    val password: String,
    val userName: String? = null,
    val name: String? = null,
    val surName: String? = null,
    val birthday: String? = null,
    val genderId: String? = null,
    val fcmToken: String? = null,
    val profileDescription: String? = null,
    val whoCanTalk: List<String>? = null
) {
    companion object Companion {
        @OptIn(ExperimentalUuidApi::class)
        fun generateRandomFcmToken(): String {
            val fcmId = Uuid.random().toString()
            println("FCM ID: $fcmId")
            return fcmId
            //return "FCM_" + (0..31).map { (('0'..'9') + ('a'..'f')).random() }.joinToString("")
        }
    }
}

@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String? = null,
    var username: String? = null
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String?
)

@Serializable
data class AuthenticationResponseModel(
    val token: String? = null,
    val expiration: String? = null,
    val userName: String? = null,
    val refreshToken: String? = null,
    val emailUser: String? = null,
    val genderId: String? = null,
    val fcmToken: String? = null,
    val name: String? = null,
    val surName: String? = null,
    val hashId: Long? = null,
    val userid: String? = null,
    @SerialName("profilePhotoUrl")
    val profilePhotoUrl: String? = null,
)

@Serializable
data class ResetPasswordModel(
    val email: String,
    val newPassword: String,
    val confirmPassword: String
)

@Serializable
data class ForgotPasswordRequest(
    val email: String
)

@Serializable
data class FilterModel(
    val gender: String? = null,
    val country: String? = null,
    val city: String? = null
)

@Serializable
data class RankingAllUserDTO(
    val userName: String,
    val totalTalks: Int,
    val ranking: Int
)

@Serializable
data class UserResponse(
    @SerialName("id")
    val id: String = "",
    @SerialName("email")
    val email: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("surname")
    val surname: String = "",
    @SerialName("password")
    val password: String? = null,
    @SerialName("birthday")
    val birthday: String? = null,
    @SerialName("gender")
    val gender: String? = null,
    @SerialName("about")
    val about: String? = null,
    @SerialName("profilePhotoUrl")
    val profilePhotoUrl: String? = null,
    @SerialName("fcmToken")
    val fcmToken: String? = null,
    @SerialName("userIdHash")
    val userIdHash: Long,
)
