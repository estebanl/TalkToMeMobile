package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.StateFlow
import platform.CoreBluetooth.CBPeripheralManager
import platform.CoreLocation.CLBeaconRegion
import platform.Foundation.NSUUID


//allowsBackgroundLocationUpdates = true
class IOSBluetoothAdvertiser(
    val peripheralManager: CBPeripheralManager,
    private val delegate: CustomPeripheralDelegate
) : IBluetoothAdvertiser {

    override val isAdvertising: StateFlow<Boolean> = delegate.isAdvertising

    override fun startAdvertising(userId: String) {
        if (isAdvertising.value) return
        if (!peripheralManager.isBluetoothPoweredOn()) return

        println("IOSBluetoothAdvertiser: ${delegate.isBluetoothEnabled.value}")
        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userId)
        val uuid = NSUUID(IBluetoothManager.IBEACON_UUID)
        val beaconRegion = CLBeaconRegion(
            proximityUUID = uuid,
            major = major.toUShort(),
            minor = minor.toUShort(),
            identifier = IBluetoothManager.IBEACON_IDENTIFIER
        )

        @Suppress("UNCHECKED_CAST")
        val peripheralData = beaconRegion.peripheralDataWithMeasuredPower(null) as Map<Any?, *>
        peripheralManager.startAdvertising(peripheralData)
        println("Started iBeacon advertising: UUID=${IBluetoothManager.IBEACON_UUID}, Major=$major, Minor=$minor")

    }

    override fun stopAdvertising() {
        peripheralManager.stopAdvertising()
        delegate.isAdvertising.value = false
    }
}