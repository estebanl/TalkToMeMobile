package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.ParcelUuid
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject


class BleAdvertiserService : Service() {

    companion object {
        const val TAG = "BleAdvertiserService"
        const val CHANNEL_ID = "ble_advertiser_channel"
        const val NOTIFICATION_ID = 2
    }

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private val advertiser: BluetoothLeAdvertiser? = bluetoothAdapter?.bluetoothLeAdvertiser
    private val userPreferencesManager: UserPreferencesManager by inject()
    
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var userUuid: String? = null

    val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
            Log.d(TAG, "Advertising started: $settingsInEffect")
        }

        override fun onStartFailure(errorCode: Int) {
            Log.e(TAG, "Advertising failed with error code: $errorCode")
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "BleAdvertiserService created")
        
        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("BLE Advertiser")
            .setContentText("Broadcasting your presence")
            .setSmallIcon(android.R.drawable.star_on)
            .build()

        startForeground(NOTIFICATION_ID, notification)
        
        // Read user UUID from preferences and start advertising
        serviceScope.launch {
            try {
                userUuid = userPreferencesManager.userId.first()
                Log.d(TAG, "Retrieved user UUID: $userUuid")
                
                if (userUuid.isNullOrEmpty()) {
                    Log.e(TAG, "No user UUID available, stopping service")
                    stopSelf()
                } else {
                    startAdvertising(userUuid!!)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error retrieving user UUID", e)
                stopSelf()
            }
        }
    }

    private fun startAdvertising(uuid: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "BLUETOOTH_ADVERTISE permission not granted")
            stopSelf()
            return
        }

        try {
            Log.d(TAG, "Starting BLE advertising with UUID: $uuid")
            
            val settings = AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_POWER)
                .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
                .setConnectable(false)
                .build()

            // Use a common service UUID for identification
            val serviceUuid = ParcelUuid.fromString(IBluetoothManager.IBEACON_UUID)
            
            // Convert user UUID string to bytes for service data
            val uuidBytes = uuid.toByteArray(Charsets.UTF_8)
            
            val data = AdvertiseData.Builder()
                .addServiceUuid(serviceUuid)
                .addServiceData(serviceUuid, uuidBytes)  // Add user UUID as service data
                .setIncludeDeviceName(false)
                .build()
                
            advertiser?.startAdvertising(settings, data, advertiseCallback)
            Log.d(TAG, "BLE advertising started successfully with user UUID in service data")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting advertising", e)
            stopSelf()
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_ADVERTISE)
    override fun onDestroy() {
        Log.d(TAG, "BleAdvertiserService destroyed")
        try {
            advertiser?.stopAdvertising(advertiseCallback)
            Log.d(TAG, "BLE advertising stopped successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping advertising", e)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "BLE Advertising",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Advertising BLE devices"
            }
            val notificationManager = getSystemService(Service.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}