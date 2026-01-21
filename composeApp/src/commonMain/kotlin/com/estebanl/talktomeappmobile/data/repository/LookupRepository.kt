package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.network.api.LookupApiService
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.logging.Logger

class LookupRepository(
    private val lookupApiService: LookupApiService,
    private val logger: Logger,
) {
    companion object {
        private const val TAG = "LookupRepository"
    }

    suspend fun getGenders(): Result<List<GenderModel>> {
        return try {
            val response = lookupApiService.getGenders()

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
}
