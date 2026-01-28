package com.estebanl.talktomeappmobile.data.bluetooth

import android.content.Context
import android.location.LocationManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.altbeacon.beacon.Beacon
import org.altbeacon.beacon.BeaconManager
import org.altbeacon.beacon.BeaconParser
import org.altbeacon.beacon.RangeNotifier
import org.altbeacon.beacon.Region
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice as AppBluetoothDevice

class AndroidBluetoothScanner(private val context: Context) : IBluetoothScanner,RangeNotifier {

    companion object {
        const val TAG = "AndroidBluetoothScanner"
    }

    private val beaconManager: BeaconManager = BeaconManager.getInstanceForApplication(context)
    private val discoveredDevices = mutableMapOf<Long, AppBluetoothDevice>()
    private val _discoveredDevicesFlow = MutableStateFlow<List<AppBluetoothDevice>>(emptyList())
    override val discoveredDevicesFlow: StateFlow<List<AppBluetoothDevice>> = _discoveredDevicesFlow
    private var activeRegion: Region = Region("all-beacons-region-2", null, null, null)

    init {
        beaconManager.beaconParsers.clear()
        // iBeacon layout: m:2-3=0215 (Apple identifier), i:4-19 (UUID), i:20-21 (Major), i:22-23 (Minor), p:24-24 (Power)
        beaconManager.beaconParsers.add(BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24"))
        beaconManager.setEnableScheduledScanJobs(false)
        beaconManager.foregroundScanPeriod = 1100L
        beaconManager.foregroundBetweenScanPeriod = 0L
        beaconManager.backgroundScanPeriod = 1100L
        beaconManager.backgroundBetweenScanPeriod = 30000L  // 30 seconds
        beaconManager.addRangeNotifier(this)
        Log.d(TAG, "BeaconManager initialized - Parsers: ${beaconManager.beaconParsers.size}")
    }

    override fun startScanning() {

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val isLocationEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true

        if (!isLocationEnabled) {
            Log.e(TAG, "Location services are disabled. Beacons require location services.")
            _discoveredDevicesFlow.value = emptyList()
            return
        }

        discoveredDevices.clear()
        _discoveredDevicesFlow.value = emptyList()

        Log.d(TAG, "Starting iBeacon scan - Bluetooth: ON, Location: ON, Permissions: OK")
        Log.d(TAG, "Looking for beacons with UUID: ${IBluetoothManager.IBEACON_UUID}")

        beaconManager.startRangingBeacons(activeRegion)
        Log.d(TAG, "Beacon ranging started for region: ${activeRegion.uniqueId}")
    }

    override fun stopScanning() {
        Log.d(TAG, "Stopping beacon scanning")
        beaconManager.stopRangingBeacons(activeRegion)
    }

    override fun didRangeBeaconsInRegion(beacons: Collection<Beacon?>?, region: Region?) {
        if (beacons.isNullOrEmpty()) return
        Log.d(TAG, "Range notifier called with ${beacons.size} beacons")
        if (beacons.isNotEmpty()) {
            Log.d(TAG, "Did range beacons: ${beacons.size}")
            beacons.forEach { beacon ->
                if (beacon == null) return@forEach
                Log.d(TAG, "Beacon detected: UUID=${beacon.id1}, Major=${beacon.id2}, Minor=${beacon.id3}, RSSI=${beacon.rssi}, Distance=${beacon.distance}m")
                Log.d(TAG, "Full Beacon: $beacon")

                val major = beacon.id2.toInt()
                val minor = beacon.id3.toInt()
                if (major <= 0 || minor <= 0) return@forEach
                val hash = BeaconDataEncoder.decodeToHash(major, minor)

                if (!discoveredDevices.containsKey(hash)){
                    val device = AppBluetoothDevice(
                        name = "Unknown ($hash)",
                        bluetoothAddress = beacon.bluetoothAddress,
                        bluetoothName = beacon.bluetoothName,
                        rssi = beacon.rssi,
                        minor = minor,
                        major = major,
                        userHashId = hash,
                        proximityUUID = beacon.id1.toString(),
                        distance = "${beacon.distance}",
                    )
                    Log.d(TAG, "Device: $device")

                    discoveredDevices[hash] = device
                }
            }
            _discoveredDevicesFlow.value = discoveredDevices.values.toList()
        }
    }
}