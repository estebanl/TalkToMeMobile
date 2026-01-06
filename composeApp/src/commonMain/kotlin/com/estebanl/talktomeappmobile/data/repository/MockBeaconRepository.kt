package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.network.models.BeaconUserResponse

/**
 * Mock implementation of BeaconRepository for testing purposes.
 *
 * This mock allows you to control the behavior of repository methods
 * and simulate various scenarios including success, failure, and edge cases.
 *
 * Usage example:
 * ```kotlin
 * val mockRepo = MockBeaconRepository()
 *
 * // Configure success response
 * mockRepo.mockGetUserByHashResult = Result.success(
 *     BeaconUserResponse(userName = "test_user", ...)
 * )
 *
 * // Configure failure
 * mockRepo.mockGetUserByHashResult = Result.failure(
 *     Exception("User not found")
 * )
 *
 * // Test
 * val result = mockRepo.getUserByBeaconHash(12345, -65)
 * ```
 */
class MockBeaconRepository : BeaconRepositoryInterface {

    var mockGetUserByHashResult: Result<BeaconUserResponse>? = null
    var mockGetNearbyUsersResult: Result<List<BeaconUserResponse>>? = null
    var mockLogProximityEventResult: Result<Boolean>? = null

    val getUserByHashCallCount: Int
        get() = _getUserByHashCalls.size
    val getNearbyUsersCallCount: Int
        get() = _getNearbyUsersCalls.size
    val logProximityEventCallCount: Int
        get() = _logProximityEventCalls.size

    private val _getUserByHashCalls = mutableListOf<GetUserByHashCall>()
    private val _getNearbyUsersCalls = mutableListOf<GetNearbyUsersCall>()
    private val _logProximityEventCalls = mutableListOf<LogProximityEventCall>()

    val getUserByHashCalls: List<GetUserByHashCall>
        get() = _getUserByHashCalls.toList()
    val getNearbyUsersCalls: List<GetNearbyUsersCall>
        get() = _getNearbyUsersCalls.toList()
    val logProximityEventCalls: List<LogProximityEventCall>
        get() = _logProximityEventCalls.toList()

    override suspend fun getUserByBeaconHash(beaconHash: Long, rssi: Int): Result<BeaconUserResponse> {
        _getUserByHashCalls.add(GetUserByHashCall(beaconHash, rssi))

        return mockGetUserByHashResult
            ?: Result.success(createDefaultBeaconUserResponse(beaconHash))
    }

    override suspend fun getNearbyUsers(beaconHashes: List<Long>): Result<List<BeaconUserResponse>> {
        _getNearbyUsersCalls.add(GetNearbyUsersCall(beaconHashes))

        return mockGetNearbyUsersResult
            ?: Result.success(beaconHashes.map { createDefaultBeaconUserResponse(it) })
    }

    override suspend fun logProximityEvent(
        discoveredUserName: String,
        rssi: Int,
        beaconHash: Long
    ): Result<Boolean> {
        _logProximityEventCalls.add(LogProximityEventCall(discoveredUserName, rssi, beaconHash))

        return mockLogProximityEventResult
            ?: Result.success(true)
    }

    fun reset() {
        _getUserByHashCalls.clear()
        _getNearbyUsersCalls.clear()
        _logProximityEventCalls.clear()
        mockGetUserByHashResult = null
        mockGetNearbyUsersResult = null
        mockLogProximityEventResult = null
    }

    fun verifyGetUserByHashCalled(times: Int = 1): Boolean {
        return getUserByHashCallCount == times
    }

    fun verifyGetUserByHashCalledWith(beaconHash: Long, rssi: Int): Boolean {
        return _getUserByHashCalls.any { it.beaconHash == beaconHash && it.rssi == rssi }
    }

    fun verifyGetNearbyUsersCalled(times: Int = 1): Boolean {
        return getNearbyUsersCallCount == times
    }

    fun verifyLogProximityEventCalled(times: Int = 1): Boolean {
        return logProximityEventCallCount == times
    }

    fun verifyLogProximityEventCalledWith(
        discoveredUserName: String,
        rssi: Int,
        beaconHash: Long
    ): Boolean {
        return _logProximityEventCalls.any {
            it.discoveredUserName == discoveredUserName &&
            it.rssi == rssi &&
            it.beaconHash == beaconHash
        }
    }

    private fun createDefaultBeaconUserResponse(beaconHash: Long): BeaconUserResponse {
        return BeaconUserResponse(
            userName = "mock_user_$beaconHash",
            userUuid = "mock-uuid-$beaconHash",
            name = "Mock",
            surName = "User",
            profilePhoto = "https://example.com/photo_$beaconHash.jpg",
            description = "Mock user for testing",
            distance = "5.0m"
        )
    }

    data class GetUserByHashCall(
        val beaconHash: Long,
        val rssi: Int
    )

    data class GetNearbyUsersCall(
        val beaconHashes: List<Long>
    )

    data class LogProximityEventCall(
        val discoveredUserName: String,
        val rssi: Int,
        val beaconHash: Long
    )
}

