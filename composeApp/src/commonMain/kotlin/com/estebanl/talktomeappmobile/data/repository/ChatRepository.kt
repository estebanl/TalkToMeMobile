package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.network.api.ChatApiService
import com.estebanl.talktomeappmobile.data.network.models.ChatSendMessageRequest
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
}
