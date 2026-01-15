package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.StateFlow

interface IBluetoothPermissions {
    val hasPermissions: StateFlow<Boolean>
    val isBluetoothEnabled: StateFlow<Boolean>
    fun checkBluetooth()
    fun checkPermissions(): Boolean
    fun openPermissionsSettings()
}