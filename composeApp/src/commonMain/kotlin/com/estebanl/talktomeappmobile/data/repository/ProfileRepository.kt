package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.api.ProfileApiService
import com.estebanl.talktomeappmobile.data.network.models.GetProfilesByHashIdsModel
import com.estebanl.talktomeappmobile.data.network.models.ProfilePhotoResponse
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse
import com.estebanl.talktomeappmobile.data.network.models.UpdateFcmTokenRequestModel
import com.estebanl.talktomeappmobile.data.network.models.UserPhotoResponse
import com.estebanl.talktomeappmobile.data.network.models.UserPhotosListResponse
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

    suspend fun getUser(): Result<ProfileResponse> {
        return try {
            val response = profileApiService.getUser()
            if (response.isSuccess && response.data != null) {
                if (!response.data.profilePhotoUrl.isNullOrEmpty()){
                    preferencesManager.saveProfilePhotoUrl(response.data.profilePhotoUrl)
                }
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
                // Save profile photo url to preferences so the app can show the image in UI (e.g., bottom nav)
                val photoUrl = response.data.photoUrl
                if (photoUrl.isNotBlank()) {
                    preferencesManager.saveProfilePhotoUrl(photoUrl)
                }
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

    suspend fun uploadUserPhoto(
        photoData: ByteArray,
        photoFileName: String,
        photoMimeType: String,
        description: String? = null
    ): Result<UserPhotoResponse> {
        return try {
            logger.d(TAG, "Uploading user photo... $photoMimeType")

            val response = profileApiService.uploadUserPhoto(
                photoData = photoData,
                photoFileName = photoFileName,
                photoMimeType = photoMimeType,
                description = description
            )

            if (response.isSuccess && response.data != null) {
                logger.d(TAG, "User photo uploaded successfully: ${response.data}")
                Result.success(response.data)
            } else {
                logger.e(TAG, "Failed to upload user photo: ${response.message}")
                Result.failure(Exception(response.message ?: "Failed to upload user photo"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error uploading user photo", e)
            Result.failure(e)
        }
    }

    suspend fun getUserPhotos(
        page: Int = 1,
        pageSize: Int = 10
    ): Result<UserPhotosListResponse> {
        return try {
            logger.d(TAG, "Fetching user photos (page=$page, pageSize=$pageSize)")

            val response = profileApiService.getUserPhotos(page, pageSize)

            if (response.isSuccess && response.data != null) {
                logger.d(TAG, "User photos fetched successfully: ${response.data.photos.size} photos")
                Result.success(response.data)
            } else {
                logger.e(TAG, "Failed to fetch user photos: ${response.message}")
                Result.failure(Exception(response.message ?: "Failed to fetch user photos"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error fetching user photos", e)
            Result.failure(e)
        }
    }

    suspend fun deleteUserPhoto(photoId: String): Result<Unit> {
        return try {
            logger.d(TAG, "Deleting user photo: $photoId")

            val response = profileApiService.deleteUserPhoto(photoId)

            if (response.isSuccess) {
                logger.d(TAG, "User photo deleted successfully")
                Result.success(Unit)
            } else {
                logger.e(TAG, "Failed to delete user photo: ${response.message}")
                Result.failure(Exception(response.message ?: "Failed to delete user photo"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error deleting user photo", e)
            Result.failure(e)
        }
    }

    suspend fun updateFcmToken(fcmToken: String): Result<Unit> {
        return try {
            val model = UpdateFcmTokenRequestModel(fcmToken = fcmToken)
            val response = profileApiService.updateFcmToken(model)

            if (response.isSuccess) {
                logger.d(TAG, "FCM token updated successfully: $response")
                preferencesManager.saveFcmToken(fcmToken)
                Result.success(Unit)
            } else {
                logger.e(TAG, "Failed to update FCM token: $response")
                Result.failure(Exception(response.message ?: "Failed to update FCM token"))
            }
        } catch (e: Exception) {
            logger.e(TAG, "Error updating FCM token", e)
            Result.failure(e)
        }
    }
}

