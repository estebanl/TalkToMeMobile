@file:OptIn(kotlinx.cinterop.BetaInteropApi::class)

package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.CoreBluetooth.*
import platform.Foundation.NSNumber
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataUsingEncoding
import platform.Foundation.NSError
import platform.darwin.NSObject

class IosBluetoothManager : BluetoothManager {
    private val discoveredDevices = mutableMapOf<String, BluetoothDevice>()

    // Central Manager for Scanning
    private var centralManager: CBCentralManager? = null
    private var centralDelegate: CentralDelegate? = null

    // Peripheral Manager for Advertising
    private var peripheralManager: CBPeripheralManager? = null
    private var peripheralDelegate: PeripheralManagerDelegate? = null

    init {
        initializeCentralManager()
    }

    private fun initializeCentralManager() {
        if (centralManager == null) {
            val initDelegate = object : NSObject(), CBCentralManagerDelegateProtocol {
                override fun centralManagerDidUpdateState(central: CBCentralManager) {
                    // Just initialize, actual state handling happens in scanning
                }
            }
            centralManager = CBCentralManager(initDelegate, null)
        }
    }

    override fun startScanning(): Flow<List<BluetoothDevice>> = callbackFlow {
        discoveredDevices.clear()
        trySend(emptyList())

        centralDelegate = CentralDelegate(
            onDeviceDiscovered = { device ->
                discoveredDevices[device.address] = device
                trySend(discoveredDevices.values.toList())
            },
            onStateUpdate = { isReady ->
                if (isReady) {
                    val serviceUUID = CBUUID.UUIDWithString(BluetoothManager.SERVICE_UUID)
                    centralManager?.scanForPeripheralsWithServices(listOf(serviceUUID), null)
                } else {
                    trySend(emptyList())
                }
            }
        )

        // Update the delegate on existing central manager
        centralManager?.delegate = centralDelegate

        // Trigger state check to start scanning if already powered on
        if (centralManager?.state == CBManagerStatePoweredOn) {
            val serviceUUID = CBUUID.UUIDWithString(BluetoothManager.SERVICE_UUID)
            centralManager?.scanForPeripheralsWithServices(listOf(serviceUUID), null)
        }

        awaitClose {
            centralManager?.stopScan()
            centralDelegate = null
        }
    }

    override fun stopScanning() {
        centralManager?.stopScan()
    }

    override fun isBluetoothEnabled(): Boolean {
        return centralManager?.state == CBManagerStatePoweredOn
    }

    override fun requestBluetoothPermissions(): Boolean {
        return centralManager?.state == CBManagerStatePoweredOn
    }

    override fun openBluetoothPermissionsSettings() {
        platform.UIKit.UIApplication.sharedApplication.openURL(
            platform.Foundation.NSURL.URLWithString("app-settings:")!!
        )
    }

    override fun startAdvertising(username: String, userUuid: String) {
        peripheralDelegate = PeripheralManagerDelegate(username, userUuid)
        peripheralManager = CBPeripheralManager(peripheralDelegate, null)
    }

    override fun stopAdvertising() {
        peripheralManager?.stopAdvertising()
        peripheralManager = null
        peripheralDelegate = null
    }

    // Delegate for Scanning (Central Role)
    private class CentralDelegate(
        private val onDeviceDiscovered: (BluetoothDevice) -> Unit,
        private val onStateUpdate: (Boolean) -> Unit
    ) : NSObject(), CBCentralManagerDelegateProtocol {

        private val connectedPeripherals = mutableMapOf<String, CBPeripheral>()
        private val peripheralDelegates = mutableMapOf<String, PeripheralDelegate>()

        override fun centralManagerDidUpdateState(central: CBCentralManager) {
            when (central.state) {
                CBManagerStatePoweredOn -> onStateUpdate(true)
                else -> onStateUpdate(false)
            }
        }

        override fun centralManager(
            central: CBCentralManager,
            didDiscoverPeripheral: CBPeripheral,
            advertisementData: Map<Any?, *>,
            RSSI: NSNumber
        ) {
            // Connect to read characteristic
            if (!connectedPeripherals.containsKey(didDiscoverPeripheral.identifier.UUIDString)) {
                connectedPeripherals[didDiscoverPeripheral.identifier.UUIDString] = didDiscoverPeripheral
                val delegate = PeripheralDelegate(
                    onIdentityRead = { username, userUuid ->
                        val device = BluetoothDevice(
                            name = username,
                            address = didDiscoverPeripheral.identifier.UUIDString,
                            rssi = RSSI.intValue,
                            isPaired = false,
                            username = username,
                            userUuid = userUuid
                        )
                        onDeviceDiscovered(device)
                        central.cancelPeripheralConnection(didDiscoverPeripheral)
                        connectedPeripherals.remove(didDiscoverPeripheral.identifier.UUIDString)
                        peripheralDelegates.remove(didDiscoverPeripheral.identifier.UUIDString)
                    }
                )
                peripheralDelegates[didDiscoverPeripheral.identifier.UUIDString] = delegate
                didDiscoverPeripheral.delegate = delegate
                central.connectPeripheral(didDiscoverPeripheral, null)
            }
        }

        override fun centralManager(central: CBCentralManager, didConnectPeripheral: CBPeripheral) {
            didConnectPeripheral.discoverServices(listOf(CBUUID.UUIDWithString(BluetoothManager.SERVICE_UUID)))
        }
    }

    // Delegate for Peripheral Interaction (Reading Characteristic)
    private class PeripheralDelegate(
        private val onIdentityRead: (String, String) -> Unit
    ) : NSObject(), CBPeripheralDelegateProtocol {

        override fun peripheral(peripheral: CBPeripheral, didDiscoverServices: NSError?) {
            peripheral.services?.forEach { service ->
                val cbService = service as CBService
                if (cbService.UUID.UUIDString == BluetoothManager.SERVICE_UUID) {
                    peripheral.discoverCharacteristics(
                        listOf(CBUUID.UUIDWithString(BluetoothManager.CHARACTERISTIC_UUID)),
                        cbService
                    )
                }
            }
        }

        override fun peripheral(peripheral: CBPeripheral, didDiscoverCharacteristicsForService: CBService, error: NSError?) {
            didDiscoverCharacteristicsForService.characteristics?.forEach { characteristic ->
                val cbCharacteristic = characteristic as CBCharacteristic
                if (cbCharacteristic.UUID.UUIDString == BluetoothManager.CHARACTERISTIC_UUID) {
                    peripheral.readValueForCharacteristic(cbCharacteristic)
                }
            }
        }

        override fun peripheral(peripheral: CBPeripheral, didUpdateValueForCharacteristic: CBCharacteristic, error: NSError?) {
            val data = didUpdateValueForCharacteristic.value
            if (data != null) {
                val stringValue = NSString.create(data, NSUTF8StringEncoding)
                stringValue?.toString()?.let {
                    val parts = it.split("|")
                    if (parts.size == 2) {
                        onIdentityRead(parts[0], parts[1])
                    }
                }
            }
        }
    }

    // Delegate for Advertising (Peripheral Role)
    private class PeripheralManagerDelegate(
        private val username: String,
        private val userUuid: String
    ) : NSObject(), CBPeripheralManagerDelegateProtocol {


        override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
            if (peripheral.state == CBManagerStatePoweredOn) {
                val serviceUUID = CBUUID.UUIDWithString(BluetoothManager.SERVICE_UUID)
                val characteristicUUID = CBUUID.UUIDWithString(BluetoothManager.CHARACTERISTIC_UUID)

                val characteristic = CBMutableCharacteristic(
                    type = characteristicUUID,
                    properties = CBCharacteristicPropertyRead,
                    value = null,
                    permissions = CBAttributePermissionsReadable
                )

                val service = CBMutableService(type = serviceUUID, primary = true)
                service.setCharacteristics(listOf(characteristic))

                // Add service - advertising will start in peripheralManager:didAddService:error:
                peripheral.addService(service)
            }
        }

        override fun peripheralManager(peripheral: CBPeripheralManager, didAddService: CBService, error: NSError?) {
            if (error != null) {
                println("Error adding service: ${error.localizedDescription}")
                return
            }

            println("Service added successfully: ${didAddService.UUID.UUIDString}")

            // Start advertising after service is successfully added
            val serviceUUID = CBUUID.UUIDWithString(BluetoothManager.SERVICE_UUID)
            peripheral.startAdvertising(mapOf(CBAdvertisementDataServiceUUIDsKey to listOf(serviceUUID)))
            println("Started advertising service: ${serviceUUID.UUIDString}")
        }

        override fun peripheralManager(peripheral: CBPeripheralManager, didReceiveReadRequest: CBATTRequest) {
            val requestedUUID = didReceiveReadRequest.characteristic.UUID.UUIDString
            val expectedUUID = BluetoothManager.CHARACTERISTIC_UUID

            println("📱 iOS: Received read request for characteristic: $requestedUUID")
            println("📱 iOS: Expected characteristic: $expectedUUID")
            println("📱 iOS: UUIDs match (case-insensitive): ${requestedUUID.equals(expectedUUID, ignoreCase = true)}")
            println("📱 iOS: Offset: ${didReceiveReadRequest.offset}")

            if (requestedUUID.equals(expectedUUID, ignoreCase = true)) {
                val value = "$username|$userUuid"
                println("📱 iOS: Preparing to send value: $value")
                val data = value.toNSString().dataUsingEncoding(NSUTF8StringEncoding)
                println("📱 iOS: Data length: ${data?.length}")

                if (didReceiveReadRequest.offset.toLong() > (data?.length?.toLong() ?: 0L)) {
                    println("📱 iOS: ERROR - Invalid offset!")
                    peripheral.respondToRequest(didReceiveReadRequest, CBATTErrorInvalidOffset)
                    return
                }

                didReceiveReadRequest.value = data
                peripheral.respondToRequest(didReceiveReadRequest, CBATTErrorSuccess)
                println("📱 iOS: Successfully sent response with value: $value")
            } else {
                println("📱 iOS: ERROR - Wrong characteristic UUID!")
                println("📱 iOS: Requested: $requestedUUID")
                println("📱 iOS: Expected: $expectedUUID")
                peripheral.respondToRequest(didReceiveReadRequest, CBATTErrorAttributeNotFound)
            }
        }
    }
}

// Helper extension
fun String.toNSString() = NSString.create(string = this)

actual fun createBluetoothManager(): BluetoothManager {
    return IosBluetoothManager()
}

