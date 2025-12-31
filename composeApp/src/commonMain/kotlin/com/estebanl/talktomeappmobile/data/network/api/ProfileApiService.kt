package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class ProfileApiService(private val client: HttpClient) {

    suspend fun getProfileByUsername(username: String, token: String): CustomResponse<ProfileResponse> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PROFILE_GET_BY_USERNAME}/$username") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun getProfilesByUserNames(model: GetProfilesByUserNamesModel, token: String): CustomResponse<List<ProfileResponse>> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PROFILE_GET_BY_USERNAMES}") {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }

    suspend fun updateWhoCanTalk(model: UpdateWhoCanTalkProfileModel, token: String): CustomResponse<Any> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PROFILE_UPDATE_WHO_CAN_TALK}") {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }
}

