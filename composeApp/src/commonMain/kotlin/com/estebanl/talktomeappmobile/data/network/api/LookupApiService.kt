package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.CustomResponse
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

class LookupApiService(private val client: HttpClient) {

    suspend fun getGenders(): CustomResponse<List<GenderModel>> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.GENDER_GET_ALL}").body()
    }
}
