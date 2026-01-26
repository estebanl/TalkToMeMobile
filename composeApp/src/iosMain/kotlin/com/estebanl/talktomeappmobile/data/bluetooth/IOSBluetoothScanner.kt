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

    private val discoveredDevices = mutableMapOf<Long, BluetoothDevice>()
    private val _discoveredDevicesFlow = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    override val discoveredDevicesFlow: StateFlow<List<BluetoothDevice>> = _discoveredDevicesFlow
    private var beaconRegion: CLBeaconRegion = CLBeaconRegion(
        proximityUUID = NSUUID(IBluetoothManager.IBEACON_UUID),
        identifier = IBluetoothManager.IBEACON_IDENTIFIER
    )

    private inner class LocationDelegate : NSObject(), CLLocationManagerDelegateProtocol {
        override fun locationManager(manager: CLLocationManager, didRangeBeacons: List<*>, inRegion: CLBeaconRegion) {
            println("Location manager range: ${didRangeBeacons.size}")
            didRangeBeacons.forEach { beacon ->
                val clBeacon = beacon as CLBeacon

                println("Beacon detected: UUID=${beacon.proximityUUID.UUIDString}, Major=${beacon.major.intValue}, Minor=${beacon.minor.intValue}, RSSI=${beacon.rssi.toInt()}, Distance=${beacon.accuracy.toInt()}m")
                println("Full Beacon: $beacon")

                val major = clBeacon.major.intValue
                val minor = clBeacon.minor.intValue
                if (major <= 0 || minor <= 0) return@forEach
                val hash = BeaconDataEncoder.decodeToHash(major, minor)

                if (!discoveredDevices.containsKey(hash)) {
                    val device = BluetoothDevice(
                        name = "Unknown ($hash)",
                        bluetoothAddress = clBeacon.UUID.UUIDString,
                        bluetoothName = "Unknown",
                        rssi = clBeacon.rssi.toInt(),
                        minor = minor,
                        major = major,
                        userHashId = hash,
                        proximityUUID = clBeacon.proximityUUID.UUIDString,
                        distance = "${clBeacon.accuracy} ${clBeacon.proximity.value}"
                    )
                    discoveredDevices[hash] = device
                }
            }
            _discoveredDevicesFlow.value = discoveredDevices.values.toList()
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