package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.CoreBluetooth.CBManagerStatePoweredOn
import platform.CoreBluetooth.CBPeripheralManager
import platform.CoreBluetooth.CBPeripheralManagerDelegateProtocol
import platform.CoreLocation.CLBeaconRegion
import platform.Foundation.NSError
import platform.Foundation.NSUUID
import platform.darwin.NSObject

class IOSBluetoothAdvertiser() : IBluetoothAdvertiser, NSObject(), CBPeripheralManagerDelegateProtocol {

    private val _isAdvertising = MutableStateFlow(false)
    override val isAdvertising: StateFlow<Boolean> = _isAdvertising
    private var peripheralManager: CBPeripheralManager = CBPeripheralManager(this, null)

    override fun startAdvertising(userId: String) {
        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userId)
        val uuid = NSUUID(BluetoothManager.IBEACON_UUID)
        val beaconRegion = CLBeaconRegion(
            proximityUUID = uuid,
            major = major.toUShort(),
            minor = minor.toUShort(),
            identifier = BluetoothManager.IBEACON_IDENTIFIER
        )

        @Suppress("UNCHECKED_CAST")
        val peripheralData = beaconRegion.peripheralDataWithMeasuredPower(null) as Map<Any?, *>
        peripheralManager.startAdvertising(peripheralData)
        println("Started iBeacon advertising: UUID=${BluetoothManager.IBEACON_UUID}, Major=$major, Minor=$minor")

    }

    override fun stopAdvertising() {
        peripheralManager.stopAdvertising()
        _isAdvertising.value = false
    }

    override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
        println("Peripheral manager state updated: ${peripheral.state} - Is on: ${peripheral.state == CBManagerStatePoweredOn}")
    }

    override fun peripheralManagerDidStartAdvertising(peripheral: CBPeripheralManager, error: NSError?) {
        if (error != null) {
            println("Error starting beacon advertising: ${error.localizedDescription}")
            _isAdvertising.value = false
        } else {
            println("iBeacon advertising started successfully $peripheral")
            _isAdvertising.value = true
        }
    }
}