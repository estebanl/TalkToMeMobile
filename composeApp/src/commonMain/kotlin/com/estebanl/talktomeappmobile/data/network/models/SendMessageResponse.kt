package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class SendMessageResponse(
    val success: Boolean,
    val fcmMessageId: String? = null,
    val error: String? = null,
    val messageId: String? = null
)
