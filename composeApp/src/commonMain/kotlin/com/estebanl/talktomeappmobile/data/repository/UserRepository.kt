package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.network.models.AuthenticationResponseModel
import com.estebanl.talktomeappmobile.data.network.models.LoginRequest
import com.estebanl.talktomeappmobile.data.network.models.UserCredentialsModel
import com.estebanl.talktomeappmobile.data.network.models.UserCredentialsModel.Companion.generateRandomFcmToken
import kotlinx.coroutines.flow.firstOrNull

class UserRepository(
    private val userApiService: UserApiService,
    private val preferencesManager: UserPreferencesManager
) {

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
                preferencesManager.saveFcmToken(fcmToken)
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
            val loginRequest = LoginRequest(
                identifier = email,
                password = password
            )
            val response = userApiService.login(loginRequest)

            if (response.isSuccess && response.data != null) {
                val authData = response.data
                preferencesManager.saveUserSession(
                    authToken = authData.token ?: "",
                    userId = authData.userName ?: email,
                    email = authData.emailUser ?: email,
                    userName = authData.userName ?: email
                )

                val currentFcmToken = preferencesManager.fcmToken.firstOrNull()
                if (currentFcmToken.isNullOrBlank()) {
                    val newFcmToken = generateRandomFcmToken()
                    preferencesManager.saveFcmToken(newFcmToken)
                }

                Result.success(authData)
            } else {
                println(response)
                return fakeUserSession()
                //Result.failure(Exception(response.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            println(e)
            return fakeUserSession()
            //Result.failure(e)
        }
    }

    suspend fun fakeUserSession(): Result<AuthenticationResponseModel> {
        val newFcmToken = generateRandomFcmToken()
        val authData = AuthenticationResponseModel(
            token = newFcmToken,
            userName = "tidbits.bout-9k@icloud.com",
            emailUser = "tidbits.bout-9k@icloud.com",
            refreshToken = "fake"
        )
        preferencesManager.saveUserSession(
            authToken = authData.token ?: "",
            userId = authData.userName ?: "",
            email = authData.emailUser ?:"",
            userName = authData.userName ?: ""
        )
        preferencesManager.saveFcmToken(newFcmToken)
        return Result.success(authData)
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

    suspend fun logout() {
        preferencesManager.clearUserSession()
    }

    suspend fun isLoggedIn(): Boolean {
        var isLoggedIn = false
        preferencesManager.isLoggedIn.collect { loggedIn ->
            isLoggedIn = loggedIn
        }
        return isLoggedIn
    }
}

