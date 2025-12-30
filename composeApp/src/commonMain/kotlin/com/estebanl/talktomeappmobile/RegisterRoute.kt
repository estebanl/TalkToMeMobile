package com.estebanl.talktomeappmobile

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("RegisterRoute")
data class RegisterRoute(val title: String = "Register")


@Serializable
@SerialName("LoginRoute")
data class LoginRoute(val title: String = "Login")