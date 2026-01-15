package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.StateFlow

/**
 * Common interface for Bluetooth beacon advertising across platforms.
 *
 * Implementations are responsible for exposing the device as an iBeacon (or
 * equivalent BLE advertisement) so that nearby devices can discover the
 * current user. Platform-specific details (AltBeacon on Android, CoreBluetooth
 * on iOS, etc.) are handled in the respective `actual` implementations.
 */
interface IBluetoothAdvertiser {
    /**
     * Emits the current advertising state.
     *
     * - `true` when the device is actively advertising as a beacon.
     * - `false` when advertising is not active, either because it has not
     *   been started yet or has been stopped due to an explicit call or
     *   platform constraints.
     *
     * Implementations should update this flow whenever the underlying
     * Bluetooth advertising state changes.
     */
    val isAdvertising: StateFlow<Boolean>

    /**
     * Starts Bluetooth beacon advertising for the given user identifier.
     *
     * The [userId] typically corresponds to the currently authenticated user
     * and will be encoded into the beacon payload as required by the
     * platform-specific implementation (for example, via major/minor values
     * in the iBeacon specification).
     *
     * Calling this method when advertising is already active should be safe;
     * implementations may choose to restart advertising or ignore duplicate
     * requests, but should ensure [isAdvertising] eventually reflects the
     * active state.
     */
    fun startAdvertising(userId: String)

    /**
     * Stops any ongoing Bluetooth beacon advertising.
     *
     * After this call completes, implementations should ensure that the
     * device is no longer advertising and that [isAdvertising] eventually
     * emits `false`.
     *
     * Calling this when advertising is not active should be a no-op.
     */
    fun stopAdvertising()
}