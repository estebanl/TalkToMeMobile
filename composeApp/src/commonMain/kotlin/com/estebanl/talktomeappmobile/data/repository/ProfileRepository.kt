package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.api.ProfileApiService
import com.estebanl.talktomeappmobile.data.network.models.GetProfilesByHashIdsModel
import com.estebanl.talktomeappmobile.data.network.models.ProfilePhotoResponse
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.flow.firstOrNull

class ProfileRepository(
    private val profileApiService: ProfileApiService,
    private val preferencesManager: UserPreferencesManager,
    private val logger: Logger,
) {
    companion object {
        private const val TAG = "ProfileRepository"
    }

    suspend fun getProfileByUsername(username: String): Result<ProfileResponse> {
        return try {
            val response = profileApiService.getProfileByUsername(username)

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                logger.e(TAG, "Failed to fetch profile: $response")
                Result.failure(Exception(response.message ?: "Failed to fetch profile"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error fetching profile", e)
            Result.failure(e)
        }
    }

    suspend fun getProfilesByHashIds(
        hashIds: List<Long>,
        userGenderId: String? = null
    ): Result<List<ProfileResponse>> {
        return try {
            val model = GetProfilesByHashIdsModel(
                hashes = hashIds,
                userGenderId = userGenderId
            )
            val response = profileApiService.getProfilesByHashIds(model)

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                logger.e(TAG, "Failed to fetch profiles: $response")
                Result.failure(Exception(response.message ?: "Failed to fetch profiles"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error fetching profiles", e)
            Result.failure(e)
        }
    }

    suspend fun getCurrentUserProfile(): Result<ProfileResponse> {
        return try {
            val response = profileApiService.getUser()

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                logger.e(TAG, "Failed to fetch user: $response")
                Result.failure(Exception(response.message ?: "Failed to fetch user"))
            }

        } catch (e: Exception) {
            logger.e(TAG, "Error fetching user", e)
            Result.failure(e)
        }
    }

    suspend fun uploadPhoto(
        photoData: ByteArray,
        photoFileName: String,
        photoMimeType: String,
        description: String? = null
    ): Result<ProfilePhotoResponse> {
        return try {
            logger.d(TAG, "Uploading photo... $photoMimeType")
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
                photoMimeType = photoMimeType,
                description = description
            )

            if (response.isSuccess && response.data != null) {
                logger.d(TAG, "Photo uploaded successfully: $response")
                Result.success(response.data)
            } else {
                logger.e(TAG, "Failed to upload photo: $response")
                Result.failure(Exception(response.message ?: "Failed to upload photo"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error uploading photo", e)
            Result.failure(e)
        }
    }
}

