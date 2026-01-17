package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.ChatSendMessageRequest
import com.estebanl.talktomeappmobile.data.network.models.ChatsResponseData
import com.estebanl.talktomeappmobile.data.network.models.CustomResponse
import com.estebanl.talktomeappmobile.data.network.models.SendMessageResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class ChatApiService(private val client: HttpClient) {

    suspend fun sendMessage(request: ChatSendMessageRequest): CustomResponse<SendMessageResponse> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.CHAT_SEND_MESSAGE}") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getChats(page: Int = 1, limit: Int = 20): CustomResponse<ChatsResponseData> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.CHAT_LIST}") {
            parameter("page", page)
            parameter("limit", limit)
        }.body()
    }
}
