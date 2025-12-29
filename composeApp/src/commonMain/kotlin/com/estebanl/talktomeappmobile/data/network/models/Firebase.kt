package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class SendMessageRequest(
    val from: String,
    val to: String,
    val message: String,
    val timestamp: Long? = null
)

@Serializable
data class DeleteMessageRequest(
    val messageId: String,
    val userName: String
)

@Serializable
data class UpdateFcmTokenRequestModel(
    val fcmToken: String
)

