package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BluetoothManager {
    fun startScanning(): Flow<List<BluetoothDevice>>
    fun stopScanning()
    fun startScanning2()
    fun stopScanning2()
    fun isBluetoothEnabled(): Flow<Boolean>
    val hasPermissions: StateFlow<Boolean>
    val isAdvertising: StateFlow<Boolean>
    val discoveredDevicesFlow: StateFlow<List<BluetoothDevice>>
    fun checkBluetoothPermissions(): Boolean
    fun openBluetoothPermissionsSettings()
    fun startAdvertising(userId: String)
    fun stopAdvertising()

    companion object {
        const val IBEACON_UUID = "E2C56DB5-DFFB-48D2-B060-D0F5A71096E0"
        const val IBEACON_IDENTIFIER = "com.talktome.beacon"

        fun isTalkToMeBeacon(deviceId: String?): Boolean {
            return IBEACON_UUID.equals(deviceId, ignoreCase = true)
        }
    }
}
