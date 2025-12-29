package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.CreateWalkingViewModel
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class WalkingViewApiService(private val client: HttpClient) {

    suspend fun getWalkingView(username: String): Any {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.WALKING_VIEW_GET}/$username").body()
    }

    suspend fun createWalkingView(model: CreateWalkingViewModel): Any {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.WALKING_VIEW_CREATE}") {
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }
}

