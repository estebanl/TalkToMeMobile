@file:OptIn(kotlinx.cinterop.BetaInteropApi::class)

package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.CoreBluetooth.*
import platform.CoreLocation.*
import platform.Foundation.*
import platform.darwin.NSObject


class IosBluetoothManager : BluetoothManager {
    private val discoveredDevices = mutableMapOf<String, BluetoothDevice>()
    private val discoveredDevices2 = mutableMapOf<String, BluetoothDevice>()

    private var locationManager: CLLocationManager = CLLocationManager()
    private var beaconRegion: CLBeaconRegion = CLBeaconRegion(
        proximityUUID = NSUUID(BluetoothManager.IBEACON_UUID),
        identifier = BluetoothManager.IBEACON_IDENTIFIER
    )

    private var peripheralDelegate: PeripheralManagerDelegate? = null
    private var peripheralManager: CBPeripheralManager? = null

    private val _hasPermissions = MutableStateFlow(checkPermissions())
    override val hasPermissions: StateFlow<Boolean> = _hasPermissions

    private val _isAdvertising = MutableStateFlow(false)
    override val isAdvertising: StateFlow<Boolean> = _isAdvertising

    private val _discoveredDevicesFlow = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    override val discoveredDevicesFlow: StateFlow<List<BluetoothDevice>> = _discoveredDevicesFlow

    private var scanningDelegate: NSObject? = null

    init {
        initializeLocationManager()
    }

    private fun initializeLocationManager() {
        locationManager.requestWhenInUseAuthorization()
    }

    override fun startScanning(): Flow<List<BluetoothDevice>> = callbackFlow {
        discoveredDevices.clear()
        trySend(emptyList())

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
                            name = "IOS beacon $address",
                            bluetoothAddress = address,
                            rssi = clBeacon.rssi.toInt(),
                            isPaired = false,
                            userUuid = hash.toString(),
                            major = major,
                            minor = minor,
                            proximityUUID = clBeacon.proximityUUID.UUIDString,
                            measuredPower = null,
                            bluetoothName = null,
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

        locationManager.delegate = delegate
        beaconRegion.let { region ->
            locationManager.startRangingBeaconsInRegion(region)
        }

        awaitClose {
            beaconRegion.let { region ->
                locationManager.stopRangingBeaconsInRegion(region)
            }
            locationManager.delegate = null
        }
    }

    override fun stopScanning() {
        beaconRegion.let { region ->
            locationManager.stopRangingBeaconsInRegion(region)
        }
    }

    override fun startScanning2() {
        discoveredDevices2.clear()
        _discoveredDevicesFlow.value = emptyList()

        val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didRangeBeacons: List<*>, inRegion: CLBeaconRegion) {
                didRangeBeacons.forEach { beacon ->
                    val clBeacon = beacon as CLBeacon
                    val major = clBeacon.major.intValue
                    val minor = clBeacon.minor.intValue

                    val hash = BeaconDataEncoder.decodeToHash(major, minor)
                    val address = "${clBeacon.proximityUUID.UUIDString}-$major-$minor"

                    if (!discoveredDevices2.containsKey(address)) {
                        val device = BluetoothDevice(
                            name = "IOS beacon $address",
                            bluetoothAddress = address,
                            rssi = clBeacon.rssi.toInt(),
                            isPaired = false,
                            userUuid = hash.toString(),
                            major = major,
                            minor = minor,
                            proximityUUID = clBeacon.proximityUUID.UUIDString,
                            measuredPower = null,
                            bluetoothName = null,
                        )
                        discoveredDevices2[address] = device
                        _discoveredDevicesFlow.value = discoveredDevices2.values.toList()
                    }
                }
            }

            override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
                println("Location manager failed: ${didFailWithError.localizedDescription}")
            }
        }

        scanningDelegate = delegate
        locationManager.delegate = delegate
        beaconRegion.let { region ->
            locationManager.startRangingBeaconsInRegion(region)
        }
    }

    override fun stopScanning2() {
        beaconRegion.let { region ->
            locationManager.stopRangingBeaconsInRegion(region)
        }
        locationManager.delegate = null
        scanningDelegate = null
    }

    var bluetoothStatusManage:CBPeripheralManager? = null

    override fun isBluetoothEnabled(): Flow<Boolean> = callbackFlow {

        if (bluetoothStatusManage != null){
            trySend(bluetoothStatusManage!!.state == CBManagerStatePoweredOn)
        } else {
            val delegate = object : NSObject(), CBPeripheralManagerDelegateProtocol {
                override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
                    val isBluetoothPoweredOn = peripheral.state == CBManagerStatePoweredOn
                    println("Bluetooth state changed: ${peripheral.state} $isBluetoothPoweredOn")
                    trySend(isBluetoothPoweredOn)
                }
            }
            bluetoothStatusManage = CBPeripheralManager(delegate, null)
        }
        awaitClose {/* Keep the manager and delegate alive until flow is closed */ }
    }

    override fun checkBluetoothPermissions(): Boolean {
        locationManager.requestWhenInUseAuthorization()
        _hasPermissions.value = checkPermissions()
        return hasPermissions.value
    }

    override fun openBluetoothPermissionsSettings() {
        val settingsUrl = NSURL.URLWithString("app-settings:")
        settingsUrl?.let { url ->
            platform.UIKit.UIApplication.sharedApplication.openURL(
                url = url,
                options = emptyMap<Any?, Any?>(),
                completionHandler = null
            )
        }
    }

    override fun startAdvertising(userId: String) {
        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userId)
        peripheralDelegate = PeripheralManagerDelegate(major, minor)
        peripheralManager = CBPeripheralManager(peripheralDelegate, null)
    }

    override fun stopAdvertising() {
        peripheralManager?.stopAdvertisingBeaconRegion()
        peripheralManager = null
        peripheralDelegate = null
        _isAdvertising.value = false
    }

    private fun checkPermissions(): Boolean {
        return locationManager.authorizationStatus == kCLAuthorizationStatusAuthorizedWhenInUse ||
               locationManager.authorizationStatus == kCLAuthorizationStatusAuthorizedAlways
    }

    private inner class PeripheralManagerDelegate(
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
                _isAdvertising.value = false
            } else {
                println("iBeacon advertising started successfully ${peripheral}")
                _isAdvertising.value = true
            }
        }
    }
}

private fun CBPeripheralManager.stopAdvertisingBeaconRegion() {
    this.stopAdvertising()
}
