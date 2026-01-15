package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.CoreBluetooth.CBManagerStatePoweredOn
import platform.CoreBluetooth.CBPeripheralManager
import platform.CoreBluetooth.CBPeripheralManagerDelegateProtocol
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.Foundation.NSURL
import platform.darwin.NSObject

class IOSBluetoothPermissions(private val locationManager: CLLocationManager) : IBluetoothPermissions, NSObject(), CBPeripheralManagerDelegateProtocol {

    private val _hasPermissions = MutableStateFlow(hasRequiredPermissions())
    override val hasPermissions: StateFlow<Boolean> = _hasPermissions

    private val _isBluetoothEnabled = MutableStateFlow(false)
    override val isBluetoothEnabled: StateFlow<Boolean> = _isBluetoothEnabled

    override fun checkBluetooth() {
    }

    override fun checkPermissions(): Boolean {
        locationManager.requestWhenInUseAuthorization()
        _hasPermissions.value = hasRequiredPermissions()
        return hasPermissions.value
    }

    override fun openPermissionsSettings() {
        val settingsUrl = NSURL.URLWithString("app-settings:")
        settingsUrl?.let { url ->
            platform.UIKit.UIApplication.sharedApplication.openURL(
                url = url,
                options = emptyMap<Any?, Any?>(),
                completionHandler = null
            )
        }
    }

    private fun hasRequiredPermissions(): Boolean {
        return locationManager.authorizationStatus == kCLAuthorizationStatusAuthorizedWhenInUse ||
                locationManager.authorizationStatus == kCLAuthorizationStatusAuthorizedAlways
    }

    override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
        val isBluetoothPoweredOn = peripheral.state == CBManagerStatePoweredOn
        _isBluetoothEnabled.value = isBluetoothPoweredOn
        println("Bluetooth state changed: ${peripheral.state} $isBluetoothPoweredOn")
    }
}