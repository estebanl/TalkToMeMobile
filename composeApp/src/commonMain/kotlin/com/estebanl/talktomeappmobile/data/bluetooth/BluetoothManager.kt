package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.flow.Flow

interface BluetoothManager {
    fun startScanning(): Flow<List<BluetoothDevice>>
    fun stopScanning()
    fun isBluetoothEnabled(): Boolean
    fun requestBluetoothPermissions(): Boolean
    fun openBluetoothPermissionsSettings()
    fun startAdvertising(username: String, userUuid: String)
    fun stopAdvertising()

    companion object {
        const val SERVICE_UUID = "6E400001-B5A3-F393-E0A9-E50E24DCCA9E"
        const val CHARACTERISTIC_UUID = "6E400002-B5A3-F393-E0A9-E50E24DCCA9E"
    }
}

expect fun createBluetoothManager(): BluetoothManager
