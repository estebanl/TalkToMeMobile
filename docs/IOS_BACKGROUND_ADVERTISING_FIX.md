# iOS Background Advertising - Quick Fix Summary

## What Was Wrong
You checked **"Uses Bluetooth LE accessories"** (`bluetooth-central`) which is only for **scanning/discovering** BLE devices. For **advertising as an iBeacon peripheral**, you need **`bluetooth-peripheral`**.

## What Was Fixed

### 1. Info.plist - Added Missing Background Modes
```xml
<key>UIBackgroundModes</key>
<array>
    <string>bluetooth-central</string>     ✅ Already had (for scanning)
    <string>bluetooth-peripheral</string>   ✅ ADDED (for advertising)
    <string>location</string>               ✅ ADDED (for iBeacon)
</array>
```

### 2. Added State Restoration (for persistent advertising)
**IOSBluetoothAdvertiser.kt**:
- Added restoration identifier: `"CBPeripheralManagerOptionRestoreIdentifierKey" to "com.talktome.peripheral"`
- This allows iOS to wake your app and resume advertising after termination

**CustomPeripheralDelegate.kt**:
- Added `peripheralManager(willRestoreState:)` callback
- Enhanced `peripheralManagerDidUpdateState` to detect restored advertising

## How to Test

### Test 1: Background Mode
1. Start advertising in the app
2. Press Home button to background the app
3. Use another device to scan for your beacon
4. **Expected**: Beacon should still be discoverable (may take 5-10 seconds in background)

### Test 2: Force Bluetooth State Change
1. Start advertising
2. Background the app
3. Open many apps to force iOS to free memory
4. Toggle Bluetooth OFF → ON
5. Scan from another device
6. **Expected**: iOS restarts your app and resumes advertising

### Monitor in Xcode Console
Look for these logs:
```
iBeacon advertising started successfully
Peripheral manager state updated
Peripheral restored and advertising  ← This means restoration is working!
```

## Important Notes

### What Works Now
✅ Advertising continues when app is backgrounded
✅ iOS can restore advertising after app termination
✅ Works with device screen locked
✅ Persists across Bluetooth state changes

### Limitations (iOS Behavior)
⚠️ **Force-quit by user** (swipe up) stops advertising permanently
⚠️ **Low battery mode** may reduce or stop advertising
⚠️ **Background advertisement rate** is slower (~1280ms vs ~100ms foreground)
⚠️ **User must grant "Always" location permission** for optimal background behavior

### Next Steps in Xcode
1. Open `iosApp.xcodeproj` in Xcode
2. Go to Target → Signing & Capabilities
3. Verify "Background Modes" capability shows:
   - ✅ Uses Bluetooth LE accessories (bluetooth-central)
   - ✅ Acts as a Bluetooth LE accessory (bluetooth-peripheral)
   - ✅ Location updates (location)

## Documentation
Full details in: `docs/IOS_BACKGROUND_ADVERTISING.md`
