package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.bluetooth.BeaconDataEncoder
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothManager
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothAdvertiser
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothPermissions
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothScanner
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import com.estebanl.talktomeappmobile.data.repository.ProfileRepository
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class PeopleUiState(
    val devices: List<BluetoothDevice> = emptyList(),
    val isScanning: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val error: String? = null,
    val isEnrichingData: Boolean = false,
    val userName: String = "",
    val userId: String = "",
    val userGenderId: String = "",
    val hashId: Long? = null,
    val major: Int? = null,
    val minor: Int? = null,
    val localHashId: Long? = null,
)

class UsersAroundViewModel(
    private val bluetoothPermissions: IBluetoothPermissions,
    private val bluetoothScanner: IBluetoothScanner,
    private val bluetoothAdvertiser: IBluetoothAdvertiser,
    private val userPreferencesManager: UserPreferencesManager,
    private val profileRepository: ProfileRepository,
    private val logger: Logger,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PeopleUiState())
    val uiState: StateFlow<PeopleUiState> = _uiState.asStateFlow()
    private val enrichedDevices = mutableMapOf<Long, BluetoothDevice>()

    init {
        viewModelScope.launch {
            userPreferencesManager.beaconData.collect {
                if (it.userId.isNullOrEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        error = "User Id not available",
                        isScanning = false
                    )
                    return@collect
                }
                if (it.userName.isNullOrEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        error = "Username not available",
                        isScanning = false
                    )
                    return@collect
                }
                val (major, minor) = BeaconDataEncoder.encodeUserUuid(it.userId)
                _uiState.value = _uiState.value.copy(
                    userId = it.userId,
                    userName = it.userName,
                    hashId = it.hashId,
                    major = major,
                    minor = minor,
                    localHashId = BeaconDataEncoder.decodeToHash(major, minor)
                )
            }
        }
        viewModelScope.launch {
            bluetoothPermissions.isBluetoothEnabled.collect { isEnabled ->
                _uiState.value = _uiState.value.copy(
                    isBluetoothEnabled = isEnabled,
                    error = if (isEnabled) null else "Bluetooth is not enabled"
                )
                logger.d("UsersAroundViewModel", "Bluetooth isEnabled: $isEnabled")
            }
        }

        viewModelScope.launch {
            bluetoothPermissions.hasPermissions.collect { hasPerms ->
                _uiState.value = _uiState.value.copy(
                    hasPermissions = hasPerms,
                    error = if (hasPerms) null else "Bluetooth permissions not granted"
                )
                logger.d("UsersAroundViewModel", "Permissions changed: $hasPerms")
            }
        }

        viewModelScope.launch {
            combine(bluetoothPermissions.isBluetoothEnabled, bluetoothPermissions.hasPermissions,
                userPreferencesManager.beaconData) { isBluetoothEnabled, hasPermissions, userData ->
                isBluetoothEnabled && hasPermissions && !userData.userId.isNullOrEmpty()
            }.collect { isReady ->
                if (isReady){
                    logger.d("UsersAroundViewModel", "isReady: $isReady")
                    delay(1000)
                    //startAdvertising()
                }
            }
        }

        viewModelScope.launch {
            bluetoothScanner.discoveredDevicesFlow.collect { devices ->
                logger.d("UsersAroundViewModel", "Discovered devices: ${devices.size}")
                _uiState.value = _uiState.value.copy(devices = devices)
                enrichDevicesWithUserData(devices)
            }
        }
    }


    fun startAdvertising() {
        if (_uiState.value.userId.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                error = "User Id not available",
                isScanning = false
            )
            return
        }
        bluetoothAdvertiser.startAdvertising(_uiState.value.userId)
    }

    fun startScanning() {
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

        _uiState.value = _uiState.value.copy(isScanning = true, error = null)

        viewModelScope.launch {
            try {
                bluetoothScanner.startScanning()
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
                if (IBluetoothManager.isTalkToMeBeacon(device.proximityUUID) && !device.isEnriched) {

                    val result = profileRepository.getProfilesByHashIds(listOf(device.userHashId), _uiState.value.userGenderId)

                    result.onSuccess { profiles ->
                        val profileResponse = profiles.firstOrNull()
                        if (profileResponse != null) {
                            val enrichedDevice = device.copy(
                                username = profileResponse.username,
                                fullName = profileResponse.fullName,
                                profilePhotoUrl = profileResponse.profilePhotoUrl,
                                description = profileResponse.about,
                                userId = profileResponse.id,
                                distance = null,
                                isEnriched = true
                            )

                            enrichedDevices[device.userHashId] = enrichedDevice

                            val updatedDevices = _uiState.value.devices.map {
                                if (it.userHashId == device.userHashId) enrichedDevice else it
                            }
                            _uiState.value = _uiState.value.copy(devices = updatedDevices)
                        }
                    }.onFailure { error ->
                        val enrichedDevice = device.copy(username = "Unknown", fullName = "Unknown", isEnriched = true)
                        enrichedDevices[device.userHashId] = enrichedDevice
                        val updatedDevices = _uiState.value.devices.map {
                            if (it.userHashId == device.userHashId) enrichedDevice else it
                        }
                        _uiState.value = _uiState.value.copy(devices = updatedDevices)
                        logger.e(
                            "UsersAroundViewModel",
                            "Failed to enrich device ${device.userHashId}",
                            error
                        )
                    }
                }
            }

            _uiState.value = _uiState.value.copy(isEnrichingData = false)
        }
    }

    fun stopScanning() {
        bluetoothScanner.stopScanning()
        _uiState.value = _uiState.value.copy(isScanning = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun requestPermissions() {
        bluetoothPermissions.openPermissionsSettings()
    }

    fun checkPermissions() {
        bluetoothPermissions.checkPermissions()
    }

    override fun onCleared() {
        super.onCleared()
        stopScanning()
    }
}
