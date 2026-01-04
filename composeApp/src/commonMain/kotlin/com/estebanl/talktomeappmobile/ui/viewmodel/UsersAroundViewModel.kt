package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.bluetooth.BeaconDataEncoder
import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import com.estebanl.talktomeappmobile.data.repository.BeaconRepository
import com.estebanl.talktomeappmobile.data.repository.BeaconRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class PeopleUiState(
    val devices: List<BluetoothDevice> = emptyList(),
    val isScanning: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val error: String? = null,
    val isEnrichingData: Boolean = false,
    val userName: String = "",
    val userUuid: String = "",
    val lastCheck: String = ""
)

class UsersAroundViewModel(
    private val bluetoothManager: BluetoothManager,
    private val userPreferencesManager: UserPreferencesManager,
    private val beaconRepository: BeaconRepositoryInterface
) : ViewModel() {

    private val _uiState = MutableStateFlow(PeopleUiState())
    val uiState: StateFlow<PeopleUiState> = _uiState.asStateFlow()

    private var myUsername: String? = null
    private var myUserUuid: String? = null
    private val enrichedDevices = mutableMapOf<String, BluetoothDevice>()

    init {
        viewModelScope.launch {
            userPreferencesManager.userName.collect { userName ->
                myUsername = userName
                _uiState.value = _uiState.value.copy(
                    userName = userName ?: "NO-USERNAME"
                )
            }
        }
        viewModelScope.launch {
            userPreferencesManager.fcmToken.collect { fcmToken ->
                myUserUuid = fcmToken
                _uiState.value = _uiState.value.copy(
                    userUuid = fcmToken ?: "NO-USERID"
                )
            }
        }
        viewModelScope.launch {
            bluetoothManager.isBluetoothEnabled().collect { isEnabled ->
                _uiState.value = _uiState.value.copy(
                    isBluetoothEnabled = isEnabled,
                    lastCheck = _uiState.value.lastCheck + "\n" + "${Clock.System.now()} - isEnabled:${_uiState.value.isBluetoothEnabled} - hasPermissions:${_uiState.value.hasPermissions}"
                )
                checkBluetoothStatus()
            }
        }
    }


    private fun checkBluetoothStatus() {
        val hasPermissions = bluetoothManager.requestBluetoothPermissions()
        _uiState.value = _uiState.value.copy(
            hasPermissions = hasPermissions,
            lastCheck = _uiState.value.lastCheck + "\n" +  "${Clock.System.now()} - isEnabled:${_uiState.value.isBluetoothEnabled} - hasPermissions:$hasPermissions"
        )
    }

    fun refreshPermissionStatus() {
        checkBluetoothStatus()
        if (_uiState.value.hasPermissions && _uiState.value.isBluetoothEnabled) {
            _uiState.value = _uiState.value.copy(error = null)
        }
    }

    fun startScanning() {
        checkBluetoothStatus()

        if (!_uiState.value.isBluetoothEnabled) {
            _uiState.value = _uiState.value.copy(
                error = "Bluetooth is not enabled",
                isScanning = false,
                lastCheck = _uiState.value.lastCheck + "\n" +  "${Clock.System.now()} - isEnabled:${_uiState.value.isBluetoothEnabled} - hasPermissions:${_uiState.value.hasPermissions}"
            )
            return
        }

        if (!_uiState.value.hasPermissions) {
            _uiState.value = _uiState.value.copy(
                error = "Bluetooth permissions not granted",
                isScanning = false
            )
            return
        }

        val username = myUsername
        val userUuid = myUserUuid

        if (username == null || userUuid == null) {
            _uiState.value = _uiState.value.copy(
                error = "User information not available",
                isScanning = false
            )
            return
        }

        _uiState.value = _uiState.value.copy(isScanning = true, error = null)

        bluetoothManager.startAdvertising(username, userUuid)

        viewModelScope.launch {
            try {
                bluetoothManager.startScanning().collect { devices ->
                    println("Discovered devices: $devices")

                    val mergedDevices = devices.map { device ->
                        enrichedDevices[device.address] ?: device
                    }

                    _uiState.value = _uiState.value.copy(
                        devices = mergedDevices,
                        isScanning = true
                    )

                    enrichDevicesWithUserData(devices)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isScanning = false,
                    error = "Error scanning: ${e.message}"
                )
            }
        }
    }

    private fun enrichDevicesWithUserData(devices: List<BluetoothDevice>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isEnrichingData = true)

            devices.forEach { device ->
                if (!device.isEnriched && device.major != null && device.minor != null) {
                    val beaconHash = BeaconDataEncoder.decodeToHash(device.major, device.minor)

                    val result = beaconRepository.getUserByBeaconHash(
                        beaconHash = beaconHash,
                        rssi = device.rssi ?: -100
                    )

                    result.onSuccess { beaconUser ->
                        val enrichedDevice = device.copy(
                            username = beaconUser.userName,
                            fullName = "${beaconUser.name ?: ""} ${beaconUser.surName ?: ""}".trim(),
                            profilePhoto = beaconUser.profilePhoto,
                            description = beaconUser.description,
                            distance = beaconUser.distance,
                            isEnriched = true
                        )

                        enrichedDevices[device.address] = enrichedDevice

                        val updatedDevices = _uiState.value.devices.map {
                            if (it.address == device.address) enrichedDevice else it
                        }

                        _uiState.value = _uiState.value.copy(devices = updatedDevices)

                        logProximityEvent(beaconUser.userName, device.rssi ?: -100, beaconHash)
                    }.onFailure { error ->
                        println("Failed to enrich device ${device.address}: ${error.message}")
                    }
                }
            }

            _uiState.value = _uiState.value.copy(isEnrichingData = false)
        }
    }

    private fun logProximityEvent(discoveredUserName: String, rssi: Int, beaconHash: Int) {
        viewModelScope.launch {
            beaconRepository.logProximityEvent(
                discoveredUserName = discoveredUserName,
                rssi = rssi,
                beaconHash = beaconHash
            )
        }
    }

    fun stopScanning() {
        bluetoothManager.stopScanning()
        bluetoothManager.stopAdvertising()
        _uiState.value = _uiState.value.copy(isScanning = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun requestPermissions() {
        bluetoothManager.openBluetoothPermissionsSettings()
    }

    override fun onCleared() {
        super.onCleared()
        stopScanning()
    }
}
