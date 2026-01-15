package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.MutableStateFlow
import platform.CoreBluetooth.CBManagerStatePoweredOn
import platform.CoreBluetooth.CBPeripheralManager
import platform.CoreBluetooth.CBPeripheralManagerDelegateProtocol
import platform.Foundation.NSError
import platform.darwin.NSObject

class CustomPeripheralDelegate : NSObject(), CBPeripheralManagerDelegateProtocol {

    val isAdvertising = MutableStateFlow(false)
    val isBluetoothEnabled = MutableStateFlow(false)

    override fun peripheralManagerDidStartAdvertising(peripheral: CBPeripheralManager, error: NSError?) {
        if (error != null) {
            println("Error starting beacon advertising: ${error.localizedDescription}")
            isAdvertising.value = false
        } else {
            println("iBeacon advertising started successfully ${peripheral.description}")
            isAdvertising.value = true
        }
    }

    override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
        isBluetoothEnabled.value = peripheral.isBluetoothPoweredOn()
        println("Peripheral manager state updated: ${peripheral.state} - Is on: ${peripheral.isBluetoothPoweredOn()}")
    }
}

fun CBPeripheralManager.isBluetoothPoweredOn(): Boolean {
    return this.state == CBManagerStatePoweredOn
}