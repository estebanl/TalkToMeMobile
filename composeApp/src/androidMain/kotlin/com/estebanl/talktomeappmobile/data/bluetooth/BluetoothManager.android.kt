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
    private var gattServer: BluetoothGattServer? = null
    private var advertiseCallback: AdvertiseCallback? = null

    @SuppressLint("MissingPermission")
    override fun startAdvertising(username: String, userUuid: String) {
        if (!hasPermissions()) return

        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? SystemBluetoothManager ?: return

        // Setup GATT Server
        gattServer = manager.openGattServer(context, object : BluetoothGattServerCallback() {
            override fun onCharacteristicReadRequest(
                device: BluetoothDevice?,
                requestId: Int,
                offset: Int,
                characteristic: BluetoothGattCharacteristic?
            ) {
                if (characteristic?.uuid == UUID.fromString(BluetoothManager.CHARACTERISTIC_UUID)) {
                    val value = "$username|$userUuid".toByteArray(Charset.forName("UTF-8"))
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, value)
                } else {
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_FAILURE, 0, null)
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
        gattServer?.addService(service)

        // Start Advertising
        val advertiser = bluetoothAdapter?.bluetoothLeAdvertiser ?: return
        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setConnectable(true)
            .setTimeout(0)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
            .build()

        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(false)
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
        if (hasPermissions()) {
            advertiseCallback?.let {
                bluetoothAdapter?.bluetoothLeAdvertiser?.stopAdvertising(it)
                advertiseCallback = null
            }
            gattServer?.close()
            gattServer = null
        }
    }

    @SuppressLint("MissingPermission")
    override fun startScanning(): Flow<List<AppBluetoothDevice>> = callbackFlow {
        if (!hasPermissions()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        discoveredDevices.clear()
        trySend(emptyList())

        val scanner = bluetoothAdapter?.bluetoothLeScanner
        if (scanner == null) {
            close()
            return@callbackFlow
        }

        val scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                result?.device?.let { device ->
                    if (!discoveredDevices.containsKey(device.address)) {
                        // Connect to read characteristic
                        device.connectGatt(context, false, object : BluetoothGattCallback() {
                            override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
                                if (newState == BluetoothProfile.STATE_CONNECTED) {
                                    gatt?.discoverServices()
                                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                                    gatt?.close()
                                }
                            }

                            override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
                                if (status == BluetoothGatt.GATT_SUCCESS) {
                                    val service = gatt?.getService(UUID.fromString(BluetoothManager.SERVICE_UUID))
                                    val characteristic = service?.getCharacteristic(UUID.fromString(BluetoothManager.CHARACTERISTIC_UUID))
                                    if (characteristic != null) {
                                        gatt.readCharacteristic(characteristic)
                                    }
                                }
                            }

                            override fun onCharacteristicRead(
                                gatt: BluetoothGatt?,
                                characteristic: BluetoothGattCharacteristic?,
                                status: Int
                            ) {
                                if (status == BluetoothGatt.GATT_SUCCESS && characteristic != null) {
                                    val value = characteristic.value
                                    val stringValue = String(value, Charset.forName("UTF-8"))
                                    val parts = stringValue.split("|")
                                    if (parts.size == 2) {
                                        val username = parts[0]
                                        val userUuid = parts[1]

                                        val appDevice = AppBluetoothDevice(
                                            name = username, // Use username as name
                                            address = device.address,
                                            rssi = result.rssi,
                                            isPaired = false,
                                            username = username,
                                            userUuid = userUuid
                                        )
                                        discoveredDevices[device.address] = appDevice
                                        trySend(discoveredDevices.values.toList())
                                    }
                                }
                                gatt?.disconnect()
                            }
                        })
                    }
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
            .build()

        scanner.startScan(listOf(scanFilter), scanSettings, scanCallback)

        awaitClose {
            scanner.stopScan(scanCallback)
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
