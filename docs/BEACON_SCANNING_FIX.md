# Beacon Scanning Fix

## Issue
The Android beacon scanning was not detecting any beacons despite permissions being granted and Bluetooth/location being enabled. The logs showed:
```
Range notifier called with 0 beacons
```

## Root Causes

### 1. Android Manifest Permission Configuration
The `BLUETOOTH_SCAN` permission had the flag `android:usesPermissionFlags="neverForLocation"`, which tells Android that the app doesn't use Bluetooth scanning for location purposes. However, the AltBeacon library requires location services for beacon detection, causing a conflict that prevented beacon scanning from working.

### 2. BeaconManager Configuration
The BeaconManager initialization was missing important configuration settings:
- Explicit foreground scan periods were not set
- Scheduled scan jobs setting was missing
- Background mode configuration was needed

### 3. Missing Runtime Checks
The scanning function lacked proper runtime validation for:
- Bluetooth adapter state
- Location services enabled state
- Detailed logging for debugging

## Changes Made

### 1. AndroidManifest.xml
**Removed** the `neverForLocation` flag from BLUETOOTH_SCAN permission:
```xml
<!-- BEFORE -->
<uses-permission android:name="android.permission.BLUETOOTH_SCAN"
    android:usesPermissionFlags="neverForLocation"
    tools:targetApi="s" />

<!-- AFTER -->
<uses-permission android:name="android.permission.BLUETOOTH_SCAN" />
```

### 2. BluetoothManager.android.kt - Initialization
**Enhanced** BeaconManager configuration in the `init` block:
```kotlin
init {
    beaconManager.beaconParsers.clear()
    beaconManager.beaconParsers.add(BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24"))
    
    beaconManager.setEnableScheduledScanJobs(false)
    beaconManager.foregroundScanPeriod = 1100L
    beaconManager.foregroundBetweenScanPeriod = 0L
    
    Log.d("BluetoothManager", "BeaconManager initialized - Parsers: ${beaconManager.beaconParsers.size}")
}
```

### 3. BluetoothManager.android.kt - Scanning Function
**Added** comprehensive runtime checks and detailed logging:
```kotlin
@SuppressLint("MissingPermission")
override fun startScanning(): Flow<List<AppBluetoothDevice>> = callbackFlow {
    // Permission check
    if (!hasPermissions()) {
        Log.e("BluetoothManager", "No permissions for scanning")
        trySend(emptyList())
        close()
        return@callbackFlow
    }

    // Bluetooth enabled check
    if (bluetoothAdapter?.isEnabled != true) {
        Log.e("BluetoothManager", "Bluetooth is not enabled")
        trySend(emptyList())
        close()
        return@callbackFlow
    }

    // Location services check
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
    val isLocationEnabled = locationManager?.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) == true ||
            locationManager?.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER) == true
    
    if (!isLocationEnabled) {
        Log.e("BluetoothManager", "Location services are disabled. Beacons require location services.")
        trySend(emptyList())
        close()
        return@callbackFlow
    }

    Log.d("BluetoothManager", "Starting iBeacon scan - Bluetooth: ON, Location: ON, Permissions: OK")
    Log.d("BluetoothManager", "Looking for beacons with UUID: ${BluetoothManager.IBEACON_UUID}")
    
    // ... rest of scanning logic
}
```

**Improved** beacon detection logging:
```kotlin
Log.d("BluetoothManager", "Beacon detected: UUID=${beacon.id1}, Major=${beacon.id2}, Minor=${beacon.id3}, RSSI=${beacon.rssi}, Distance=${beacon.distance}m")
```

### 4. Code Cleanup
- Removed deprecated `backgroundMode` setting
- Removed incorrect comments from `stopScanning()` function
- Removed unnecessary comment blocks from beacon detection logic

## Testing Instructions

### 1. Reinstall the App
**IMPORTANT**: After these changes, you must uninstall and reinstall the app because:
- The manifest permission changes require a fresh installation
- Android caches permission configurations

```bash
# Uninstall
adb uninstall com.estebanl.talktomeappmobile

# Reinstall
./gradlew installDebug
```

### 2. Grant Permissions
When the app starts, ensure you grant:
- Bluetooth permissions (BLUETOOTH_SCAN, BLUETOOTH_CONNECT, BLUETOOTH_ADVERTISE)
- Location permissions (ACCESS_FINE_LOCATION)

### 3. Enable Services
- Turn on Bluetooth
- Enable Location Services on your device

### 4. Check Logs
Monitor logcat for detailed scanning information:
```bash
adb logcat | grep BluetoothManager
```

Expected logs:
```
D BluetoothManager: BeaconManager initialized - Parsers: 1
D BluetoothManager: Starting iBeacon scan - Bluetooth: ON, Location: ON, Permissions: OK
D BluetoothManager: Looking for beacons with UUID: E2C56DB5-DFFB-48D2-B060-D0F5A71096E0
D BluetoothManager: Beacon ranging started for region: all-beacons-region
D BluetoothManager: Range notifier called with X beacons
D BluetoothManager: Beacon detected: UUID=..., Major=..., Minor=..., RSSI=..., Distance=...m
```

## Why This Works

1. **Permission Fix**: Removing `neverForLocation` allows the AltBeacon library to properly use location services, which are required for BLE beacon scanning on Android.

2. **Configuration Fix**: Proper scan period configuration ensures the BeaconManager actively scans for beacons at the right intervals.

3. **Runtime Checks**: The enhanced validation ensures all prerequisites are met before attempting to scan, providing clear error messages when they're not.

4. **Improved Logging**: Detailed logs help diagnose issues quickly and confirm when beacons are detected.

## Related Files
- `/composeApp/src/androidMain/AndroidManifest.xml`
- `/composeApp/src/androidMain/kotlin/com/estebanl/talktomeappmobile/data/bluetooth/BluetoothManager.android.kt`

## References
- [AltBeacon Android Library Documentation](https://altbeacon.github.io/android-beacon-library/)
- [Android Bluetooth Permissions Guide](https://developer.android.com/guide/topics/connectivity/bluetooth/permissions)
- [Android Location Services](https://developer.android.com/training/location)

