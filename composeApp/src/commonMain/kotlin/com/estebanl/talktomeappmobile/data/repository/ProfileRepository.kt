package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.api.ProfileApiService
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse
import kotlinx.coroutines.flow.firstOrNull

class ProfileRepository(
    private val profileApiService: ProfileApiService,
    private val preferencesManager: UserPreferencesManager
) {

    suspend fun getProfileByUsername(username: String): Result<ProfileResponse> {
        return try {
            val token = preferencesManager.authToken.firstOrNull()
            if (token.isNullOrBlank()) {
                return Result.failure(Exception("Authentication token not found"))
            }

            val response = profileApiService.getProfileByUsername(username, token)

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                println(response)
                Result.failure(Exception(response.message ?: "Failed to fetch profile"))
            }
        } catch (e: Exception) {
            println(e)
            Result.failure(e)
        }
    }

    suspend fun getCurrentUserProfile(): Result<ProfileResponse> {
        return try {
            val username = preferencesManager.userName.firstOrNull()
            if (username.isNullOrBlank()) {
                return Result.failure(Exception("Username not found"))
            }

            getProfileByUsername(username)
        } catch (e: Exception) {
            println(e)
            Result.failure(e)
        }
    }
}

