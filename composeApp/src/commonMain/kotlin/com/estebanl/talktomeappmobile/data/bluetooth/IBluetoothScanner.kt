package com.estebanl.talktomeappmobile.data.bluetooth

import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import kotlinx.coroutines.flow.StateFlow

/**
 * Common abstraction for platform-specific Bluetooth LE scanners used for iBeacon-based
 * user discovery in the TalkToMe application.
 *
 * Implementations are expected to perform passive BLE/iBeacon scanning and expose the
 * current list of nearby devices via [discoveredDevicesFlow].
 */
interface IBluetoothScanner {
    /**
     * Starts Bluetooth LE scanning for nearby beacon devices.
     *
     * Implementations should begin emitting updates to [discoveredDevicesFlow] when
     * the set of discovered [BluetoothDevice] instances changes. Calling this method
     * multiple times should be safe; implementations may ignore subsequent calls
     * while scanning is already active.
     */
    fun startScanning()

    /**
     * Stops any ongoing Bluetooth LE scan and releases related resources if needed.
     *
     * After calling this method, [discoveredDevicesFlow] should stop updating until
     * [startScanning] is invoked again.
     */
    fun stopScanning()

    /**
     * Hot [StateFlow] that always contains the latest snapshot of discovered
     * Bluetooth devices.
     *
     * Implementations should emit a new list whenever the set of nearby devices
     * changes (for example, when devices appear, disappear, or their metadata such
     * as RSSI changes). Collectors can observe this flow to react to proximity
     * updates in real time.
     */
    val discoveredDevicesFlow: StateFlow<List<BluetoothDevice>>
}

