package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.bluetooth.BeaconDataEncoder
import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import com.estebanl.talktomeappmobile.data.repository.ProfileRepository
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PeopleUiState(
    val devices: List<BluetoothDevice> = emptyList(),
    val isScanning: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val error: String? = null,
    val isEnrichingData: Boolean = false,
    val userName: String = "",
    val userUuid: String = "",
    val hashId: Long? = null,
    val major: Int? = null,
    val minor: Int? = null,
    val localHashId: Long? = null,
)

class UsersAroundViewModel(
    private val bluetoothManager: BluetoothManager,
    private val userPreferencesManager: UserPreferencesManager,
    private val profileRepository: ProfileRepository,
    private val logger: Logger,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PeopleUiState())
    val uiState: StateFlow<PeopleUiState> = _uiState.asStateFlow()

    private var myUsername: String? = null
    private var myUserUuid: String? = null
    private var userGenderId: String? = null
    private val enrichedDevices = mutableMapOf<String, BluetoothDevice>()

    init {

        viewModelScope.launch {
            userPreferencesManager.beaconData.collect {
                val userId = it.userId
                if (userId.isNullOrEmpty()){
                    _uiState.value = _uiState.value.copy(
                        error = "User information not available",
                        isScanning = false
                    )
                    return@collect
                }
                myUserUuid = userId
                myUsername = it.userName
                userGenderId = it.genderId
                val (major, minor) = BeaconDataEncoder.encodeUserUuid(userId)
                _uiState.value = _uiState.value.copy(
                    userUuid = userId,
                    userName = it.userName ?: "NO-USERNAME",
                    hashId = it.hashId,
                    major = major,
                    minor = minor,
                    localHashId = BeaconDataEncoder.decodeToHash(major, minor)
                )
            }
        }
        viewModelScope.launch {
            bluetoothManager.isBluetoothEnabled().collect { isEnabled ->
                _uiState.value = _uiState.value.copy(
                    isBluetoothEnabled = isEnabled,
                )
                println("Bluetooth enabled: $isEnabled")
                checkBluetoothStatus()
            }
        }
        viewModelScope.launch {
            bluetoothManager.hasPermissions.collect { hasPerms ->
                _uiState.value = _uiState.value.copy(
                    hasPermissions = hasPerms,
                )
                logger.d("UsersAroundViewModel","Permissions changed: $hasPerms")
            }
        }
    }


    private fun checkBluetoothStatus() {
        viewModelScope.launch {
            if (!_uiState.value.isBluetoothEnabled){
                bluetoothManager.isBluetoothEnabled().collect { isEnabled ->
                    _uiState.value = _uiState.value.copy(
                        isBluetoothEnabled = isEnabled,
                    )
                }
            }
        }
        val hasPermissions = bluetoothManager.requestBluetoothPermissions()
        _uiState.value = _uiState.value.copy(
            hasPermissions = hasPermissions,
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
                        enrichedDevices[device.bluetoothAddress] ?: device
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

                    val result = profileRepository.getProfilesByHashIds(listOf(beaconHash), userGenderId)


                    result.onSuccess { profiles ->
                        val beaconUser = profiles.firstOrNull()
                        if (beaconUser != null) {
                            val enrichedDevice = device.copy(
                                username = beaconUser.userName,
                                fullName = beaconUser.userName ?: "",
                                profilePhoto = beaconUser.profilePhoto,
                                description = beaconUser.description,
                                distance = null,
                                isEnriched = true
                            )

                            enrichedDevices[device.bluetoothAddress] = enrichedDevice

                            val updatedDevices = _uiState.value.devices.map {
                                if (it.bluetoothAddress == device.bluetoothAddress) enrichedDevice else it
                            }
                            _uiState.value = _uiState.value.copy(devices = updatedDevices)

                            logProximityEvent(beaconUser.userName, device.rssi ?: -100, beaconHash)
                        }
                    }.onFailure { error ->
                        val enrichedDevice = device.copy(username = "Unknow", isEnriched = true)
                        enrichedDevices[device.bluetoothAddress] = enrichedDevice
                        val updatedDevices = _uiState.value.devices.map {
                            if (it.bluetoothAddress == device.bluetoothAddress) enrichedDevice else it
                        }
                        _uiState.value = _uiState.value.copy(devices = updatedDevices)
                        println("Failed to enrich device ${device.bluetoothAddress}: ${error.message}")
                    }
                }
            }

            _uiState.value = _uiState.value.copy(isEnrichingData = false)
        }
    }

    private fun logProximityEvent(discoveredUserName: String?, rssi: Int, beaconHash: Long) {
        viewModelScope.launch {
            // TODO: Re-enable when beaconRepository is available
            // beaconRepository.logProximityEvent(
            //     discoveredUserName = discoveredUserName,
            //     rssi = rssi,
            //     beaconHash = beaconHash
            // )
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
