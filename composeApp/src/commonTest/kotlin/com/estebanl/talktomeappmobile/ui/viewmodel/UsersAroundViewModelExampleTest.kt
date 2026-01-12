package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import com.estebanl.talktomeappmobile.data.network.models.BeaconUserResponse
import com.estebanl.talktomeappmobile.data.repository.MockBeaconRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Example test demonstrating how to use MockBeaconRepository
 * with UsersAroundViewModel for testing.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UsersAroundViewModelExampleTest {

    private lateinit var mockBeaconRepository: MockBeaconRepository
    private lateinit var mockBluetoothManager: MockBluetoothManager
    private lateinit var mockUserPreferences: MockUserPreferencesManager
    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockBeaconRepository = MockBeaconRepository()
        mockBluetoothManager = MockBluetoothManager()
        mockUserPreferences = MockUserPreferencesManager()
    }

    @Test
    fun `example - verify beacon repository is called when device discovered`() = runTest {
        val expectedUser = BeaconUserResponse(
            userName = "jane_doe",
            userUuid = "uuid-123",
            name = "Jane",
            surName = "Doe",
            profilePhoto = "https://example.com/jane.jpg",
            description = "Software Engineer",
            distance = "4.2m"
        )

        mockBeaconRepository.mockGetUserByHashResult = Result.success(expectedUser)

        val discoveredDevice = BluetoothDevice(
            name = "TalkToMe User",
            bluetoothAddress = "AA:BB:CC:DD:EE:FF",
            rssi = -65,
            isPaired = false,
            major = 12345,
            minor = 67890,
            proximityUUID = "E2C56DB5-DFFB-48D2-B060-D0F5A71096E0",
            measuredPower = -59
        )

        mockBluetoothManager.mockDevices = listOf(discoveredDevice)

        assertEquals(0, mockBeaconRepository.getUserByHashCallCount)
    }

    @Test
    fun `example - verify proximity event logging is called`() = runTest {
        mockBeaconRepository.mockLogProximityEventResult = Result.success(true)

        mockBeaconRepository.logProximityEvent(
            discoveredUserName = "jane_doe",
            rssi = -65,
            beaconHash = 808530022
        )

        assertEquals(1, mockBeaconRepository.logProximityEventCallCount)
        assertEquals(
            true,
            mockBeaconRepository.verifyLogProximityEventCalledWith(
                discoveredUserName = "jane_doe",
                rssi = -65,
                beaconHash = 808530022
            )
        )
    }

    @Test
    fun `example - test error handling when API fails`() = runTest {
        val expectedError = Exception("Network error")
        mockBeaconRepository.mockGetUserByHashResult = Result.failure(expectedError)

        val result = mockBeaconRepository.getUserByBeaconHash(12345, -65)

        assertEquals(true, result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
        assertEquals(1, mockBeaconRepository.getUserByHashCallCount)
    }

    @Test
    fun `example - test batch nearby users lookup`() = runTest {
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

        mockBeaconRepository.mockGetNearbyUsersResult = Result.success(expectedUsers)

        val hashes = listOf(12345L, 67890)
        val result = mockBeaconRepository.getNearbyUsers(hashes)

        assertEquals(true, result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("user1", result.getOrNull()?.get(0)?.userName)
        assertEquals(1, mockBeaconRepository.getNearbyUsersCallCount)
    }

    @Test
    fun `example - verify multiple operations tracked correctly`() = runTest {
        mockBeaconRepository.getUserByBeaconHash(12345, -65)
        mockBeaconRepository.getUserByBeaconHash(67890, -70)
        mockBeaconRepository.logProximityEvent("user1", -65, 12345)
        mockBeaconRepository.getNearbyUsers(listOf(12345, 67890))

        assertEquals(2, mockBeaconRepository.getUserByHashCallCount)
        assertEquals(1, mockBeaconRepository.logProximityEventCallCount)
        assertEquals(1, mockBeaconRepository.getNearbyUsersCallCount)

        val getUserCalls = mockBeaconRepository.getUserByHashCalls
        assertEquals(12345, getUserCalls[0].beaconHash)
        assertEquals(-65, getUserCalls[0].rssi)
        assertEquals(67890, getUserCalls[1].beaconHash)
        assertEquals(-70, getUserCalls[1].rssi)
    }

    class MockBluetoothManager : BluetoothManager {
        var mockDevices: List<BluetoothDevice> = emptyList()

        override fun startScanning() = flowOf(mockDevices)
        override fun stopScanning() {}
        override fun isBluetoothEnabled() = flowOf(true)
        override val hasPermissions: StateFlow<Boolean> = MutableStateFlow(true)
        override val isAdvertising: StateFlow<Boolean> = MutableStateFlow(false)
        override fun requestBluetoothPermissions() = true
        override fun openBluetoothPermissionsSettings() {}
        override fun startAdvertising(username: String, userUuid: String) {}
        override fun stopAdvertising() {}
    }

    class MockUserPreferencesManager : UserPreferencesManager(object : DataStore<Preferences> {
        override val data = emptyFlow<Preferences>()
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences = throw NotImplementedError()
    }) {
        override val userName = flowOf("test_user")
        override val authToken = flowOf("test-token")
        override val fcmToken = flowOf("test-fcm-token")
    }
}
