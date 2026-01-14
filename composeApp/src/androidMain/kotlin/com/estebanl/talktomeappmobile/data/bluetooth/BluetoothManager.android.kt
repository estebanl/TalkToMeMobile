package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import org.altbeacon.beacon.Beacon
import org.altbeacon.beacon.BeaconManager
import org.altbeacon.beacon.BeaconParser
import org.altbeacon.beacon.BeaconTransmitter
import org.altbeacon.beacon.RangeNotifier
import org.altbeacon.beacon.Region
import android.bluetooth.BluetoothManager as SystemBluetoothManager
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice as AppBluetoothDevice

/**
 * Manages Bluetooth beacon functionality on Android.
 *
 * This class handles two main tasks:
 * 1. Broadcasting: Makes this device visible as a beacon to nearby devices
 * 2. Scanning: Detects other nearby devices that are broadcasting as beacons
 *
 * Uses iBeacon format with:
 * - UUID: Shared identifier for all app users (like a "country" - identifies your entire beacon network)
 * - Major: First part of user identification (like a "city" - identifies a group of beacons)
 * - Minor: Second part of user identification (like a "street" - identifies a specific beacon)
 *
 * Think of it like an address system:
 * - UUID = Country (same for all users of this app)
 * - Major = City (unique part 1 of each user's ID)
 * - Minor = Street (unique part 2 of each user's ID)
 */
class AndroidBluetoothManager(private val context: Context) : com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager {

    companion object {
        const val TAG = "BluetoothManager"
    }

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? SystemBluetoothManager
        manager?.adapter
    }

    private val beaconManager: BeaconManager = BeaconManager.getInstanceForApplication(context)
    private var beaconTransmitter: BeaconTransmitter? = null
    private val discoveredDevices = mutableMapOf<String, AppBluetoothDevice>()
    private val discoveredDevices2 = mutableMapOf<String, AppBluetoothDevice>()

    private val _hasPermissions = MutableStateFlow(checkPermissions())
    override val hasPermissions: StateFlow<Boolean> = _hasPermissions

    private val _isAdvertising = MutableStateFlow(false)
    override val isAdvertising: StateFlow<Boolean> = _isAdvertising

    private val _discoveredDevicesFlow = MutableStateFlow<List<AppBluetoothDevice>>(emptyList())
    override val discoveredDevicesFlow: StateFlow<List<AppBluetoothDevice>> = _discoveredDevicesFlow

    private var activeRegion: Region = Region("all-beacons-region-2", null, null, null)
    private var activeRangeNotifier: RangeNotifier? = null

    init {
        beaconManager.beaconParsers.clear()
        // iBeacon layout: m:2-3=0215 (Apple identifier), i:4-19 (UUID), i:20-21 (Major), i:22-23 (Minor), p:24-24 (Power)
        beaconManager.beaconParsers.add(BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24"))

        beaconManager.setEnableScheduledScanJobs(false)
        beaconManager.foregroundScanPeriod = 1100L
        beaconManager.foregroundBetweenScanPeriod = 0L
        beaconManager.backgroundScanPeriod = 1100L
        beaconManager.backgroundBetweenScanPeriod = 30000L  // 30 seconds

        Log.d(TAG, "BeaconManager initialized - Parsers: ${beaconManager.beaconParsers.size}")
    }

    /**
     * Starts broadcasting this device as a beacon.
     * Encodes the user's UUID into Major/Minor values so other devices can identify them.
     */
    override fun startAdvertising(userId: String) {

        if (isAdvertising.value){
            Log.e(TAG, "Already advertising")
            return
        }

        if (!hasPermissions.value) {
            Log.e(TAG, "No permissions for advertising")
            return
        }

        Log.d(TAG, "Starting iBeacon advertising for user: $userId")

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userId)

        val beacon = Beacon.Builder()
            .setBluetoothName("TalkToMe User")
            .setId1(BluetoothManager.IBEACON_UUID)
            .setId2(major.toString())
            .setId3(minor.toString())
            .setManufacturer(0x004C) // Apple Inc.
            .setTxPower(-59)
            .setDataFields(listOf(0L))
            .build()

        val beaconParser = BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24")
        beaconTransmitter = BeaconTransmitter(context, beaconParser)

        beaconTransmitter?.startAdvertising(beacon, object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                Log.d(TAG, "iBeacon advertising started successfully")
                Log.d(TAG, "UUID: ${BluetoothManager.IBEACON_UUID}, Major: $major, Minor: $minor")
                _isAdvertising.value = true
            }

            override fun onStartFailure(errorCode: Int) {
                Log.e(TAG, "iBeacon advertising failed: $errorCode")
                _isAdvertising.value = false
            }
        })
    }

    /**
     * Stops broadcasting this device as a beacon.
     */
    override fun stopAdvertising() {
        Log.d(TAG, "Stopping iBeacon advertising")
        beaconTransmitter?.stopAdvertising()
        beaconTransmitter = null
        _isAdvertising.value = false
    }

    /**
     * Starts scanning for nearby beacons.
     * Returns a Flow that emits lists of discovered devices.
     * Requires Bluetooth and Location to be enabled.
     */
    override fun startScanning(): Flow<List<AppBluetoothDevice>> = callbackFlow {
        if (!hasPermissions.value) {
            Log.e(TAG, "No permissions for scanning")
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        if (bluetoothAdapter?.isEnabled != true) {
            Log.e(TAG, "Bluetooth is not enabled")
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
        val isLocationEnabled = locationManager?.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) == true ||
                locationManager?.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER) == true

        if (!isLocationEnabled) {
            Log.e(TAG, "Location services are disabled. Beacons require location services.")
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        discoveredDevices.clear()
        trySend(emptyList())

        Log.d(TAG, "Starting iBeacon scan - Bluetooth: ON, Location: ON, Permissions: OK")
        Log.d(TAG, "Looking for beacons with UUID: ${BluetoothManager.IBEACON_UUID}")

        // Start the background scanning service
        val serviceIntent = Intent(context, BeaconScanService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        val region = Region("all-beacons-region", null, null, null)

        val rangeNotifier = RangeNotifier { beacons, _ ->
            Log.d(TAG, "Range notifier called with ${beacons.size} beacons")
            if (beacons.isNotEmpty()) {
                Log.d(TAG, "Did range beacons: ${beacons.size}")
                beacons.forEach { beacon ->
                    Log.d(TAG, "Beacon detected: UUID=${beacon.id1}, Major=${beacon.id2}, Minor=${beacon.id3}, RSSI=${beacon.rssi}, Distance=${beacon.distance}m")
                    Log.d(TAG, "Full Beacon: $beacon")

                    val device = AppBluetoothDevice(
                        name = "User ${beacon.id2}:${beacon.id3}",
                        bluetoothAddress = beacon.bluetoothAddress,
                        bluetoothName = beacon.bluetoothName,
                        rssi = beacon.rssi,
                        major = beacon.id2.toInt(),
                        minor = beacon.id3.toInt(),
                        proximityUUID = beacon.id1.toString(),
                        measuredPower = beacon.txPower,
                        distance = "${beacon.distance}"
                    )
                    Log.d(TAG, "Device: $device")

                    discoveredDevices[device.bluetoothAddress] = device
                }
                trySend(discoveredDevices.values.toList())
            }
        }

        beaconManager.addRangeNotifier(rangeNotifier)
        beaconManager.startRangingBeacons(region)
        Log.d(TAG, "Beacon ranging started for region: ${region.uniqueId}")

        awaitClose {
            Log.d(TAG, "Stopping scan")
            beaconManager.stopRangingBeacons(region)
            beaconManager.removeRangeNotifier(rangeNotifier)
        }
    }

    override fun stopScanning() {
        Log.d(TAG, "Stopping beacon scanning")
        // Stop the background scanning service
        val serviceIntent = Intent(context, BeaconScanService::class.java)
        context.stopService(serviceIntent)
    }

    override fun startScanning2() {
        if (!hasPermissions.value) {
            Log.e(TAG, "No permissions for scanning")
            _discoveredDevicesFlow.value = emptyList()
            return
        }

        if (bluetoothAdapter?.isEnabled != true) {
            Log.e(TAG, "Bluetooth is not enabled")
            _discoveredDevicesFlow.value = emptyList()
            return
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
        val isLocationEnabled = locationManager?.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) == true ||
                locationManager?.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER) == true

        if (!isLocationEnabled) {
            Log.e(TAG, "Location services are disabled. Beacons require location services.")
            _discoveredDevicesFlow.value = emptyList()
            return
        }

        discoveredDevices2.clear()
        _discoveredDevicesFlow.value = emptyList()

        Log.d(TAG, "Starting iBeacon scan - Bluetooth: ON, Location: ON, Permissions: OK")
        Log.d(TAG, "Looking for beacons with UUID: ${BluetoothManager.IBEACON_UUID}")

        val serviceIntent = Intent(context, BeaconScanService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        val rangeNotifier = RangeNotifier { beacons, _ ->
            Log.d(TAG, "Range notifier called with ${beacons.size} beacons")
            if (beacons.isNotEmpty()) {
                Log.d(TAG, "Did range beacons: ${beacons.size}")
                beacons.forEach { beacon ->
                    Log.d(TAG, "Beacon detected: UUID=${beacon.id1}, Major=${beacon.id2}, Minor=${beacon.id3}, RSSI=${beacon.rssi}, Distance=${beacon.distance}m")
                    Log.d(TAG, "Full Beacon: $beacon")

                    val device = AppBluetoothDevice(
                        name = "User ${beacon.id2}:${beacon.id3}",
                        bluetoothAddress = beacon.bluetoothAddress,
                        bluetoothName = beacon.bluetoothName,
                        rssi = beacon.rssi,
                        major = beacon.id2.toInt(),
                        minor = beacon.id3.toInt(),
                        proximityUUID = beacon.id1.toString(),
                        measuredPower = beacon.txPower,
                        distance = "${beacon.distance}"
                    )
                    Log.d(TAG, "Device: $device")

                    discoveredDevices2[device.bluetoothAddress] = device
                }
                _discoveredDevicesFlow.value = discoveredDevices2.values.toList()
            }
        }

        activeRangeNotifier = rangeNotifier
        beaconManager.addRangeNotifier(rangeNotifier)
        beaconManager.startRangingBeacons(activeRegion)
        Log.d(TAG, "Beacon ranging started for region: ${activeRegion.uniqueId}")
    }

    override fun stopScanning2() {
        Log.d(TAG, "Stopping beacon scanning (startScanning2)")

        activeRegion.let { region ->
            beaconManager.stopRangingBeacons(region)
        }

        activeRangeNotifier?.let { notifier ->
            beaconManager.removeRangeNotifier(notifier)
        }

        activeRangeNotifier = null

        val serviceIntent = Intent(context, BeaconScanService::class.java)
        context.stopService(serviceIntent)
    }

    /**
     * Returns a Flow that emits true when Bluetooth is enabled, false when disabled.
     */
    override fun isBluetoothEnabled(): Flow<Boolean> = callbackFlow {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    trySend(state == BluetoothAdapter.STATE_ON)
                }
            }
        }

        val filter = android.content.IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        context.registerReceiver(receiver, filter)

        // Emit initial state
        trySend(bluetoothAdapter?.isEnabled == true)

        awaitClose {
            context.unregisterReceiver(receiver)
        }
    }

    /**
     * Checks if all required Bluetooth permissions are granted.
     */
    override fun checkBluetoothPermissions(): Boolean {
        _hasPermissions.value = checkPermissions()
        return hasPermissions.value
    }

    /**
     * Opens the app settings screen where users can grant Bluetooth permissions.
     */
    override fun openBluetoothPermissionsSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    /**
     * Checks if all required Bluetooth and Location permissions are granted.
     * Different permissions are required for Android 12+ (API 31+) vs older versions.
     */
    private fun checkPermissions(): Boolean {
        val basePermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_ADMIN) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }

        val backgroundLocation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
        } else {
            true  // Not required for older versions
        }
        Log.d(TAG, "Base permissions: $basePermissions, Background location: $backgroundLocation")
        return basePermissions && backgroundLocation
    }
}
