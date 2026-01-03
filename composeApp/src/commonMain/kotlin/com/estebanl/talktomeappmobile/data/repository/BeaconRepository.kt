package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.api.BeaconApiService
import com.estebanl.talktomeappmobile.data.network.models.BeaconUserResponse
import kotlinx.coroutines.flow.firstOrNull

interface BeaconRepositoryInterface {
    suspend fun getUserByBeaconHash(beaconHash: Int, rssi: Int): Result<BeaconUserResponse>
    suspend fun getNearbyUsers(beaconHashes: List<Int>): Result<List<BeaconUserResponse>>
    suspend fun logProximityEvent(discoveredUserName: String, rssi: Int, beaconHash: Int): Result<Boolean>
}

class BeaconRepository(
    private val beaconApiService: BeaconApiService,
    private val preferencesManager: UserPreferencesManager
) : BeaconRepositoryInterface {

    override suspend fun getUserByBeaconHash(beaconHash: Int, rssi: Int): Result<BeaconUserResponse> {
        return try {
            val token = preferencesManager.authToken.firstOrNull() ?: ""
            val userName = preferencesManager.userName.firstOrNull() ?: ""

            if (token.isEmpty() || userName.isEmpty()) {
                return Result.failure(Exception("User not authenticated"))
            }

            val response = beaconApiService.getUserByBeaconHash(
                beaconHash = beaconHash,
                rssi = rssi,
                discoveringUserName = userName,
                token = token
            )

            if (response.isSuccess && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to get user by beacon hash"))
            }
        } catch (e: Exception) {
            println("Error getting user by beacon hash: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getNearbyUsers(beaconHashes: List<Int>): Result<List<BeaconUserResponse>> {
        return try {
            val token = preferencesManager.authToken.firstOrNull() ?: ""
            val userName = preferencesManager.userName.firstOrNull() ?: ""

            if (token.isEmpty() || userName.isEmpty()) {
                return Result.failure(Exception("User not authenticated"))
            }

            val response = beaconApiService.getNearbyUsers(
                userName = userName,
                beaconHashes = beaconHashes,
                token = token
            )

            if (response.isSuccess && response.data != null) {
                Result.success(response.data.users)
            } else {
                Result.failure(Exception(response.message ?: "Failed to get nearby users"))
            }
        } catch (e: Exception) {
            println("Error getting nearby users: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun logProximityEvent(
        discoveredUserName: String,
        rssi: Int,
        beaconHash: Int
    ): Result<Boolean> {
        return try {
            val token = preferencesManager.authToken.firstOrNull() ?: ""
            val discoveringUserName = preferencesManager.userName.firstOrNull() ?: ""

            if (token.isEmpty() || discoveringUserName.isEmpty()) {
                return Result.failure(Exception("User not authenticated"))
            }

            val timestamp = kotlin.time.Clock.System.now().toEpochMilliseconds().toString()

            val response = beaconApiService.logProximityEvent(
                discoveringUserName = discoveringUserName,
                discoveredUserName = discoveredUserName,
                rssi = rssi,
                beaconHash = beaconHash,
                timestamp = timestamp,
                token = token
            )

            if (response.isSuccess && response.data != null) {
                Result.success(response.data.success)
            } else {
                Result.failure(Exception(response.message ?: "Failed to log proximity event"))
            }
        } catch (e: Exception) {
            println("Error logging proximity event: ${e.message}")
            Result.failure(e)
        }
    }
}

