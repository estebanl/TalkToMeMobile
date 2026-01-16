package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class ChatItemDto(
    val chatId: String,
    val participantIds: List<String> = emptyList(),
    val lastMessage: String? = null,
    val lastMessageSenderId: String? = null,
    val lastMessageTimestamp: String? = null,
    val createdAt: String? = null
)

@Serializable
data class ChatsResponseData(
    val chats: List<ChatItemDto> = emptyList(),
    val page: Int = 1,
    val limit: Int = 20,
    val hasMore: Boolean = false,
    val count: Int = 0
)
