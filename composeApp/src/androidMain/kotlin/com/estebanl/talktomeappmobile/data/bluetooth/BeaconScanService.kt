package com.estebanl.talktomeappmobile.data.bluetooth

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.estebanl.talktomeappmobile.MainActivity
import org.altbeacon.beacon.BeaconManager
import org.altbeacon.beacon.BeaconParser
import org.altbeacon.beacon.RangeNotifier
import org.altbeacon.beacon.Region

class BeaconScanService : Service() {

    companion object {
        const val TAG = "BeaconScanService"
        const val CHANNEL_ID = "BeaconScanChannel"
        const val NOTIFICATION_ID = 1
    }

    private lateinit var beaconManager: BeaconManager
    private val discoveredDevices = mutableMapOf<String, com.estebanl.talktomeappmobile.data.model.BluetoothDevice>()

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "BeaconScanService created")

        createNotificationChannel()
        beaconManager = BeaconManager.getInstanceForApplication(this)

        beaconManager.beaconParsers.clear()
        beaconManager.beaconParsers.add(BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24"))

        beaconManager.setEnableScheduledScanJobs(true)
        beaconManager.backgroundScanPeriod = 1100L
        beaconManager.backgroundBetweenScanPeriod = 30000L  // 30 seconds between scans

        val region = Region("background-beacons-region", null, null, null)

        val rangeNotifier = RangeNotifier { beacons, _ ->
            Log.d(TAG, "Background range notifier called with ${beacons.size} beacons")
            if (beacons.isNotEmpty()) {
                beacons.forEach { beacon ->
                    Log.d(TAG, "Background beacon detected: UUID=${beacon.id1}, Major=${beacon.id2}, Minor=${beacon.id3}, RSSI=${beacon.rssi}")

                    val major = beacon.id2.toInt()
                    val minor = beacon.id3.toInt()

                    if (major <= 0 || minor <= 0) return@forEach
                    val hash = BeaconDataEncoder.decodeToHash(major, minor)

                    val device = com.estebanl.talktomeappmobile.data.model.BluetoothDevice(
                        name = "User ${beacon.id2}:${beacon.id3}",
                        bluetoothAddress = beacon.bluetoothAddress,
                        bluetoothName = beacon.bluetoothName,
                        rssi = beacon.rssi,
                        major = major,
                        minor = minor,
                        proximityUUID = beacon.id1.toString(),
                        measuredPower = beacon.txPower,
                        userHashId = hash,
                        distance = "${beacon.distance}"
                    )

                    discoveredDevices[device.bluetoothAddress] = device
                }
                // TODO: Send discovered devices to UI or repository
            }
        }

        beaconManager.addRangeNotifier(rangeNotifier)
        beaconManager.startRangingBeacons(region)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "BeaconScanService started")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notification = createNotification()
            startForeground(NOTIFICATION_ID, notification)
        }

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "BeaconScanService destroyed")
        beaconManager.stopRangingBeacons(Region("background-beacons-region", null, null, null))
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Beacon Scanning",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Scanning for nearby beacons"
            }
            val notificationManager = getSystemService(Service.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): android.app.Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("TalkToMe Beacon Scanning")
            .setContentText(getString(com.estebanl.talktomeappmobile.R.string.scanning_for_nearby_users))
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)  // Use standard location icon
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
}
