package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.StateFlow

/**
 * Common Bluetooth permissions contract for the TalkToMe KMP Bluetooth/iBeacon layer.
 *
 * This abstraction allows shared code (ViewModels, repositories, etc.) to observe and
 * interact with Bluetooth-related permissions and system state without knowing about
 * the underlying Android or iOS implementation details.
 *
 * Typical usage:
 * - Observe [hasPermissions] and [isBluetoothEnabled] to enable/disable UI actions such
 *   as "Start advertising" or "Start scanning".
 * - Call [checkPermissions] and [checkBluetooth] before starting any iBeacon advertising
 *   or scanning operation.
 * - If the user has permanently denied permissions, call [openPermissionsSettings] to
 *   navigate them to the system settings screen.
 */
interface IBluetoothPermissions {
    /**
     * Emits `true` when all runtime permissions required for Bluetooth iBeacon usage
     * are currently granted on the device, and `false` otherwise.
     *
     * This typically includes Bluetooth-related permissions and, on platforms like
     * Android, any location permissions required for BLE scanning.
     *
     * Implementations should update this flow whenever permissions change, either in
     * response to [checkPermissions] or system callbacks.
     */
    val hasPermissions: StateFlow<Boolean>

    /**
     * Emits `true` when Bluetooth is currently enabled and available for iBeacon
     * advertising and scanning, and `false` when it is turned off or unavailable.
     *
     * Implementations should keep this state in sync with the platform's Bluetooth
     * adapter state, updating it in response to [checkBluetooth] and any relevant
     * system events.
     */
    val isBluetoothEnabled: StateFlow<Boolean>

    /**
     * Refreshes the current Bluetooth enabled state.
     *
     * Platform implementations may:
     * - Query the current Bluetooth adapter state and update [isBluetoothEnabled].
     * - Optionally prompt the user to enable Bluetooth (e.g., by showing a system
     *   dialog) if it is disabled.
     *
     * Call this before starting any iBeacon advertising or scanning operation to
     * ensure that Bluetooth is available.
     */
    fun checkBluetooth()

    /**
     * Checks whether all required Bluetooth-related runtime permissions are granted.
     *
     * Implementations may trigger the platform permission request flow if permissions
     * are missing. The return value reflects the current permission state after any
     * such requests complete.
     *
     * @return `true` if all required permissions are granted, `false` otherwise.
     */
    fun checkPermissions(): Boolean

    /**
     * Opens the system settings screen where the user can manually grant the
     * Bluetooth-related permissions required by the app.
     *
     * This is typically used after the user has permanently denied a permission
     * (e.g., "Don't ask again" on Android) and the normal permission request flow
     * can no longer display a dialog.
     */
    fun openPermissionsSettings()
}