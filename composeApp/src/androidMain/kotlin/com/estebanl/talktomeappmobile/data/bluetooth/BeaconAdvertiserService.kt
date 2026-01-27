package com.estebanl.talktomeappmobile.data.bluetooth

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.estebanl.talktomeappmobile.R
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.altbeacon.beacon.Beacon
import org.altbeacon.beacon.BeaconParser
import org.altbeacon.beacon.BeaconTransmitter
import org.koin.android.ext.android.inject


class BeaconAdvertiserService : Service() {

    companion object {
        const val TAG = "BeaconAdvertiserService"
        const val CHANNEL_ID = "beacon_advertiser_channel"
        const val NOTIFICATION_ID = 3
    }

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private val advertiser: BluetoothLeAdvertiser? = bluetoothAdapter?.bluetoothLeAdvertiser
    private val userPreferencesManager: UserPreferencesManager by inject()
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())

    private val beaconParser = BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24")

    private var beaconTransmitter: BeaconTransmitter? = null
    private var userUuid: String? = null


    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "BeaconAdvertiserService created")

        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("iBeacon Advertiser")
            .setContentText("iBeaconing your presence")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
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

    private fun startAdvertising(userId: String) {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "BLUETOOTH_ADVERTISE permission not granted")
            stopSelf()
            return
        }

        try {
            Log.d(TAG, "Starting IBeacon advertising with UUID: $userId")


            val (major, minor) = BeaconDataEncoder.encodeUserUuid(userId)

            val beacon = Beacon.Builder()
                .setBluetoothName("TalkToMe")
                .setId1(IBluetoothManager.IBEACON_UUID)
                .setId2(major.toString())
                .setId3(minor.toString())
                .setManufacturer(0x004C) // Apple Inc.
                .setTxPower(-59)
                .setDataFields(listOf(0L))
                .build()

            beaconTransmitter = BeaconTransmitter(this, beaconParser)
            beaconTransmitter?.startAdvertising(beacon, object : AdvertiseCallback() {
                override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                    Log.d(TAG, "iBeacon advertising started successfully")
                    Log.d(TAG, "UUID: ${IBluetoothManager.IBEACON_UUID}, Major: $major, Minor: $minor")
                }

                override fun onStartFailure(errorCode: Int) {
                    Log.e(TAG, "iBeacon advertising failed: $errorCode")
                }
            })

        } catch (e: Exception) {
            Log.e(TAG, "Error starting advertising", e)
            stopSelf()
        }
    }

    override fun onDestroy() {
        Log.d(TAG, "BeaconAdvertiserService destroyed")
        try {
            beaconTransmitter?.stopAdvertising()
            Log.d(TAG, "iBeacon advertising stopped successfully")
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
                "IBeacon Advertising",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Advertising IBeacon devices"
            }
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}