package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class GenderApiService(private val client: HttpClient) {

    suspend fun getAllGenders(): CustomResponse<List<GenderOutcomeModel>> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.GENDER_GET_ALL}").body()
    }
}

