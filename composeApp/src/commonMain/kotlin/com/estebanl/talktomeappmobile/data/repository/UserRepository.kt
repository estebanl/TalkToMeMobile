package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.network.models.AuthenticationResponseModel
import com.estebanl.talktomeappmobile.data.network.models.UserCredentialsModel

class UserRepository(private val userApiService: UserApiService) {

    suspend fun register(
        email: String,
        password: String,
        name: String,
        surName: String,
        userName: String,
        birthday: String,
        genderId: String,
        fcmToken: String,
        profileDescription: String? = null,
        whoCanTalk: List<String>? = null
    ): Result<String> {
        return try {
            val whoCanTalkList = whoCanTalk?.takeIf { it.isNotEmpty() }

            val request = UserCredentialsModel(
                email = email,
                password = password,
                userName = userName,
                name = name,
                surName = surName,
                birthday = birthday,
                genderId = genderId,
                fcmToken = fcmToken,
                profileDescription = profileDescription,
                whoCanTalk = whoCanTalkList
            )
            val response = userApiService.register(request)

            if (response.isSuccess) {
                Result.success(response.message ?: "Registration successful")
            } else {
                println(response)
                Result.failure(Exception(response.message ?: "Registration failed"))
            }
        } catch (e: Exception) {
            println(e)
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<AuthenticationResponseModel> {
        return try {
            val credentials = UserCredentialsModel(
                email = email,
                userName = email,
                password = password
            )
            val response = userApiService.login(credentials)

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                println(response)
                Result.failure(Exception(response.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            println(e)
            Result.failure(e)
        }
    }

    suspend fun verifyEmail(email: String, code: String): Result<String> {
        return try {
            val response = userApiService.verifyEmail(email, code)

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                println(response)
                Result.failure(Exception(response.message ?: "Verification failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGenders(): Result<List<com.estebanl.talktomeappmobile.data.network.models.GenderModel>> {
        return try {
            val response = userApiService.getGenders()

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                println(response)
                Result.failure(Exception(response.message ?: "Failed to fetch genders"))
            }
        } catch (e: Exception) {
            println(e)
            Result.failure(e)
        }
    }
}

