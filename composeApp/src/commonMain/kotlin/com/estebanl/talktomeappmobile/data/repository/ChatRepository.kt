package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.network.api.ChatApiService
import com.estebanl.talktomeappmobile.data.network.models.ChatItemDto
import com.estebanl.talktomeappmobile.data.network.models.ChatSendMessageRequest
import com.estebanl.talktomeappmobile.data.network.models.ChatsResponseData
import com.estebanl.talktomeappmobile.data.network.models.MessagesResponseData
import com.estebanl.talktomeappmobile.logging.Logger

class ChatRepository(
    private val chatApiService: ChatApiService,
    private val logger: Logger
) {
    companion object {
        private const val TAG = "ChatRepository"
    }

    suspend fun sendMessage(recipientId: String, messageBody: String): Result<Unit> {
        return try {
            val request = ChatSendMessageRequest(
                recipientId = recipientId,
                messageBody = messageBody
            )
            val response = chatApiService.sendMessage(request)

            if (response.isSuccess) {
                Result.success(Unit)
            } else {
                logger.e(TAG, "Send message failed: $response")
                Result.failure(Exception(response.message ?: "Send message failed"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error sending message", e)
            Result.failure(e)
        }
    }

    suspend fun getChats(page: Int = 1, limit: Int = 20): Result<ChatsResponseData> {
        return try {
            val response = chatApiService.getChats(page, limit)
            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                logger.e(TAG, "Get chats failed: $response")
                Result.failure(Exception(response.message ?: "Get chats failed"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error getting chats", e)
            Result.failure(e)
        }
    }

    suspend fun getChatById(chatId: String): Result<ChatItemDto> {
        return try {
            val response = chatApiService.getChatById(chatId)
            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                logger.e(TAG, "Get chat by ID failed: $response")
                Result.failure(Exception(response.message ?: "Get chat by ID failed"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error getting chat by ID", e)
            Result.failure(e)
        }
    }

    suspend fun getChatMessages(chatId: String, page: Int = 1, limit: Int = 50): Result<MessagesResponseData> {
        return try {
            val response = chatApiService.getChatMessages(chatId, page, limit)
            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                logger.e(TAG, "Get chat messages failed: $response")
                Result.failure(Exception(response.message ?: "Get chat messages failed"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error getting chat messages", e)
            Result.failure(e)
        }
    }
}
