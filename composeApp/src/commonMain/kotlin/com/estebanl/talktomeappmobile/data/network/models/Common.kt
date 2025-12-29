package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class CustomResponse<T>(
    val data: T? = null,
    val message: String? = null,
    val isSuccess: Boolean = false,
    val statusCode: Int? = null
)

@Serializable
data class ErrorResponse(
    val message: String? = null,
    val errors: List<String>? = null
)

