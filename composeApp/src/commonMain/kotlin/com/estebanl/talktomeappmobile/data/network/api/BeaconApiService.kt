package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class BeaconApiService(private val client: HttpClient) {

    suspend fun getUserByBeaconHash(
        beaconHash: Int,
        rssi: Int,
        discoveringUserName: String,
        token: String
    ): CustomResponse<BeaconUserResponse> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.BEACON_GET_USER_BY_HASH}") {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(BeaconDiscoveryRequest(
                beaconHash = beaconHash,
                rssi = rssi,
                discoveringUserName = discoveringUserName
            ))
        }.body()
    }

    suspend fun getNearbyUsers(
        userName: String,
        beaconHashes: List<Int>,
        token: String
    ): CustomResponse<NearbyUsersResponse> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.BEACON_GET_NEARBY_USERS}") {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(NearbyUsersRequest(
                userName = userName,
                beaconHashes = beaconHashes
            ))
        }.body()
    }

    suspend fun logProximityEvent(
        discoveringUserName: String,
        discoveredUserName: String,
        rssi: Int,
        beaconHash: Int,
        timestamp: String,
        token: String
    ): CustomResponse<ProximityEventResponse> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.BEACON_LOG_PROXIMITY_EVENT}") {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(ProximityEventRequest(
                discoveringUserName = discoveringUserName,
                discoveredUserName = discoveredUserName,
                rssi = rssi,
                beaconHash = beaconHash,
                timestamp = timestamp
            ))
        }.body()
    }
}

