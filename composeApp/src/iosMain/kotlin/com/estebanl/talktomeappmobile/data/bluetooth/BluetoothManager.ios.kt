package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.CoreBluetooth.*
import platform.Foundation.NSNumber
import platform.darwin.NSObject

class IosBluetoothManager : BluetoothManager {
    private val discoveredDevices = mutableMapOf<String, BluetoothDevice>()
    private var scanningDelegate: BluetoothDelegate? = null

    private val centralManager: CBCentralManager by lazy {
        CBCentralManager(null, null)
    }

    override fun startScanning(): Flow<List<BluetoothDevice>> = callbackFlow {
        discoveredDevices.clear()

        scanningDelegate = BluetoothDelegate(
            onDeviceDiscovered = { device ->
                discoveredDevices[device.address] = device
                trySend(discoveredDevices.values.toList())
            },
            onStateUpdate = { isReady ->
                if (!isReady) {
                    trySend(emptyList())
                }
            }
        )

        centralManager.delegate = scanningDelegate

        if (centralManager.state == CBManagerStatePoweredOn) {
            centralManager.scanForPeripheralsWithServices(null, null)
        }

        awaitClose {
            centralManager.stopScan()
            centralManager.delegate = null
            scanningDelegate = null
        }
    }

    override fun stopScanning() {
        centralManager.stopScan()
    }

    override fun isBluetoothEnabled(): Boolean {
        return centralManager.state == CBManagerStatePoweredOn
    }

    override fun requestBluetoothPermissions(): Boolean {
        return centralManager.state == CBManagerStatePoweredOn
    }

    private class BluetoothDelegate(
        private val onDeviceDiscovered: (BluetoothDevice) -> Unit,
        private val onStateUpdate: (Boolean) -> Unit
    ) : NSObject(), CBCentralManagerDelegateProtocol {

        override fun centralManagerDidUpdateState(central: CBCentralManager) {
            when (central.state) {
                CBManagerStatePoweredOn -> {
                    onStateUpdate(true)
                    central.scanForPeripheralsWithServices(null, null)
                }
                CBManagerStatePoweredOff,
                CBManagerStateUnauthorized,
                CBManagerStateUnsupported -> {
                    onStateUpdate(false)
                }
                else -> {}
            }
        }

        override fun centralManager(
            central: CBCentralManager,
            didDiscoverPeripheral: CBPeripheral,
            advertisementData: Map<Any?, *>,
            RSSI: NSNumber
        ) {
            val device = BluetoothDevice(
                name = didDiscoverPeripheral.name ?: "Unknown Device",
                address = didDiscoverPeripheral.identifier.UUIDString,
                rssi = RSSI.intValue,
                isPaired = false,
                deviceClass = when (didDiscoverPeripheral.state) {
                    CBPeripheralStateDisconnected -> "Disconnected"
                    CBPeripheralStateConnecting -> "Connecting"
                    CBPeripheralStateConnected -> "Connected"
                    CBPeripheralStateDisconnecting -> "Disconnecting"
                    else -> "Unknown"
                },
                bondState = "Not Applicable"
            )
            onDeviceDiscovered(device)
        }
    }
}

actual fun createBluetoothManager(): BluetoothManager {
    return IosBluetoothManager()
}

