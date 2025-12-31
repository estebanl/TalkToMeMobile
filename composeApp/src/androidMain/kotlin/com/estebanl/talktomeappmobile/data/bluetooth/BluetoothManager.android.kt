package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothManager as SystemBluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.ParcelUuid
import android.provider.Settings
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice as AppBluetoothDevice
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID
import java.nio.charset.Charset

class AndroidBluetoothManager(private val context: Context) : com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager {
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? SystemBluetoothManager
        manager?.getAdapter()
    }

    private val discoveredDevices = mutableMapOf<String, AppBluetoothDevice>()
    private val connectingDevices = mutableSetOf<String>()
    private val activeConnections = mutableMapOf<String, BluetoothGatt>()
    private var gattServer: BluetoothGattServer? = null
    private var advertiseCallback: AdvertiseCallback? = null

    @SuppressLint("MissingPermission")
    override fun startAdvertising(username: String, userUuid: String) {
        if (!hasPermissions()) {
            Log.e("BluetoothManager", "No permissions for advertising")
            return
        }

        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? SystemBluetoothManager
        if (manager == null) {
            Log.e("BluetoothManager", "BluetoothManager not available")
            return
        }

        Log.d("BluetoothManager", "Starting advertising for user: $username")

        gattServer = manager.openGattServer(context, object : BluetoothGattServerCallback() {
            override fun onServiceAdded(status: Int, service: BluetoothGattService?) {
                Log.d("BluetoothManager", "Service added: status=$status, uuid=${service?.uuid}")
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    // Start advertising after service is successfully added
                    startBleAdvertising()
                } else {
                    Log.e("BluetoothManager", "Failed to add service: status=$status")
                }
            }

            override fun onCharacteristicReadRequest(
                device: BluetoothDevice?,
                requestId: Int,
                offset: Int,
                characteristic: BluetoothGattCharacteristic?
            ) {
                Log.d("BluetoothManager", "Characteristic read request from ${device?.address}, offset=$offset")
                if (characteristic?.uuid == UUID.fromString(BluetoothManager.CHARACTERISTIC_UUID)) {
                    val value = "$username|$userUuid".toByteArray(Charset.forName("UTF-8"))
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)
                    Log.d("BluetoothManager", "Sent data: $username|$userUuid to ${device?.address}")
                } else {
                    Log.e("BluetoothManager", "Wrong characteristic UUID: ${characteristic?.uuid}")
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_FAILURE, offset, null)
                }
            }
        })

        val service = BluetoothGattService(
            UUID.fromString(BluetoothManager.SERVICE_UUID),
            BluetoothGattService.SERVICE_TYPE_PRIMARY
        )

        val characteristic = BluetoothGattCharacteristic(
            UUID.fromString(BluetoothManager.CHARACTERISTIC_UUID),
            BluetoothGattCharacteristic.PROPERTY_READ,
            BluetoothGattCharacteristic.PERMISSION_READ
        )

        service.addCharacteristic(characteristic)
        Log.d("BluetoothManager", "Adding service to GATT server")
        gattServer?.addService(service)
        // Advertising will start in onServiceAdded callback
    }

    @SuppressLint("MissingPermission")
    private fun startBleAdvertising() {
        Log.d("BluetoothManager", "Starting BLE advertising")

        val advertiser = bluetoothAdapter?.bluetoothLeAdvertiser
        if (advertiser == null) {
            Log.e("BluetoothManager", "BLE advertiser not available")
            return
        }

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setConnectable(true)
            .setTimeout(0)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
            .build()

        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(false)
            .setIncludeTxPowerLevel(false)
            .addServiceUuid(ParcelUuid(UUID.fromString(BluetoothManager.SERVICE_UUID)))
            .build()

        advertiseCallback = object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                Log.d("BluetoothManager", "Advertising started successfully")
            }

            override fun onStartFailure(errorCode: Int) {
                Log.e("BluetoothManager", "Advertising failed: $errorCode")
            }
        }

        advertiser.startAdvertising(settings, data, advertiseCallback)
    }

    @SuppressLint("MissingPermission")
    override fun stopAdvertising() {
        Log.d("BluetoothManager", "Stopping advertising")
        if (hasPermissions()) {
            advertiseCallback?.let {
                bluetoothAdapter?.bluetoothLeAdvertiser?.stopAdvertising(it)
                advertiseCallback = null
                Log.d("BluetoothManager", "Advertising stopped")
            }
            gattServer?.close()
            gattServer = null
            Log.d("BluetoothManager", "GATT server closed")
        }
    }

    @SuppressLint("MissingPermission", "ObsoleteSdkInt")
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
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

        Log.d("BluetoothManager", "Starting BLE scan")

        val scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                result?.let { scanResult ->
                    val device = scanResult.device
                    val address = device.address

                    println("Scan result ******** $scanResult")

                    if (discoveredDevices.containsKey(address)) {
                        Log.d("BluetoothManager", "Device $address already discovered, skipping")
                        return
                    }

                    if (connectingDevices.contains(address)) {
                        Log.d("BluetoothManager", "Already connecting to $address, skipping")
                        return
                    }

                    Log.d("BluetoothManager", "Found device: $address, RSSI: ${scanResult.rssi}")

                    connectingDevices.add(address)
                    Log.d("BluetoothManager", "Connecting to device: $address")

                    device.connectGatt(context, false, object : BluetoothGattCallback() {
                        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
                            Log.d("BluetoothManager", "Connection state changed for $address: status=$status, newState=$newState")

                            if (status == 133) {
                                Log.e("BluetoothManager", "GATT_ERROR (133) for $address - connection failed")
                                connectingDevices.remove(address)
                                activeConnections.remove(address)
                                gatt?.close()
                                return
                            }

                            if (status != BluetoothGatt.GATT_SUCCESS) {
                                Log.e("BluetoothManager", "Connection failed for $address with status: $status")
                                connectingDevices.remove(address)
                                activeConnections.remove(address)
                                gatt?.close()
                                return
                            }

                            if (newState == BluetoothProfile.STATE_CONNECTED) {
                                Log.d("BluetoothManager", "Connected to $address, discovering services")
                                activeConnections[address] = gatt!!
                                gatt.discoverServices()
                            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                                Log.d("BluetoothManager", "Disconnected from $address")
                                connectingDevices.remove(address)
                                activeConnections.remove(address)
                                gatt?.close()
                            }
                        }

                        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
                            Log.d("BluetoothManager", "Services discovered for $address: status=$status")
                            if (status == BluetoothGatt.GATT_SUCCESS) {
                                // Log all discovered services for debugging
                                gatt?.services?.forEach { service ->
                                    Log.d("BluetoothManager", "Service: ${service.uuid}")
                                    service.characteristics.forEach { char ->
                                        Log.d("BluetoothManager", "  Characteristic: ${char.uuid}, properties: ${char.properties}")
                                    }
                                }

                                val service = gatt?.getService(UUID.fromString(BluetoothManager.SERVICE_UUID))
                                if (service == null) {
                                    Log.e("BluetoothManager", "Service not found on $address")
                                    connectingDevices.remove(address)
                                    activeConnections.remove(address)
                                    gatt?.disconnect()
                                    return
                                }

                                val characteristic = service.getCharacteristic(UUID.fromString(BluetoothManager.CHARACTERISTIC_UUID))
                                if (characteristic != null) {
                                    Log.d("BluetoothManager", "Found characteristic on $address, properties: ${characteristic.properties}")
                                    Log.d("BluetoothManager", "Reading characteristic from $address")

                                    val readResult = gatt.readCharacteristic(characteristic)
                                    Log.d("BluetoothManager", "Read characteristic result: $readResult")

                                    if (!readResult) {
                                        Log.e("BluetoothManager", "Failed to initiate characteristic read for $address")
                                        connectingDevices.remove(address)
                                        activeConnections.remove(address)
                                        gatt?.disconnect()
                                    }
                                } else {
                                    Log.e("BluetoothManager", "Characteristic not found on $address")
                                    connectingDevices.remove(address)
                                    activeConnections.remove(address)
                                    gatt?.disconnect()
                                }
                            } else {
                                Log.e("BluetoothManager", "Service discovery failed for $address")
                                connectingDevices.remove(address)
                                activeConnections.remove(address)
                                gatt?.disconnect()
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onCharacteristicRead(
                            gatt: BluetoothGatt?,
                            characteristic: BluetoothGattCharacteristic?,
                            status: Int
                        ) {
                            Log.d("BluetoothManager", "Characteristic read (deprecated) for $address: status=$status")
                            if (status == BluetoothGatt.GATT_SUCCESS && characteristic != null) {
                                processCharacteristicValue(characteristic.value, scanResult.rssi, address)
                            } else {
                                Log.e("BluetoothManager", "Characteristic read failed for $address with status: $status")
                            }
                            connectingDevices.remove(address)
                            activeConnections.remove(address)
                            gatt?.disconnect()
                        }

                        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
                        override fun onCharacteristicRead(
                            gatt: BluetoothGatt,
                            characteristic: BluetoothGattCharacteristic,
                            value: ByteArray,
                            status: Int
                        ) {
                            Log.d("BluetoothManager", "Characteristic read (new API) for $address: status=$status")
                            if (status == BluetoothGatt.GATT_SUCCESS) {
                                processCharacteristicValue(value, scanResult.rssi, address)
                            } else {
                                Log.e("BluetoothManager", "Characteristic read failed for $address with status: $status")
                            }
                            connectingDevices.remove(address)
                            activeConnections.remove(address)
                            gatt.disconnect()
                        }

                        private fun processCharacteristicValue(value: ByteArray, rssi: Int, address: String) {
                            try {
                                val stringValue = String(value, Charset.forName("UTF-8"))
                                Log.d("BluetoothManager", "Read value from $address: $stringValue")
                                val parts = stringValue.split("|")
                                if (parts.size == 2) {
                                    val username = parts[0]
                                    val userUuid = parts[1]

                                    val appDevice = AppBluetoothDevice(
                                        name = username,
                                        address = address,
                                        rssi = rssi,
                                        isPaired = false,
                                        username = username,
                                        userUuid = userUuid
                                    )
                                    discoveredDevices[address] = appDevice
                                    Log.d("BluetoothManager", "Added device: $username ($address)")
                                    trySend(discoveredDevices.values.toList())
                                } else {
                                    Log.e("BluetoothManager", "Invalid data format from $address: $stringValue")
                                }
                            } catch (e: Exception) {
                                Log.e("BluetoothManager", "Error processing characteristic value from $address", e)
                            }
                        }
                    })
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

        val scanFilter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(UUID.fromString(BluetoothManager.SERVICE_UUID)))
            .build()

        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            .setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
            .setNumOfMatches(ScanSettings.MATCH_NUM_MAX_ADVERTISEMENT)
            .setReportDelay(0)
            .build()

        Log.d("BluetoothManager", "Starting scan with settings")
        scanner.startScan(listOf(scanFilter), scanSettings, scanCallback)

        awaitClose {
            Log.d("BluetoothManager", "Stopping scan")
            scanner.stopScan(scanCallback)

            activeConnections.values.forEach { gatt ->
                try {
                    gatt.close()
                } catch (e: Exception) {
                    Log.e("BluetoothManager", "Error closing gatt connection", e)
                }
            }
            activeConnections.clear()
            connectingDevices.clear()
        }
    }

    @SuppressLint("MissingPermission")
    override fun stopScanning() {
        // Scanning is stopped via flow cancellation
    }

    override fun isBluetoothEnabled(): Boolean {
        return bluetoothAdapter?.isEnabled == true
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
