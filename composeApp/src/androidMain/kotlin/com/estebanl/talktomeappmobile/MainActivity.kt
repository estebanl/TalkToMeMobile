package com.estebanl.talktomeappmobile

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.estebanl.talktomeappmobile.di.androidModule
import com.estebanl.talktomeappmobile.di.appModule
import com.estebanl.talktomeappmobile.firebase.FirebaseInitializer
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
                LaunchedEffect(Unit) {
                    firebaseInitializer.initialize()
                }
                
                App(onRequestBluetoothPermissions = { requestBluetoothPermissions() })
            }
        }

        // Request runtime notification permission when app starts (Android 13+)
        requestNotificationPermission()
    }

    fun getBackgroundLabel(context: Context): CharSequence {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Returns localized text like "Allow all the time"
            context.packageManager.backgroundPermissionOptionLabel
        } else {
            "Allow all the time"
        }
    }

    @Composable
    fun BackgroundLocationScreen(context: Context) {
        // State to control the visibility of the disclosure dialog
        var showRationale by remember { mutableStateOf(false) }

        // 1. Logic to handle the background permission result
        val backgroundLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                // Permission granted in settings
            }
        }

        // 2. Logic to handle initial foreground permission
        val foregroundLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            if (fineGranted) {
                // Foreground granted! Now we show the background rationale
                showRationale = true
            }
        }

        // Button to start the flow
        Button(onClick = {
            foregroundLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }) {
            Text("Enable Full Tracking")
        }

        // 3. The Prominent Disclosure Dialog
        if (showRationale) {
            val label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.backgroundPermissionOptionLabel
            } else {
                "Allow all the time"
            }

            AlertDialog(
                onDismissRequest = { showRationale = false },
                title = { Text("Background Location Access") },
                text = {
                    // Must include "location" and "when the app is closed or not in use"
                    Text("This app collects location data to enable [Feature Name] even when the app is closed or not in use. " +
                            "To enable this, select '$label' in the next screen.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        showRationale = false
                        backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    }) {
                        Text("Settings")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRationale = false }) {
                        Text("Cancel")
                    }
                }
            )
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
