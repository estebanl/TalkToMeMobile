package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ChatParticipant(
    @SerialName("id")
    val id: String,
    @SerialName("fullName")
    val fullName: String,
    @SerialName("username")
    val username: String,
    @SerialName("profilePhotoUrl")
    val profilePhotoUrl: String? = null,
)

@Serializable
data class ChatItemDto(
    val chatId: String,
    val participantIds: List<String> = emptyList(),
    val participants: List<ChatParticipant> = emptyList(),
    val lastMessage: String? = null,
    val lastMessageSenderId: String? = null,
    val lastMessageTimestamp: String? = null,
    val createdAt: String? = null,
    var chatWith: String? = null
)

@Serializable
data class ChatsResponseData(
    val chats: List<ChatItemDto> = emptyList(),
    val page: Int = 1,
    val limit: Int = 20,
    val hasMore: Boolean = false,
    val count: Int = 0
)

@Serializable
data class MessageDto(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val recipientId: String? = null,
    val messageBody: String = "",
    val messageId: String? = null,
    val createdAt: String = "",
)

@Serializable
data class MessagesResponseData(
    val messages: List<MessageDto> = emptyList(),
    val page: Int = 1,
    val limit: Int = 50,
    val hasMore: Boolean = false,
    val count: Int = 0
)
