package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.network.models.BeaconUserResponse
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MockBeaconRepositoryTest {

    @Test
    fun `getUserByBeaconHash returns default success when no mock configured`() = runTest {
        val mockRepo = MockBeaconRepository()

        val result = mockRepo.getUserByBeaconHash(beaconHash = 12345, rssi = -65)

        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertEquals("mock_user_12345", user?.userName)
        assertEquals("Mock", user?.name)
        assertEquals("User", user?.surName)
    }

    @Test
    fun `getUserByBeaconHash returns configured mock result`() = runTest {
        val mockRepo = MockBeaconRepository()
        val expectedUser = BeaconUserResponse(
            userName = "jane_doe",
            userUuid = "uuid-123",
            name = "Jane",
            surName = "Doe",
            profilePhoto = "https://example.com/jane.jpg",
            description = "Test user",
            distance = "3.5m"
        )

        mockRepo.mockGetUserByHashResult = Result.success(expectedUser)

        val result = mockRepo.getUserByBeaconHash(beaconHash = 12345, rssi = -65)

        assertTrue(result.isSuccess)
        assertEquals(expectedUser, result.getOrNull())
    }

    @Test
    fun `getUserByBeaconHash returns failure when configured`() = runTest {
        val mockRepo = MockBeaconRepository()
        val expectedException = Exception("User not found")

        mockRepo.mockGetUserByHashResult = Result.failure(expectedException)

        val result = mockRepo.getUserByBeaconHash(beaconHash = 12345, rssi = -65)

        assertTrue(result.isFailure)
        assertEquals("User not found", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getUserByBeaconHash tracks call count`() = runTest {
        val mockRepo = MockBeaconRepository()

        assertEquals(0, mockRepo.getUserByHashCallCount)

        mockRepo.getUserByBeaconHash(beaconHash = 12345, rssi = -65)
        assertEquals(1, mockRepo.getUserByHashCallCount)

        mockRepo.getUserByBeaconHash(beaconHash = 67890, rssi = -70)
        assertEquals(2, mockRepo.getUserByHashCallCount)
    }

    @Test
    fun `getUserByBeaconHash tracks call parameters`() = runTest {
        val mockRepo = MockBeaconRepository()

        mockRepo.getUserByBeaconHash(beaconHash = 12345, rssi = -65)
        mockRepo.getUserByBeaconHash(beaconHash = 67890, rssi = -70)

        val calls = mockRepo.getUserByHashCalls
        assertEquals(2, calls.size)
        assertEquals(12345, calls[0].beaconHash)
        assertEquals(-65, calls[0].rssi)
        assertEquals(67890, calls[1].beaconHash)
        assertEquals(-70, calls[1].rssi)
    }

    @Test
    fun `verifyGetUserByHashCalledWith returns true for matching call`() = runTest {
        val mockRepo = MockBeaconRepository()

        mockRepo.getUserByBeaconHash(beaconHash = 12345, rssi = -65)

        assertTrue(mockRepo.verifyGetUserByHashCalledWith(beaconHash = 12345, rssi = -65))
        assertFalse(mockRepo.verifyGetUserByHashCalledWith(beaconHash = 99999, rssi = -65))
    }

    @Test
    fun `getNearbyUsers returns default success with multiple users`() = runTest {
        val mockRepo = MockBeaconRepository()
        val hashes = listOf(12345L, 67890, 11111)

        val result = mockRepo.getNearbyUsers(hashes)

        assertTrue(result.isSuccess)
        val users = result.getOrNull()
        assertEquals(3, users?.size)
        assertEquals("mock_user_12345", users?.get(0)?.userName)
        assertEquals("mock_user_67890", users?.get(1)?.userName)
        assertEquals("mock_user_11111", users?.get(2)?.userName)
    }

    @Test
    fun `getNearbyUsers returns configured mock result`() = runTest {
        val mockRepo = MockBeaconRepository()
        val expectedUsers = listOf(
            BeaconUserResponse(
                userName = "user1",
                userUuid = "uuid1",
                name = "User",
                surName = "One",
                profilePhoto = null,
                description = null,
                distance = "2.0m"
            ),
            BeaconUserResponse(
                userName = "user2",
                userUuid = "uuid2",
                name = "User",
                surName = "Two",
                profilePhoto = null,
                description = null,
                distance = "5.0m"
            )
        )

        mockRepo.mockGetNearbyUsersResult = Result.success(expectedUsers)

        val result = mockRepo.getNearbyUsers(listOf(12345, 67890))

        assertTrue(result.isSuccess)
        assertEquals(expectedUsers, result.getOrNull())
    }

    @Test
    fun `logProximityEvent returns success by default`() = runTest {
        val mockRepo = MockBeaconRepository()

        val result = mockRepo.logProximityEvent(
            discoveredUserName = "jane_doe",
            rssi = -65,
            beaconHash = 12345
        )

        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrNull())
    }

    @Test
    fun `logProximityEvent returns configured failure`() = runTest {
        val mockRepo = MockBeaconRepository()
        mockRepo.mockLogProximityEventResult = Result.failure(Exception("Logging failed"))

        val result = mockRepo.logProximityEvent(
            discoveredUserName = "jane_doe",
            rssi = -65,
            beaconHash = 12345
        )

        assertTrue(result.isFailure)
        assertEquals("Logging failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `logProximityEvent tracks calls`() = runTest {
        val mockRepo = MockBeaconRepository()

        mockRepo.logProximityEvent("user1", -65, 12345)
        mockRepo.logProximityEvent("user2", -70, 67890)

        assertEquals(2, mockRepo.logProximityEventCallCount)
        assertTrue(mockRepo.verifyLogProximityEventCalled(times = 2))
    }

    @Test
    fun `verifyLogProximityEventCalledWith returns true for matching call`() = runTest {
        val mockRepo = MockBeaconRepository()

        mockRepo.logProximityEvent("jane_doe", -65, 12345)

        assertTrue(
            mockRepo.verifyLogProximityEventCalledWith(
                discoveredUserName = "jane_doe",
                rssi = -65,
                beaconHash = 12345
            )
        )
        assertFalse(
            mockRepo.verifyLogProximityEventCalledWith(
                discoveredUserName = "john_doe",
                rssi = -65,
                beaconHash = 12345
            )
        )
    }

    @Test
    fun `reset clears all state`() = runTest {
        val mockRepo = MockBeaconRepository()

        mockRepo.mockGetUserByHashResult = Result.success(
            BeaconUserResponse(
                userName = "test",
                userUuid = "uuid",
                name = null,
                surName = null,
                profilePhoto = null,
                description = null,
                distance = null
            )
        )
        mockRepo.getUserByBeaconHash(12345, -65)
        mockRepo.getNearbyUsers(listOf(12345))
        mockRepo.logProximityEvent("user", -65, 12345)

        assertEquals(1, mockRepo.getUserByHashCallCount)
        assertEquals(1, mockRepo.getNearbyUsersCallCount)
        assertEquals(1, mockRepo.logProximityEventCallCount)

        mockRepo.reset()

        assertEquals(0, mockRepo.getUserByHashCallCount)
        assertEquals(0, mockRepo.getNearbyUsersCallCount)
        assertEquals(0, mockRepo.logProximityEventCallCount)

        val result = mockRepo.getUserByBeaconHash(99999, -80)
        assertTrue(result.isSuccess)
        assertEquals("mock_user_99999", result.getOrNull()?.userName)
    }

    @Test
    fun `verify methods work correctly`() = runTest {
        val mockRepo = MockBeaconRepository()

        assertFalse(mockRepo.verifyGetUserByHashCalled(times = 1))

        mockRepo.getUserByBeaconHash(12345, -65)
        assertTrue(mockRepo.verifyGetUserByHashCalled(times = 1))

        mockRepo.getUserByBeaconHash(67890, -70)
        assertTrue(mockRepo.verifyGetUserByHashCalled(times = 2))
        assertFalse(mockRepo.verifyGetUserByHashCalled(times = 1))
    }
}

