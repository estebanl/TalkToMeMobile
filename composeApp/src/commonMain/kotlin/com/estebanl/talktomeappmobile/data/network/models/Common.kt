package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class CustomResponse<T>(
    val data: T? = null,
    val message: String? = null,
    val success: Boolean = false,
    val errorCode: Int? = null
) {
    val isSuccess: Boolean
        get() = success
}

@Serializable
data class ErrorResponse(
    val message: String? = null,
    val errors: List<String>? = null
)

@Serializable
data class GenderModel(
    val id: String,
    val description: String
)

