package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.network.models.AuthenticationResponseModel
import com.estebanl.talktomeappmobile.data.network.models.LoginRequest
import com.estebanl.talktomeappmobile.data.network.models.RegisterUserRequest
import com.estebanl.talktomeappmobile.data.network.models.UserResponse
import com.estebanl.talktomeappmobile.logging.Logger

class UserRepository(
    private val userApiService: UserApiService,
    private val preferencesManager: UserPreferencesManager,
    private val logger: Logger,
) {
    companion object {
        private const val TAG = "UserRepository"
    }

    suspend fun registerAndLogin(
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
    ): Result<AuthenticationResponseModel> {
        return try {
            val registerResult = register(
                email = email,
                password = password,
                name = name,
                surName = surName,
                userName = userName,
                birthday = birthday,
                genderId = genderId,
                fcmToken = fcmToken,
                profileDescription = profileDescription,
                whoCanTalk = whoCanTalk
            )

            if (registerResult.isSuccess) {
                login(email, password)
            } else {
                Result.failure(registerResult.exceptionOrNull() ?: Exception("Registration failed"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Register and login error", e)
            Result.failure(e)
        }
    }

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
    ): Result<UserResponse> {
        return try {
            val whoCanTalkList = whoCanTalk?.takeIf { it.isNotEmpty() }

            val request = RegisterUserRequest(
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

            if (response.isSuccess && response.data != null) {
                preferencesManager.saveFcmToken(fcmToken)
                Result.success(response.data)
            } else {
                logger.e(TAG, "Registration failed: $response")
                Result.failure(Exception(response.message ?: "Registration failed"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Registration error", e)
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<AuthenticationResponseModel> {
        return try {
            val loginRequest = LoginRequest(
                identifier = email,
                password = password,
                username = email
            )
            val response = userApiService.login(loginRequest)

            if (response.isSuccess && response.data != null && response.data.token != null) {
                val authData = response.data
                preferencesManager.saveUserSession(
                    userId = authData.userid ?: email,
                    email = authData.emailUser ?: email,
                    userName = authData.userName ?: email,
                    authToken = authData.token,
                    refreshToken = authData.refreshToken,
                    tokenExpiration = authData.expiration,
                    genderId = authData.genderId,
                    name = authData.name,
                    surName = authData.surName,
                    hashId = authData.hashId,
                    fcmToken = authData.fcmToken,
                    profilePhotoUrl = authData.profilePhotoUrl,
                )
                Result.success(authData)
            } else {
                logger.e(TAG, "Login failed: $response")
                Result.failure(Exception(response.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Login error", e)
            Result.failure(e)
        }
    }

    suspend fun verifyEmail(email: String, code: String): Result<String> {
        return try {
            val response = userApiService.verifyEmail(email, code)

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                logger.e(TAG, "Verification failed: $response")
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
                logger.e(TAG, "Failed to fetch genders: $response")
                Result.failure(Exception(response.message ?: "Failed to fetch genders"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error fetching genders", e)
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

    suspend fun forgotPassword(email: String): Result<String> {
        return try {
            val request = com.estebanl.talktomeappmobile.data.network.models.ForgotPasswordRequest(email = email)
            val response = userApiService.forgotPassword(request)

            if (response.isSuccess) {
                Result.success(response.message ?: "Password reset email sent successfully")
            } else {
                logger.e(TAG, "Forgot password failed: $response")
                Result.failure(Exception(response.message ?: "Failed to send password reset email"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Forgot password error", e)
            Result.failure(e)
        }
    }
}
