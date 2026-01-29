package com.estebanl.talktomeappmobile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import com.estebanl.talktomeappmobile.data.bluetooth.BeaconAdvertiserService
import com.estebanl.talktomeappmobile.data.bluetooth.BleAdvertiserService
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.di.androidModule
import com.estebanl.talktomeappmobile.di.appModule
import com.estebanl.talktomeappmobile.firebase.FirebaseInitializer
import kotlinx.coroutines.flow.first
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {

    companion object {
        const val TAG = "MainActivity"
    }

    private val bluetoothPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            Log.d(TAG, "All Bluetooth permissions granted")
            requestBackgroundLocationPermission()
        } else {
            Log.e(TAG, "Some Bluetooth permissions were not granted: ${permissions.filter { !it.value }}")
        }
    }

    // Runtime notification permission launcher (Android 13+)
    private val notificationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "Notification permission granted")
        } else {
            Log.e(TAG, "Notification permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            KoinApplication(application = {
                modules(appModule(), androidModule(applicationContext))
            }) {
                // Initialize Firebase
                val firebaseInitializer = koinInject<FirebaseInitializer>()
                val userPreferencesManager = koinInject<UserPreferencesManager>()
                
                LaunchedEffect(Unit) {
                    firebaseInitializer.initialize()
                    
                    // Start BLE advertising service if user is admin test, this feature is only a research feature
                    val isLoggedIn = userPreferencesManager.isAdminTester.first()
                    if (isLoggedIn) {
                        startBleAdvertiserService()
                    }
                }
                
                App(onRequestBluetoothPermissions = { requestBluetoothPermissions() }, onRequestNotificationPermissions = { requestNotificationPermission() })
            }
        }
    }

    private fun startBleAdvertiserService() {
        Log.d(TAG, "Attempting to start BLE advertiser service")
        
        // Check if BLUETOOTH_ADVERTISE permission is granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
                Log.e(TAG, "BLUETOOTH_ADVERTISE permission not granted, cannot start service")
                return
            }
        }
        
        try {
            val intent = Intent(this, BleAdvertiserService::class.java)
            ContextCompat.startForegroundService(this, intent)
            Log.d(TAG, "BLE advertiser service started successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start BLE advertiser service", e)
        }

        try {
            val intent = Intent(this, BeaconAdvertiserService::class.java)
            ContextCompat.startForegroundService(this, intent)
            Log.d(TAG, "iBeacon advertiser service started successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start iBeacon advertiser service", e)
        }
    }

    private fun requestBackgroundLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            } else {
                Log.d(TAG, "Background location permission already granted")
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                Log.d(TAG, "Notification permission already granted")
            }
        }
    }

    private val backgroundLocationLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "Background location granted")
        } else {
            Log.e(TAG, "Background location denied")
        }
    }

    private fun requestBluetoothPermissions() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.addAll(arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        } else {
            permissions.addAll(arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }

        val permissionsToRequest = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsToRequest.isNotEmpty()) {
            bluetoothPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
}
