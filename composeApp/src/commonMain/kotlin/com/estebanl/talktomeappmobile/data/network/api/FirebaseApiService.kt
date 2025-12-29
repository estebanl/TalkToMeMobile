package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class FirebaseApiService(private val client: HttpClient) {

    suspend fun sendMessage(request: SendMessageRequest): CustomResponse<Any> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.FIREBASE_SEND_MESSAGE}") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun connect(userName: String): CustomResponse<Any> {
        return client.patch("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.FIREBASE_CONNECT}/$userName").body()
    }

    suspend fun disconnect(userName: String): CustomResponse<Any> {
        return client.patch("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.FIREBASE_DISCONNECT}/$userName").body()
    }

    suspend fun updateFcmToken(userName: String, model: UpdateFcmTokenRequestModel): CustomResponse<Any> {
        return client.patch("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.FIREBASE_UPDATE_TOKEN}/$userName") {
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }

    suspend fun deleteMessage(request: DeleteMessageRequest): CustomResponse<Any> {
        return client.delete("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.FIREBASE_DELETE_MESSAGE}") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }
}

