package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.flow.Flow

interface BluetoothManager {
    fun startScanning(): Flow<List<BluetoothDevice>>
    fun stopScanning()
    fun isBluetoothEnabled(): Flow<Boolean>
    fun requestBluetoothPermissions(): Boolean
    fun openBluetoothPermissionsSettings()
    fun startAdvertising(username: String, userUuid: String)
    fun stopAdvertising()

    companion object {
        const val IBEACON_UUID = "E2C56DB5-DFFB-48D2-B060-D0F5A71096E0"
        const val IBEACON_IDENTIFIER = "com.talktome.beacon"

        @Deprecated("GATT service no longer used, transitioning to iBeacon")
        const val SERVICE_UUID = "6E400001-B5A3-F393-E0A9-E50E24DCCA9E"
        @Deprecated("GATT characteristic no longer used, transitioning to iBeacon")
        const val CHARACTERISTIC_UUID = "6E400002-B5A3-F393-E0A9-E50E24DCCA9E"
    }
}

expect fun createBluetoothManager(): BluetoothManager
