package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.CoreBluetooth.CBPeripheralManager
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.Foundation.NSURL

class IOSBluetoothPermissions(private val locationManager: CLLocationManager,private val delegate:CustomPeripheralDelegate) : IBluetoothPermissions {

    private val _hasPermissions = MutableStateFlow(hasRequiredPermissions())
    override val hasPermissions: StateFlow<Boolean> = _hasPermissions

    override val isBluetoothEnabled: StateFlow<Boolean> = delegate.isBluetoothEnabled

    // Intentionally retained so that CBPeripheralManager can deliver Bluetooth
    // state updates via the provided delegate. The property itself is not
    // accessed directly from Kotlin code.
    @Suppress("unused")
    private val peripheralManager: CBPeripheralManager = CBPeripheralManager(delegate, null)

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
}