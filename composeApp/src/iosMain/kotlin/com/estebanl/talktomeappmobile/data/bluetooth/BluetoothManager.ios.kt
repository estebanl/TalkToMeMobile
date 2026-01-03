@file:OptIn(kotlinx.cinterop.BetaInteropApi::class)

package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.CoreBluetooth.*
import platform.CoreLocation.*
import platform.Foundation.*
import platform.darwin.NSObject




class IosBluetoothManager : BluetoothManager {
    private val discoveredDevices = mutableMapOf<String, BluetoothDevice>()

    private var locationManager: CLLocationManager? = null
    private var beaconRegion: CLBeaconRegion? = null

    private var peripheralDelegate: PeripheralManagerDelegate = PeripheralManagerDelegate(5,6)
    private var peripheralManager: CBPeripheralManager = CBPeripheralManager(peripheralDelegate, null)

    init {
        initializeLocationManager()
    }

    private fun initializeLocationManager() {
        locationManager = CLLocationManager()
        locationManager?.requestWhenInUseAuthorization()
    }

    override fun startScanning(): Flow<List<BluetoothDevice>> = callbackFlow {
        discoveredDevices.clear()
        trySend(emptyList())

        val uuid = NSUUID(BluetoothManager.IBEACON_UUID)
        beaconRegion = CLBeaconRegion(
            proximityUUID = uuid,
            identifier = BluetoothManager.IBEACON_IDENTIFIER
        )

        val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didRangeBeacons: List<*>, inRegion: CLBeaconRegion) {
                didRangeBeacons.forEach { beacon ->
                    val clBeacon = beacon as CLBeacon
                    val major = clBeacon.major.intValue
                    val minor = clBeacon.minor.intValue

                    val hash = BeaconDataEncoder.decodeToHash(major, minor)
                    val address = "${clBeacon.proximityUUID.UUIDString}-$major-$minor"

                    if (!discoveredDevices.containsKey(address)) {
                        val device = BluetoothDevice(
                            name = "TalkToMe User",
                            address = address,
                            rssi = clBeacon.rssi.toInt(),
                            isPaired = false,
                            username = null,
                            userUuid = hash.toString(),
                            major = major,
                            minor = minor,
                            proximityUUID = clBeacon.proximityUUID.UUIDString,
                            measuredPower = null
                        )
                        discoveredDevices[address] = device
                        trySend(discoveredDevices.values.toList())
                    }
                }
            }

            override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
                println("Location manager failed: ${didFailWithError.localizedDescription}")
            }
        }

        locationManager?.delegate = delegate
        beaconRegion?.let { region ->
            locationManager?.startRangingBeaconsInRegion(region)
        }

        awaitClose {
            beaconRegion?.let { region ->
                locationManager?.stopRangingBeaconsInRegion(region)
            }
            locationManager?.delegate = null
        }
    }

    override fun stopScanning() {
        beaconRegion?.let { region ->
            locationManager?.stopRangingBeaconsInRegion(region)
        }
    }

    override fun isBluetoothEnabled(): Flow<Boolean> = callbackFlow {
        val delegate = object : NSObject(), CBPeripheralManagerDelegateProtocol {
            override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
                trySend(peripheral.state == CBManagerStatePoweredOn)
            }
        }

        val manager = CBPeripheralManager(delegate, null)

        awaitClose {
            // Keep the manager and delegate alive until flow is closed
        }
    }

    override fun requestBluetoothPermissions(): Boolean {
        locationManager?.requestWhenInUseAuthorization()
        return locationManager?.authorizationStatus == kCLAuthorizationStatusAuthorizedWhenInUse ||
               locationManager?.authorizationStatus == kCLAuthorizationStatusAuthorizedAlways
    }

    override fun openBluetoothPermissionsSettings() {
        platform.UIKit.UIApplication.sharedApplication.openURL(
            platform.Foundation.NSURL.URLWithString("app-settings:")!!
        )
    }

    override fun startAdvertising(username: String, userUuid: String) {
        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userUuid)
        peripheralDelegate = PeripheralManagerDelegate(major, minor)
        peripheralManager = CBPeripheralManager(peripheralDelegate, null)
    }

    override fun stopAdvertising() {
        peripheralManager?.stopAdvertisingBeaconRegion()
        //peripheralManager = null
        //peripheralDelegate = null
    }

    private class PeripheralManagerDelegate(
        private val major: Int,
        private val minor: Int
    ) : NSObject(), CBPeripheralManagerDelegateProtocol {

        override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
            if (peripheral.state == CBManagerStatePoweredOn) {
                val uuid = NSUUID(BluetoothManager.IBEACON_UUID)
                val beaconRegion = CLBeaconRegion(
                    proximityUUID = uuid,
                    major = major.toUShort(),
                    minor = minor.toUShort(),
                    identifier = BluetoothManager.IBEACON_IDENTIFIER
                )

                @Suppress("UNCHECKED_CAST")
                val peripheralData = beaconRegion.peripheralDataWithMeasuredPower(null) as Map<Any?, *>
                peripheral.startAdvertising(peripheralData)
                println("Started iBeacon advertising: UUID=${BluetoothManager.IBEACON_UUID}, Major=$major, Minor=$minor")
            }
        }

        override fun peripheralManagerDidStartAdvertising(peripheral: CBPeripheralManager, error: NSError?) {
            if (error != null) {
                println("Error starting beacon advertising: ${error.localizedDescription}")
            } else {
                println("iBeacon advertising started successfully")
            }
        }
    }
}

private fun CBPeripheralManager.stopAdvertisingBeaconRegion() {
    this.stopAdvertising()
}

actual fun createBluetoothManager(): BluetoothManager {
    return IosBluetoothManager()
}

