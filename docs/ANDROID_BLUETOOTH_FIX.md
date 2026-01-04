# Android Bluetooth Scanning Fix

## Problem
The Android app was not discovering nearby Bluetooth devices. The screen would stay in "Scanning for devices..." state indefinitely without showing any results, while iOS was working correctly.

## Root Causes Identified

1. **Missing Logging**: No debug logs to track what was happening during the scan process
2. **Deprecated API Usage**: The `onCharacteristicRead` callback was using the deprecated signature without implementing the new Android 13+ (API 33) callback
3. **Silent Failures**: Errors in connecting to devices or reading characteristics were not being logged
4. **Scan Settings**: Scan settings were too basic and not optimized for device discovery
5. **Race Condition (Status 133 Error)**: Multiple simultaneous connection attempts to the same device causing GATT errors
6. **No Connection Tracking**: The app was not tracking which devices were already being connected to, leading to duplicate connection attempts

## Changes Made

### 1. Enhanced Logging (`BluetoothManager.android.kt`)

Added comprehensive logging throughout the BLE scanning process:
- Scanner initialization
- Device discovery events
- Connection state changes
- Service discovery
- Characteristic reads
- Errors and failures

This will help debug issues by checking Android logcat:
```bash
adb logcat -s BluetoothManager:D
```

### 2. Fixed Deprecated API Usage

**Before:**
```kotlin
override fun onCharacteristicRead(
    gatt: BluetoothGatt?,
    characteristic: BluetoothGattCharacteristic?,
    status: Int
)
```

**After:**
```kotlin
@Deprecated("Deprecated in Java")
override fun onCharacteristicRead(
    gatt: BluetoothGatt?,
    characteristic: BluetoothGattCharacteristic?,
    status: Int
) {
    // Handles Android < 13
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
override fun onCharacteristicRead(
    gatt: BluetoothGatt,
    characteristic: BluetoothGattCharacteristic,
    value: ByteArray,
    status: Int
) {
    // Handles Android >= 13
}
```

### 3. Improved Scan Settings

Enhanced the BLE scan settings for better device discovery:
```kotlin
val scanSettings = ScanSettings.Builder()
    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
    .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
    .setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
    .setNumOfMatches(ScanSettings.MATCH_NUM_MAX_ADVERTISEMENT)
    .setReportDelay(0)
    .build()
```

### 4. Enhanced Advertising

Improved the BLE advertising to ensure better discoverability:
- Added explicit logging for advertising start/stop
- Improved GATT server setup logging
- Added service addition verification

### 5. Better Error Handling

Added proper error handling and logging for:
- Missing permissions
- Bluetooth adapter not available
- Scanner not available
- Service discovery failures
- Characteristic read failures

### 6. Connection Tracking (Status 133 Fix)

**The Critical Fix**: Added connection tracking to prevent duplicate connection attempts that caused Status 133 (GATT_ERROR) errors.

**Implementation:**
```kotlin
private val connectingDevices = mutableSetOf<String>()
private val activeConnections = mutableMapOf<String, BluetoothGatt>()
```

**How it works:**
- Before connecting, check if device is already in `connectingDevices` set
- If already connecting or discovered, skip the connection attempt
- On connection failure (status 133 or other errors), properly clean up tracking sets
- On successful characteristic read, remove from tracking and disconnect
- Clean up all connections when scanning stops

**Why this fixes the issue:**
The logs showed multiple threads trying to connect to the same device simultaneously, causing the Bluetooth stack to reject connections with status 133. By tracking active connections, we ensure only one connection attempt per device.

## Testing Instructions

### 1. Check Logcat Output

Run this command while the app is scanning:
```bash
adb logcat -s BluetoothManager:D -s BluetoothManager:E
```

Expected log sequence for a successful scan:
```
D/BluetoothManager: Starting advertising for user: [username]
D/BluetoothManager: Add service result: true
D/BluetoothManager: Advertising started successfully
D/BluetoothManager: Starting BLE scan
D/BluetoothManager: Starting scan with settings
D/BluetoothManager: Found device: XX:XX:XX:XX:XX:XX, RSSI: -XX
D/BluetoothManager: Connecting to device: XX:XX:XX:XX:XX:XX
D/BluetoothManager: Connection state changed: status=0, newState=2
D/BluetoothManager: Connected to XX:XX:XX:XX:XX:XX, discovering services
D/BluetoothManager: Services discovered: status=0
D/BluetoothManager: Reading characteristic from XX:XX:XX:XX:XX:XX
D/BluetoothManager: Characteristic read (deprecated): status=0
D/BluetoothManager: Read value: username|uuid
D/BluetoothManager: Added device: username (XX:XX:XX:XX:XX:XX)
```

### 2. Verify Permissions

Ensure the following permissions are granted in Android Settings:
- **Nearby devices** (Android 12+)
- **Bluetooth**
- **Location** (Android 11 and below)

### 3. Test Scenarios

1. **Single Device**: Test with one other device advertising
2. **Multiple Devices**: Test with 2-3 devices
3. **Background/Foreground**: Test switching between apps
4. **Different Android Versions**: Test on Android 11, 12, and 13+ if possible

### 4. Common Issues and Solutions

#### Issue: "No permissions for scanning"
**Solution**: Grant Bluetooth permissions in Settings → Apps → TalkToMe → Permissions

#### Issue: "BLE scanner not available"
**Solution**: 
- Ensure Bluetooth is enabled
- Restart Bluetooth adapter
- Reboot device

#### Issue: "Scan failed: 2"
**Solution**: This is SCAN_FAILED_APPLICATION_REGISTRATION_FAILED
- Another app may be using too many scanners
- Close other Bluetooth apps
- Restart the device

#### Issue: "Characteristic not found"
**Solution**: The advertising device may not have set up the GATT service correctly
- Check iOS/other Android device is advertising properly
- Verify SERVICE_UUID and CHARACTERISTIC_UUID match

#### Issue: Devices discovered but no data shown
**Solution**: 
- Check if characteristic read is successful in logs
- Verify the data format is "username|uuid"
- Ensure GATT server is running on advertising device

## Next Steps

1. **Run the app** on an Android device
2. **Check logcat** for any errors
3. **Test with another device** that is advertising
4. **Report any errors** found in the logs

## Technical Details

### UUIDs Used
- Service UUID: `6E400001-B5A3-F393-E0A9-E50E24DCCA9E`
- Characteristic UUID: `6E400002-B5A3-F393-E0A9-E50E24DCCA9E`

### Data Format
The characteristic value contains: `username|userUuid`
- Encoded as UTF-8
- Pipe-delimited
- Maximum length depends on BLE MTU (default 23 bytes - 3 for headers = 20 bytes)

### API Compatibility
- **Minimum SDK**: 21 (Android 5.0)
- **Target SDK**: 34 (Android 14)
- **API 31+**: Requires BLUETOOTH_SCAN, BLUETOOTH_CONNECT, BLUETOOTH_ADVERTISE
- **API 30-**: Requires BLUETOOTH, BLUETOOTH_ADMIN, ACCESS_FINE_LOCATION

