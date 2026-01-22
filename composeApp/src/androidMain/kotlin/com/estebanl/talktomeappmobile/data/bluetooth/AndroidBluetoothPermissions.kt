package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.bluetooth.BluetoothManager as SystemBluetoothManager

class AndroidBluetoothPermissions(private val context: Context,private val logger: Logger) : IBluetoothPermissions, BroadcastReceiver() {

    companion object {
        private const val TAG = "AndroidBluetoothPermissions"
    }

    init {
        val filter = android.content.IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        context.registerReceiver(this, filter)
    }

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? SystemBluetoothManager
        manager?.adapter
    }

    private val _hasPermissions = MutableStateFlow(hasRequiredPermissions())
    override val hasPermissions: StateFlow<Boolean> = _hasPermissions

    private val _isBluetoothEnabled = MutableStateFlow(bluetoothAdapter?.isEnabled == true)
    override val isBluetoothEnabled: StateFlow<Boolean> = _isBluetoothEnabled

    override fun checkBluetooth() {
        val isEnabled = bluetoothAdapter?.isEnabled == true
        if (_isBluetoothEnabled.value != isEnabled) {
            logger.d(TAG, "checkBluetooth: updating isBluetoothEnabled to $isEnabled")
            _isBluetoothEnabled.value = isEnabled
        }
    }

    override fun checkPermissions(): Boolean {
        _hasPermissions.value = hasRequiredPermissions()
        return hasPermissions.value
    }

    override fun openPermissionsSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }


    private fun hasRequiredPermissions(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val permissions = listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            for (permission in permissions)
                if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    logger.d(TAG, "Missing permission: $permission")
                    return false
                }
        } else {
            val permissions = listOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            for (permission in permissions)
                if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    logger.d(TAG, "Missing permission: $permission")
                    return false
                }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val permissions = listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            for (permission in permissions) {
                if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    logger.d(TAG, "Missing permission: $permission")
                    return false
                }
            }
        } else {
            true  // Not required for older versions
        }
        return true
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        logger.d(TAG, "onReceive: ${intent?.action}")
        if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
            val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
            _isBluetoothEnabled.value = state == BluetoothAdapter.STATE_ON
        }
    }
}