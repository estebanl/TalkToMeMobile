package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

/**
 * Request model for sending a chat message.
 * Note: Named `ChatSendMessageRequest` to avoid collision with existing `SendMessageRequest` used by Firebase.
 */
@Serializable
data class ChatSendMessageRequest(
    val recipientId: String,
    val messageBody: String
)
