package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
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
    private val bluetoothManager: BluetoothManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PeopleUiState())
    val uiState: StateFlow<PeopleUiState> = _uiState.asStateFlow()

    // TODO: Get these from a User Repository
    private val myUsername = "User-${(1000..9999).random()}"
    private val myUserUuid = "UUID-${(1000..9999).random()}"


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

        _uiState.value = _uiState.value.copy(isScanning = true, error = null)

        // Start Advertising as well
        bluetoothManager.startAdvertising(myUsername, myUserUuid)

        viewModelScope.launch {
            try {
                bluetoothManager.startScanning().collect { devices ->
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
