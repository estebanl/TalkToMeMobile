package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class BeaconDiscoveryRequest(
    val beaconHash: Long,
    val rssi: Int,
    val discoveringUserName: String
)

@Serializable
data class BeaconUserResponse(
    val userName: String,
    val userUuid: String,
    val name: String? = null,
    val surName: String? = null,
    val profilePhoto: String? = null,
    val description: String? = null,
    val distance: String? = null
)

@Serializable
data class ProximityEventRequest(
    val discoveringUserName: String,
    val discoveredUserName: String,
    val rssi: Int,
    val beaconHash: Long,
    val timestamp: String
)

@Serializable
data class ProximityEventResponse(
    val id: String,
    val timestamp: String,
    val success: Boolean
)

@Serializable
data class NearbyUsersRequest(
    val userName: String,
    val beaconHashes: List<Long>
)

@Serializable
data class NearbyUsersResponse(
    val users: List<BeaconUserResponse>,
    val count: Int
)

