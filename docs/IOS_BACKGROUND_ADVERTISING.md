# iOS Background Advertising Implementation

## Overview
This document explains how iOS background advertising works for iBeacon and what was configured to enable persistent Bluetooth advertising even when the app is in the background.

## The Problem
By default, iOS suspends Bluetooth operations when your app goes to the background. To keep advertising as an iBeacon peripheral (broadcaster), specific iOS capabilities and configurations are required.

## What Was Missing
You enabled **"Uses Bluetooth LE accessories"** (`bluetooth-central`), but this is only for **scanning/discovering** BLE devices. For **advertising as a beacon**, you need **`bluetooth-peripheral`** mode.

## Changes Made

### 1. Info.plist - Background Modes
**File**: `iosApp/iosApp/Info.plist`

Added the following background modes:
```xml
<key>UIBackgroundModes</key>
<array>
    <string>bluetooth-central</string>     <!-- For scanning beacons -->
    <string>bluetooth-peripheral</string>   <!-- For advertising as a beacon -->
    <string>location</string>               <!-- For iBeacon ranging -->
</array>
```

**Why each mode is needed**:
- **`bluetooth-central`**: Allows the app to scan for BLE devices in the background (for discovering nearby beacons)
- **`bluetooth-peripheral`**: Allows the app to advertise as a BLE peripheral in the background (for broadcasting your iBeacon)
- **`location`**: Required for iBeacon operations, as iOS treats beacon ranging as a location service

### 2. Peripheral Manager Restoration
**File**: `composeApp/src/iosMain/.../IOSBluetoothAdvertiser.kt`

Added state preservation/restoration identifier:
```kotlin
private var peripheralManager: CBPeripheralManager = CBPeripheralManager(
    delegate = delegate, 
    queue = null,
    options = mapOf("CBPeripheralManagerOptionRestoreIdentifierKey" to "com.talktome.peripheral")
)
```

**What this does**:
- iOS can terminate your app in the background to reclaim memory
- With a restoration identifier, iOS preserves the Bluetooth state
- When iOS restarts your app in the background (e.g., Bluetooth state changes), it restores the advertising
- Your app automatically resumes beacon advertising without user interaction

### 3. Delegate Restoration Handling
**File**: `composeApp/src/iosMain/.../CustomPeripheralDelegate.kt`

Added state restoration callbacks:
```kotlin
override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
    isBluetoothEnabled.value = peripheral.isBluetoothPoweredOn()
    
    // Check if peripheral was restored and still advertising
    if (peripheral.isBluetoothPoweredOn() && peripheral.isAdvertising) {
        println("Peripheral restored and advertising")
        isAdvertising.value = true
    }
}

override fun peripheralManager(peripheral: CBPeripheralManager, willRestoreState: Map<Any?, *>) {
    println("Peripheral manager will restore state: $willRestoreState")
}
```

**What this does**:
- Detects when iOS restores the peripheral manager after app termination
- Syncs the `isAdvertising` state with the actual peripheral state
- Logs restoration events for debugging

## How iOS Background Advertising Works

### Normal Flow (App in Foreground)
1. User starts advertising via `startAdvertising(userId)`
2. `CBPeripheralManager` broadcasts iBeacon advertisement
3. App shows "Advertising" status in UI

### Background Flow
1. User presses home button → app enters background
2. iOS continues advertising **for ~10 seconds** in normal background mode
3. After 10 seconds, iOS may **suspend** the app to save power
4. **With `bluetooth-peripheral` + restoration identifier**:
   - iOS preserves the advertising state
   - Advertisement continues using **hardware-level BLE broadcasting**
   - Advertisement rate may be reduced to save battery

### Restoration Flow (App Terminated)
1. iOS terminates your app to reclaim memory (normal iOS behavior)
2. Bluetooth state changes (e.g., device reboot, Bluetooth toggle, BLE event)
3. iOS **wakes up your app in the background**
4. iOS calls `peripheralManager(willRestoreState:)` with preserved state
5. Your app resumes advertising automatically
6. User never knows the app was terminated

## Important Notes

### Limitations of Background Advertising
- **Advertisement interval**: iOS reduces the frequency to save battery (typically ~1280ms intervals instead of ~100ms in foreground)
- **Discovery time**: Nearby devices may take longer to discover your beacon in background mode
- **Battery impact**: Background advertising consumes more battery than completely stopping
- **iOS restrictions**: iOS may stop advertising if device is low on battery or memory

### Best Practices
1. **Always use restoration identifiers** for production apps
2. **Persist user UUID** in DataStore so you can resume advertising with the same ID
3. **Monitor Bluetooth state** and re-advertise if Bluetooth is toggled off/on
4. **Handle permission denials** gracefully (iOS may revoke background permissions)

### Testing Background Advertising

#### Test 1: App Backgrounded
1. Start advertising
2. Press home button (app goes to background)
3. Use another device to scan for beacons
4. **Expected**: Beacon should still be discoverable (may take 5-10 seconds)

#### Test 2: App Terminated by User
1. Start advertising
2. Swipe up to force-quit the app
3. Use another device to scan
4. **Expected**: Beacon stops advertising (iOS doesn't restart for user termination)

#### Test 3: App Terminated by System
1. Start advertising
2. Background the app
3. Open many other apps to force iOS to reclaim memory
4. Toggle Bluetooth off/on to trigger restoration
5. Use another device to scan
6. **Expected**: Beacon resumes advertising after Bluetooth toggle

#### Test 4: Device Restart
1. Start advertising
2. Restart the iPhone
3. After restart, open the app
4. **Expected**: App should resume advertising if auto-start logic is implemented

### Monitoring Background Advertising
To verify background advertising is working:

1. **Check Xcode Console**: Connect device to Xcode and filter logs:
   ```
   Peripheral manager state updated
   iBeacon advertising started successfully
   Peripheral restored and advertising
   ```

2. **Use LightBlue App** (iOS scanner app):
   - Install on a second device
   - Scan for iBeacon with your UUID
   - Background your app → beacon should remain visible

3. **Check iOS Settings**:
   - Settings → Privacy & Security → Location Services → TalkToMe
   - Ensure "Always" is selected (not "While Using")
   - Settings → Privacy & Security → Bluetooth → TalkToMe
   - Ensure permission is granted

## Troubleshooting

### Beacon stops advertising in background
**Cause**: Missing `bluetooth-peripheral` in Info.plist
**Solution**: Verify all three background modes are present

### App doesn't resume after termination
**Cause**: Missing restoration identifier
**Solution**: Verify `CBPeripheralManagerOptionRestoreIdentifierKey` is set

### Permission denied errors
**Cause**: User denied Bluetooth or location permissions
**Solution**: Guide user to Settings to enable permissions

### Advertising works but discovery is slow
**Cause**: iOS reduces advertisement rate in background
**Solution**: This is expected behavior - inform users that background discovery takes longer

## Android Comparison
Unlike iOS, Android does **NOT** require special background modes for advertising. However:
- Android 12+ requires `BLUETOOTH_ADVERTISE` permission
- Android may kill the service without foreground notification
- Consider using a foreground service for reliable advertising on Android

See `ANDROID_BLUETOOTH_FIX_SUMMARY.md` for Android implementation details.

## References
- [Apple Documentation: Core Bluetooth Background Processing](https://developer.apple.com/library/archive/documentation/NetworkingInternetWeb/Conceptual/CoreBluetooth_concepts/CoreBluetoothBackgroundProcessingForIOSApps/PerformingTasksWhileYourAppIsInTheBackground.html)
- [Apple Documentation: State Preservation and Restoration](https://developer.apple.com/documentation/corebluetooth/cbperipheralmanager/1393285-init)
- [Apple Documentation: iBeacon for Developers](https://developer.apple.com/ibeacon/)
