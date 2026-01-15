package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.flow.StateFlow

interface IBluetoothScanner {
    fun startScanning()
    fun stopScanning()
    val discoveredDevicesFlow: StateFlow<List<BluetoothDevice>>
}

