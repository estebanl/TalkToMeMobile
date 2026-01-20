package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class UserApiService(private val client: HttpClient) {

    suspend fun register(request: RegisterUserRequest): CustomResponse<UserResponse> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_REGISTER}") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun login(credentials: LoginRequest): CustomResponse<AuthenticationResponseModel> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_LOGIN}") {
            contentType(ContentType.Application.Json)
            setBody(credentials)
        }.body()
    }

    suspend fun refreshToken(request: RefreshTokenRequest): CustomResponse<AuthenticationResponseModel> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_REFRESH_TOKEN}") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun verifyEmail(email: String, code: String): CustomResponse<String> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_VERIFY_EMAIL}") {
            parameter("email", email)
            parameter("code", code)
        }.body()
    }

    suspend fun forgotPassword(request: ForgotPasswordRequest): CustomResponse<String> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_FORGOT_PASSWORD}") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun resetPassword(model: ResetPasswordModel): CustomResponse<Any> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_RESET_PASSWORD}") {
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }

    suspend fun getTalkedLocations(userName: String): CustomResponse<Any> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_TALKED_LOCATIONS}/$userName").body()
    }

    suspend fun getRankingByFilter(filter: FilterModel): CustomResponse<Any> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_RANKING_BY_FILTER}") {
            contentType(ContentType.Application.Json)
            setBody(filter)
        }.body()
    }

    suspend fun getRankingByUserNameAll(userName: String): CustomResponse<RankingAllUserDTO> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_RANKING_ALL}/$userName").body()
    }

    suspend fun getUsersFoundByBluetooth(count: Int): Any {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_FOUND_BLUETOOTH}/$count").body()
    }

    suspend fun getGenders(): CustomResponse<List<GenderModel>> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.GENDER_GET_ALL}").body()
    }
}
