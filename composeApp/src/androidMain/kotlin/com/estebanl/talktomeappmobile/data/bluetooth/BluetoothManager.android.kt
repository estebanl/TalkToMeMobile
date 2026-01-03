package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager as SystemBluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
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
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

class AndroidBluetoothManager(private val context: Context) : com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager {
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? SystemBluetoothManager
        manager?.getAdapter()
    }

    private val discoveredDevices = mutableMapOf<String, AppBluetoothDevice>()
    private var advertiseCallback: AdvertiseCallback? = null
    private var currentUsername: String? = null
    private var currentUserUuid: String? = null

    @SuppressLint("MissingPermission")
    override fun startAdvertising(username: String, userUuid: String) {
        if (!hasPermissions()) {
            Log.e("BluetoothManager", "No permissions for advertising")
            return
        }

        currentUsername = username
        currentUserUuid = userUuid

        Log.d("BluetoothManager", "Starting iBeacon advertising for user: $username")

        val advertiser = bluetoothAdapter?.bluetoothLeAdvertiser
        if (advertiser == null) {
            Log.e("BluetoothManager", "BLE advertiser not available")
            return
        }

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userUuid)
        val iBeaconData = createIBeaconManufacturerData(
            uuid = UUID.fromString(BluetoothManager.IBEACON_UUID),
            major = major,
            minor = minor,
            txPower = -59
        )

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setConnectable(false)
            .setTimeout(0)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
            .build()

        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(false)
            .setIncludeTxPowerLevel(false)
            .addManufacturerData(0x004C, iBeaconData)
            .build()

        advertiseCallback = object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                Log.d("BluetoothManager", "iBeacon advertising started successfully")
                Log.d("BluetoothManager", "UUID: ${BluetoothManager.IBEACON_UUID}, Major: $major, Minor: $minor")
            }

            override fun onStartFailure(errorCode: Int) {
                Log.e("BluetoothManager", "iBeacon advertising failed: $errorCode")
            }
        }

        advertiser.startAdvertising(settings, data, advertiseCallback)
    }

    private fun createIBeaconManufacturerData(uuid: UUID, major: Int, minor: Int, txPower: Int): ByteArray {
        val buffer = ByteBuffer.allocate(23)
        buffer.order(ByteOrder.BIG_ENDIAN)

        buffer.put(0x02.toByte())
        buffer.put(0x15.toByte())

        buffer.putLong(uuid.mostSignificantBits)
        buffer.putLong(uuid.leastSignificantBits)

        buffer.putShort(major.toShort())
        buffer.putShort(minor.toShort())

        buffer.put(txPower.toByte())

        return buffer.array()
    }

    @SuppressLint("MissingPermission")
    override fun stopAdvertising() {
        Log.d("BluetoothManager", "Stopping iBeacon advertising")
        if (hasPermissions()) {
            advertiseCallback?.let {
                bluetoothAdapter?.bluetoothLeAdvertiser?.stopAdvertising(it)
                advertiseCallback = null
                Log.d("BluetoothManager", "iBeacon advertising stopped")
            }
        }
        currentUsername = null
        currentUserUuid = null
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

        val scanner = bluetoothAdapter?.bluetoothLeScanner
        if (scanner == null) {
            Log.e("BluetoothManager", "BLE scanner not available")
            close()
            return@callbackFlow
        }

        Log.d("BluetoothManager", "Starting iBeacon scan")

        val scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                result?.let { scanResult ->
                    val device = scanResult.device
                    val address = device.address

                    if (discoveredDevices.containsKey(address)) {
                        return
                    }

                    val manufacturerData = scanResult.scanRecord?.getManufacturerSpecificData(0x004C)
                    if (manufacturerData != null && manufacturerData.size >= 23) {
                        val beaconData = parseIBeaconData(manufacturerData)
                        if (beaconData != null) {
                            val (uuid, major, minor, txPower) = beaconData

                            if (uuid.equals(BluetoothManager.IBEACON_UUID, ignoreCase = true)) {
                                Log.d("BluetoothManager", "Found iBeacon: $address, Major: $major, Minor: $minor, RSSI: ${scanResult.rssi}")

                                val hash = BeaconDataEncoder.decodeToHash(major, minor)

                                val appDevice = AppBluetoothDevice(
                                    name = "TalkToMe User",
                                    address = address,
                                    rssi = scanResult.rssi,
                                    isPaired = false,
                                    username = null,
                                    userUuid = hash.toString(),
                                    major = major,
                                    minor = minor,
                                    proximityUUID = uuid,
                                    measuredPower = txPower
                                )

                                discoveredDevices[address] = appDevice
                                Log.d("BluetoothManager", "Added iBeacon device: $address with hash: $hash")
                                trySend(discoveredDevices.values.toList())
                            }
                        }
                    }
                }
            }

            override fun onBatchScanResults(results: MutableList<ScanResult>?) {
                Log.d("BluetoothManager", "Batch scan results: ${results?.size ?: 0} devices")
                results?.forEach { result ->
                    onScanResult(ScanSettings.CALLBACK_TYPE_ALL_MATCHES, result)
                }
            }

            override fun onScanFailed(errorCode: Int) {
                Log.e("BluetoothManager", "Scan failed: $errorCode")
            }
        }

        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            .setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
            .setNumOfMatches(ScanSettings.MATCH_NUM_MAX_ADVERTISEMENT)
            .setReportDelay(0)
            .build()

        Log.d("BluetoothManager", "Starting scan with settings")
        scanner.startScan(null, scanSettings, scanCallback)

        awaitClose {
            Log.d("BluetoothManager", "Stopping scan")
            scanner.stopScan(scanCallback)
        }
    }

    private fun parseIBeaconData(data: ByteArray): Beacon? {
        if (data.size < 23) return null

        val buffer = ByteBuffer.wrap(data)
        buffer.order(ByteOrder.BIG_ENDIAN)

        val type = buffer.get()
        val length = buffer.get()

        if (type.toInt() != 0x02 || length.toInt() != 0x15) return null

        val uuidBytes = ByteArray(16)
        buffer.get(uuidBytes)
        val uuid = UUID.nameUUIDFromBytes(uuidBytes)

        val major = buffer.short.toInt() and 0xFFFF
        val minor = buffer.short.toInt() and 0xFFFF
        val txPower = buffer.get().toInt()

        return Beacon(uuid.toString(), major, minor, txPower)
    }

    private data class Beacon(
        val uuid: String,
        val major: Int,
        val minor: Int,
        val txPower: Int
    )

    @SuppressLint("MissingPermission")
    override fun stopScanning() {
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
        return hasPermissions()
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

actual fun createBluetoothManager(): com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager {
    throw IllegalStateException("Context required for Android. Use AndroidBluetoothManager(context) instead")
}
