package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.network.models.AuthenticationResponseModel
import com.estebanl.talktomeappmobile.data.network.models.CustomResponse
import com.estebanl.talktomeappmobile.data.network.models.UserCredentialsModel

class UserRepository(private val userApiService: UserApiService) {

    suspend fun login(userName: String, password: String): Result<AuthenticationResponseModel> {
        return try {
            val credentials = UserCredentialsModel(userName = userName, password = password)
            val response = userApiService.login(credentials)

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyEmail(email: String, code: String): Result<String> {
        return try {
            val response = userApiService.verifyEmail(email, code)

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Verification failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

