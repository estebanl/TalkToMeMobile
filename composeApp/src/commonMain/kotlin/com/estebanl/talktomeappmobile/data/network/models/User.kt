package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class UserCredentialsModel(
    val userName: String,
    val password: String,
    val email: String? = null
)

@Serializable
data class AuthenticationResponseModel(
    val token: String,
    val userName: String,
    val email: String
)

@Serializable
data class ResetPasswordModel(
    val email: String,
    val newPassword: String,
    val confirmPassword: String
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

