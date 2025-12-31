package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PeopleUiState(
    val devices: List<BluetoothDevice> = emptyList(),
    val isScanning: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val error: String? = null
)

class UsersAroundViewModel(
    private val bluetoothManager: BluetoothManager,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PeopleUiState())
    val uiState: StateFlow<PeopleUiState> = _uiState.asStateFlow()

    private var myUsername: String? = null
    private var myUserUuid: String? = null

    init {
        viewModelScope.launch {
            userPreferencesManager.userName.collect { userName ->
                myUsername = userName
            }
        }
        viewModelScope.launch {
            userPreferencesManager.fcmToken.collect { fcmToken ->
                myUserUuid = fcmToken
            }
        }
    }


    private fun checkBluetoothStatus() {
        val isEnabled = bluetoothManager.isBluetoothEnabled()
        val hasPermissions = bluetoothManager.requestBluetoothPermissions()
        _uiState.value = _uiState.value.copy(
            isBluetoothEnabled = isEnabled,
            hasPermissions = hasPermissions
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
                isScanning = false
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

                    println("Devices****************: $devices")

                    _uiState.value = _uiState.value.copy(
                        devices = devices,
                        isScanning = true
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isScanning = false,
                    error = "Error scanning: ${e.message}"
                )
            }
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
