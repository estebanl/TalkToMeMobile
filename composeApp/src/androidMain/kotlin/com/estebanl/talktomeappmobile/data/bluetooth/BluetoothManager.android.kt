package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager as AndroidBluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice as AppBluetoothDevice
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class AndroidBluetoothManager(private val context: Context) : BluetoothManager {
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? AndroidBluetoothManager
        manager?.adapter
    }

    private val discoveredDevices = mutableMapOf<String, AppBluetoothDevice>()

    @SuppressLint("MissingPermission")
    override fun startScanning(): Flow<List<AppBluetoothDevice>> = callbackFlow {
        if (!hasPermissions()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        discoveredDevices.clear()

        bluetoothAdapter?.bondedDevices?.forEach { device ->
            val appDevice = device.toAppBluetoothDevice(isPaired = true)
            discoveredDevices[device.address] = appDevice
        }

        trySend(discoveredDevices.values.toList())

        val receiver = object : BroadcastReceiver() {
            @SuppressLint("MissingPermission")
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        }
                        val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE).toInt()

                        device?.let {
                            val appDevice = it.toAppBluetoothDevice(rssi = rssi)
                            discoveredDevices[it.address] = appDevice
                            trySend(discoveredDevices.values.toList())
                        }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        trySend(discoveredDevices.values.toList())
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }

        context.registerReceiver(receiver, filter)

        bluetoothAdapter?.startDiscovery()

        awaitClose {
            try {
                bluetoothAdapter?.cancelDiscovery()
                context.unregisterReceiver(receiver)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun stopScanning() {
        if (hasPermissions()) {
            bluetoothAdapter?.cancelDiscovery()
        }
    }

    override fun isBluetoothEnabled(): Boolean {
        return bluetoothAdapter?.isEnabled == true
    }

    override fun requestBluetoothPermissions(): Boolean {
        return hasPermissions()
    }

    private fun hasPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_ADMIN
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    private fun BluetoothDevice.toAppBluetoothDevice(
        rssi: Int? = null,
        isPaired: Boolean = false
    ): AppBluetoothDevice {
        val deviceName = try {
            if (hasPermissions()) name else "Unknown Device"
        } catch (e: SecurityException) {
            "Unknown Device"
        }

        val bondStateStr = when (bondState) {
            BluetoothDevice.BOND_BONDED -> "Bonded"
            BluetoothDevice.BOND_BONDING -> "Bonding"
            BluetoothDevice.BOND_NONE -> "Not Bonded"
            else -> "Unknown"
        }

        return AppBluetoothDevice(
            name = deviceName,
            address = address,
            rssi = rssi,
            isPaired = isPaired || bondState == BluetoothDevice.BOND_BONDED,
            deviceClass = bluetoothClass?.deviceClass?.toString(),
            bondState = bondStateStr
        )
    }
}

actual fun createBluetoothManager(): BluetoothManager {
    throw IllegalStateException("Context required for Android. Use AndroidBluetoothManager(context) instead")
}

