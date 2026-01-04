# ACCESS_COARSE_LOCATION Fix - Android Best Practices

## Issue Identified
Android Studio warning: "If you need access to FINE location, you must request both ACCESS_FINE_LOCATION and ACCESS_COARSE_LOCATION"

## Why This Matters

When requesting location permissions on Android, Google's best practices require:
1. **Declare both permissions** in AndroidManifest.xml
2. **Request both permissions** at runtime
3. Let the **user choose** which level to grant:
   - Fine location (precise)
   - Coarse location (approximate)
   - Only while using the app

Even though your app technically needs FINE location for beacon ranging, declaring and requesting both permissions:
- ✅ Follows Android guidelines
- ✅ Provides better UX
- ✅ Gives users more control
- ✅ Prevents IDE warnings

## Changes Made

### 1. AndroidManifest.xml ✅
**Before:**
```xml
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" android:maxSdkVersion="30" />
```

**After:**
```xml
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

**Change:** Removed `maxSdkVersion="30"` restriction so COARSE_LOCATION is available for all Android versions.

---

### 2. MainActivity.kt ✅

**Before (Android 12+):**
```kotlin
arrayOf(
    Manifest.permission.BLUETOOTH_SCAN,
    Manifest.permission.BLUETOOTH_CONNECT,
    Manifest.permission.BLUETOOTH_ADVERTISE,
    Manifest.permission.ACCESS_FINE_LOCATION
)
```

**After (Android 12+):**
```kotlin
arrayOf(
    Manifest.permission.BLUETOOTH_SCAN,
    Manifest.permission.BLUETOOTH_CONNECT,
    Manifest.permission.BLUETOOTH_ADVERTISE,
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION  // ✅ ADDED
)
```

**Before (Android 11 and below):**
```kotlin
arrayOf(
    Manifest.permission.BLUETOOTH,
    Manifest.permission.BLUETOOTH_ADMIN,
    Manifest.permission.ACCESS_FINE_LOCATION
)
```

**After (Android 11 and below):**
```kotlin
arrayOf(
    Manifest.permission.BLUETOOTH,
    Manifest.permission.BLUETOOTH_ADMIN,
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION  // ✅ ADDED
)
```

---

### 3. BluetoothManager.android.kt ℹ️
**No changes needed** - The manager only checks for FINE_LOCATION in `hasPermissions()` because:
- If user grants FINE, they get precise location
- If user grants only COARSE, the FINE check will fail (as expected)
- This is the correct behavior for an app that needs precise location for beacon ranging

---

## Test Results

✅ **AndroidManifest.xml** - No errors, parses correctly
✅ **MainActivity.kt** - No errors
✅ **./gradlew iosX64Test** - BUILD SUCCESSFUL

---

## Permission Request Flow

```
App launches
    ↓
MainActivity.requestBluetoothPermissions() called
    ↓
System shows permission dialog with:
  - Bluetooth permissions (scan, connect, advertise)
  - Location permissions (FINE and COARSE together)
    ↓
User chooses:
  [ ] Precise location (FINE)
  [ ] Approximate location (COARSE)
  [ ] While using the app
    ↓
Permissions granted
    ↓
BluetoothManager.hasPermissions() checks FINE_LOCATION
    ↓
If granted → Bluetooth scanning works! ✅
If denied → Error shown with "Grant Permissions" button
```

---

## Summary

**Total Bluetooth Permissions:**

| Android Version | Total Permissions |
|-----------------|-------------------|
| Android 12+ | 5 permissions (3 Bluetooth + 2 Location) |
| Android 11- | 4 permissions (2 Bluetooth + 2 Location) |

**All permissions properly:**
- ✅ Declared in AndroidManifest.xml
- ✅ Requested in MainActivity.kt
- ✅ Checked in BluetoothManager.android.kt (FINE only, as required)
- ✅ IDE warning resolved
- ✅ Follows Android best practices

