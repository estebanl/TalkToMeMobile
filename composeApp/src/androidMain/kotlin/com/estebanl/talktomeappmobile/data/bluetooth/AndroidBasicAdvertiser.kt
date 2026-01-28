package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Context
import android.os.ParcelUuid
import androidx.annotation.RequiresPermission
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothManager.Companion.IBEACON_UUID
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID
import kotlin.time.Clock
import android.bluetooth.BluetoothManager as SystemBluetoothManager

class AndroidBasicAdvertiser(private val context: Context, private val logger: Logger): BasicAdvertiser {

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private val advertiser: BluetoothLeAdvertiser? = bluetoothAdapter?.bluetoothLeAdvertiser
    private var gattServer: BluetoothGattServer? = null
    private val connectedDevices = mutableListOf<BluetoothDevice>()
    private val _myMessageFlow = MutableStateFlow("DEFAULT")
    override var myMessageFlow: StateFlow<String> = _myMessageFlow.asStateFlow()


    // Define your service and characteristic UUIDs
    private val serviceUuid = UUID.fromString(IBEACON_UUID) // Example service UUID
    private val characteristicUuid = UUID.fromString("00002a00-0000-1000-8000-00805f9b34fb") // Example characteristic UUID (Device Name)

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun startAdvertising() {

        if (advertiser == null) {
            // Bluetooth LE advertising not supported on this device
            return
        }

        setupGattServer()

        // Configure advertisement settings
        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY) // Fast advertising
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)   // Medium transmit power
            .setConnectable(true)  // Allow connections
            .build()

        // Configure advertisement data
        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(true)  // Removed to reduce size; include only if necessary
            .addServiceUuid(ParcelUuid.fromString(serviceUuid.toString()))  // 16-bit UUID (Generic Access Profile) - only 2 bytes in advertisement
            //.addManufacturerData(0x1234, byteArrayOf(0x01, 0x02))  // Reduced data to 2 bytes
            .build()

        // Start advertising
        advertiser.startAdvertising(settings, data, advertiseCallback)
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_ADVERTISE)
    override fun stopAdvertising() {
        advertiser?.stopAdvertising(advertiseCallback)
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private fun setupGattServer() {

        val bluetoothManager = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? SystemBluetoothManager)!!
        val callback = gattServerCallback
        gattServer = bluetoothManager.openGattServer(context, callback)


        // Create a service
        val service = BluetoothGattService(serviceUuid, BluetoothGattService.SERVICE_TYPE_PRIMARY)

        // Create a characteristic (with notify permission)
        val characteristic = BluetoothGattCharacteristic(
            characteristicUuid,
            BluetoothGattCharacteristic.PROPERTY_READ or BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_NOTIFY,
            BluetoothGattCharacteristic.PERMISSION_READ or BluetoothGattCharacteristic.PERMISSION_WRITE
        )

        // Add Client Characteristic Configuration Descriptor (CCCD) for notifications
        val descriptor = BluetoothGattDescriptor(
            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"),
            BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE
        )
        characteristic.addDescriptor(descriptor)

        service.addCharacteristic(characteristic)
        gattServer?.addService(service)
    }

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
            super.onStartSuccess(settingsInEffect)
            // Advertising started successfully
            logger.d("BasicAdvertiser","BLE Advertising started $settingsInEffect")
        }

        override fun onStartFailure(errorCode: Int) {
            super.onStartFailure(errorCode)

            val errorMessage = when (errorCode) {
                ADVERTISE_FAILED_DATA_TOO_LARGE -> "Advertise data too large (exceeds 31 bytes)"
                ADVERTISE_FAILED_TOO_MANY_ADVERTISERS -> "Too many advertisers"
                ADVERTISE_FAILED_ALREADY_STARTED -> "Advertising already started"
                ADVERTISE_FAILED_INTERNAL_ERROR -> "Internal error"
                ADVERTISE_FAILED_FEATURE_UNSUPPORTED -> "Feature unsupported"
                else -> "Unknown error"
            }
            logger.e("BasicAdvertiser","BLE Advertising failed with error code: $errorCode - $errorMessage")
            logger.e("BasicAdvertiser","BLE Advertising failed with error code: $errorCode")
        }
    }

    private val gattServerCallback = object : BluetoothGattServerCallback() {

        //val messageFlow = MutableStateFlow("")

        override fun onConnectionStateChange(device: BluetoothDevice, status: Int, newState: Int) {
            if (newState == BluetoothGatt.STATE_CONNECTED) {
                connectedDevices.add(device)
                println("Device connected: ${device.address}")
                _myMessageFlow.value = "Device connected: ${device.address}"
            } else if (newState == BluetoothGatt.STATE_DISCONNECTED) {
                connectedDevices.remove(device)
                _myMessageFlow.value = "Device disconnected: ${device.address}"
                println("Device disconnected: ${device.address}")
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onCharacteristicReadRequest(device: BluetoothDevice, requestId: Int, offset: Int, characteristic: BluetoothGattCharacteristic) {
            if (characteristic.uuid == characteristicUuid) {
                gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, "Hello from Android!".toByteArray(Charsets.UTF_8))
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onDescriptorWriteRequest(device: BluetoothDevice, requestId: Int, descriptor: BluetoothGattDescriptor, preparedWrite: Boolean, responseNeeded: Boolean, offset: Int, value: ByteArray) {
            if (descriptor.uuid == UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")) {
                // Client subscribed to notifications
                descriptor.value = value
                if (responseNeeded) {
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
                }
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onCharacteristicWriteRequest(device: BluetoothDevice, requestId: Int, characteristic: BluetoothGattCharacteristic, preparedWrite: Boolean, responseNeeded: Boolean, offset: Int, value: ByteArray) {
            if (characteristic.uuid == characteristicUuid) {
                // Handle the incoming message from iOS
                val message = String(value, Charsets.UTF_8)
                println("Received message from iOS: $message")
                _myMessageFlow.value = "$message - ${Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())}"
                // Process the message here (e.g., respond, perform action)
                if (responseNeeded) {
                    gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
                }
            }
        }
    }
}