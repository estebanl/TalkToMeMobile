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
            val response = profileApiService.getProfileByUsername(username)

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

    suspend fun uploadPhoto(
        photoData: ByteArray,
        photoFileName: String,
        description: String? = null
    ): Result<ProfileResponse> {
        return try {
            val username = preferencesManager.userName.firstOrNull()
            val userEmail = preferencesManager.userEmail.firstOrNull()

            if (username.isNullOrBlank() || userEmail.isNullOrBlank()) {
                return Result.failure(Exception("User credentials not found"))
            }

            val response = profileApiService.addPhotoToProfile(
                userName = username,
                userEmail = userEmail,
                photoData = photoData,
                photoFileName = photoFileName,
                description = description
            )

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                println(response)
                Result.failure(Exception(response.message ?: "Failed to upload photo"))
            }
        } catch (e: Exception) {
            println(e)
            Result.failure(e)
        }
    }
}

