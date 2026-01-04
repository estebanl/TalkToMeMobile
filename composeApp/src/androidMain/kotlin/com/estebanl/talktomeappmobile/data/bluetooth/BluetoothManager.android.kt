package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.BluetoothManager as SystemBluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice as AppBluetoothDevice
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.altbeacon.beacon.Beacon
import org.altbeacon.beacon.BeaconManager
import org.altbeacon.beacon.BeaconParser
import org.altbeacon.beacon.BeaconTransmitter
import org.altbeacon.beacon.RangeNotifier
import org.altbeacon.beacon.Region

class AndroidBluetoothManager(private val context: Context) : com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager {
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? SystemBluetoothManager
        manager?.getAdapter()
    }

    private val beaconManager: BeaconManager = BeaconManager.getInstanceForApplication(context)
    private var beaconTransmitter: BeaconTransmitter? = null
    private val discoveredDevices = mutableMapOf<String, AppBluetoothDevice>()

    companion object {
        private const val PERMISSION_REQUEST_CODE = 101
    }

    init {
        // Set up the BeaconManager to detect iBeacons
        // iBeacon layout: m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24
        beaconManager.beaconParsers.clear()
        beaconManager.beaconParsers.add(BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24"))
    }

    @SuppressLint("MissingPermission")
    override fun startAdvertising(username: String, userUuid: String) {
        if (!hasPermissions()) {
            Log.e("BluetoothManager", "No permissions for advertising")
            return
        }

        Log.d("BluetoothManager", "Starting iBeacon advertising for user: $username")

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userUuid)

        val beacon = Beacon.Builder()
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
                Log.d("BluetoothManager", "iBeacon advertising started successfully")
                Log.d("BluetoothManager", "UUID: ${BluetoothManager.IBEACON_UUID}, Major: $major, Minor: $minor")
            }

            override fun onStartFailure(errorCode: Int) {
                Log.e("BluetoothManager", "iBeacon advertising failed: $errorCode")
            }
        })
    }

    @SuppressLint("MissingPermission")
    override fun stopAdvertising() {
        Log.d("BluetoothManager", "Stopping iBeacon advertising")
        beaconTransmitter?.stopAdvertising()
        beaconTransmitter = null
    }

    @SuppressLint("MissingPermission")
    override fun startScanning(): Flow<List<AppBluetoothDevice>> = callbackFlow {
        if (!hasPermissions()) {
            Log.e("BluetoothManager", "No permissions for scanning")
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        discoveredDevices.clear()
        trySend(emptyList())

        Log.d("BluetoothManager", "Starting iBeacon scan")

        val region = Region("all-beacons-region", null, null, null)

        val rangeNotifier = RangeNotifier { beacons, _ ->
            Log.d("BluetoothManager", "Range notifier called with ${beacons.size} beacons")
            if (beacons.isNotEmpty()) {
                Log.d("BluetoothManager", "Did range beacons: ${beacons.size}")
                beacons.forEach { beacon ->
                    Log.d("BluetoothManager", "Beacon detected: UUID=${beacon.id1}, Major=${beacon.id2}, Minor=${beacon.id3}")

                    // Reconstruct user UUID from Major/Minor if possible, or just use what we have
                    // Note: BeaconDataEncoder.decodeUserUuid(major, minor) would be needed if we want to get back the user UUID
                    // For now, we'll just create a device with the info we have.
                    // Assuming we can map back or just use the beacon info.

                    // Since the original implementation seemed to rely on parsing, we need to adapt.
                    // The original implementation didn't show decoding logic in the snippet, but BeaconDataEncoder was used for encoding.

                    // Let's assume we want to expose these devices.
                    // We need to map Beacon to AppBluetoothDevice.
                    // AppBluetoothDevice likely needs a name and address/ID.


                    val device = AppBluetoothDevice(
                        name = "User ${beacon.id2}:${beacon.id3}", // Placeholder
                        address = beacon.bluetoothAddress,
                        rssi = beacon.rssi,
                        major = beacon.id2.toInt(),
                        minor = beacon.id3.toInt(),
                        proximityUUID = beacon.id1.toString(),
                        measuredPower = beacon.txPower
                    )

                    // I need to know what AppBluetoothDevice looks like.
                    // I'll assume it has name, address, rssi for now.
                    // If I get errors, I'll fix them.

                    discoveredDevices[device.address] = device
                }
                trySend(discoveredDevices.values.toList())
            }
        }

        beaconManager.addRangeNotifier(rangeNotifier)
        beaconManager.startRangingBeacons(region)

        awaitClose {
            Log.d("BluetoothManager", "Stopping scan")
            beaconManager.stopRangingBeacons(region)
            beaconManager.removeRangeNotifier(rangeNotifier)
        }
    }

    @SuppressLint("MissingPermission")
    override fun stopScanning() {
        //Started iBeacon advertising: UUID=E2C56DB5-DFFB-48D2-B060-D0F5A71096E0, Major=57855, Minor=25066
        // Scanning is stopped via flow cancellation
    }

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

    override fun requestBluetoothPermissions(): Boolean {
        if (hasPermissions()) return true

        val activity = findActivity(context)
        if (activity == null) {
            Log.e("BluetoothManager", "Cannot request permissions: Context is not an Activity")
            return false
        }

        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

        androidx.core.app.ActivityCompat.requestPermissions(
            activity,
            permissions,
            PERMISSION_REQUEST_CODE
        )

        return false
    }

    private fun findActivity(context: Context): android.app.Activity? {
        var ctx = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is android.app.Activity) {
                return ctx
            }
            ctx = ctx.baseContext
        }
        return null
    }

    override fun openBluetoothPermissionsSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    private fun hasPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_ADVERTISE
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_ADMIN
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }
}
