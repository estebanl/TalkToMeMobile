package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.flow.Flow

interface BluetoothManager {
    fun startScanning(): Flow<List<BluetoothDevice>>
    fun stopScanning()
    fun isBluetoothEnabled(): Boolean
    fun requestBluetoothPermissions(): Boolean
}

expect fun createBluetoothManager(): BluetoothManager

