package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.CoreLocation.CLBeacon
import platform.CoreLocation.CLBeaconRegion
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.Foundation.NSError
import platform.Foundation.NSUUID
import platform.darwin.NSObject

class IOSBluetoothScanner(private val locationManager: CLLocationManager) : IBluetoothScanner {

    private val discoveredDevices = mutableMapOf<String, BluetoothDevice>()
    private val _discoveredDevicesFlow = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    override val discoveredDevicesFlow: StateFlow<List<BluetoothDevice>> = _discoveredDevicesFlow
    private var beaconRegion: CLBeaconRegion = CLBeaconRegion(
        proximityUUID = NSUUID(BluetoothManager.IBEACON_UUID),
        identifier = BluetoothManager.IBEACON_IDENTIFIER
    )

    private inner class LocationDelegate : NSObject(), CLLocationManagerDelegateProtocol {
        override fun locationManager(manager: CLLocationManager, didRangeBeacons: List<*>, inRegion: CLBeaconRegion) {
            println("Location manager range: ${didRangeBeacons.size}")
            didRangeBeacons.forEach { beacon ->
                val clBeacon = beacon as CLBeacon
                val major = clBeacon.major.intValue
                val minor = clBeacon.minor.intValue

                val hash = BeaconDataEncoder.decodeToHash(major, minor)
                val address = "${clBeacon.proximityUUID.UUIDString}-$major-$minor"

                if (!discoveredDevices.containsKey(address)) {
                    val device = BluetoothDevice(
                        name = "IOS beacon $address",
                        bluetoothAddress = address,
                        rssi = clBeacon.rssi.toInt(),
                        isPaired = false,
                        userUuid = hash.toString(),
                        major = major,
                        minor = minor,
                        proximityUUID = clBeacon.proximityUUID.UUIDString,
                        measuredPower = null,
                        bluetoothName = null,
                    )
                    discoveredDevices[address] = device
                    _discoveredDevicesFlow.value = discoveredDevices.values.toList()
                }
            }
        }

        override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
            println("Location manager failed: ${didFailWithError.localizedDescription}")
        }
    }

    private val delegate = LocationDelegate()

    init {
        //locationManager.requestWhenInUseAuthorization()
        locationManager.delegate = delegate
    }


    override fun startScanning() {
        discoveredDevices.clear()
        _discoveredDevicesFlow.value = emptyList()
        locationManager.startRangingBeaconsInRegion(beaconRegion)
    }

    override fun stopScanning() {
        locationManager.stopRangingBeaconsInRegion(beaconRegion)
    }
}