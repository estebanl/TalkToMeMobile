# Bluetooth Permission Request Fix - KMP Context Issue

## Problems Found & Fixed

### Problem 1: Activity Context Issue
The `requestBluetoothPermissions()` method in `AndroidBluetoothManager` was trying to find an Activity from the Context using `findActivity(context)`, which always returned null. This caused the error:
```
"Cannot request permissions: Context is not an Activity"
```

### Problem 2: Permission Mismatch ⚠️
**Critical issue discovered:** MainActivity was NOT requesting `ACCESS_FINE_LOCATION` for Android 12+ (API 31+), but BluetoothManager was checking for it! This caused permission checks to always fail even when the Activity context issue was fixed.

## Root Cause
In this KMP (Kotlin Multiplatform) project:
1. The `AndroidBluetoothManager` is instantiated via Koin dependency injection with `ApplicationContext`
2. In `MainActivity.onCreate()`, the Koin module is initialized with: `androidModule(applicationContext)`
3. Application context **cannot** be cast to an Activity context
4. The `findActivity()` helper was trying to traverse the context wrapper chain to find an Activity, but ApplicationContext is not part of an Activity hierarchy

## Solution
Changed the approach to follow Android best practices for permission handling in KMP projects:

### Before
```kotlin
override fun requestBluetoothPermissions(): Boolean {
    if (hasPermissions()) return true

    val activity = findActivity(context)
    if (activity == null) {
        Log.e("BluetoothManager", "Cannot request permissions: Context is not an Activity")
        return false
    }

    // Try to request permissions from BluetoothManager
    ActivityCompat.requestPermissions(activity, permissions, PERMISSION_REQUEST_CODE)
    return false
}
```

### After
```kotlin
override fun requestBluetoothPermissions(): Boolean {
    return hasPermissions()
}
```

### Why This Works
1. **Separation of Concerns**: Permission **checking** happens in `BluetoothManager`, while permission **requesting** happens in the Activity layer
2. **MainActivity Already Handles Permission Requests**: The `MainActivity` already has proper permission request handling via `ActivityResultContracts.RequestMultiplePermissions()`
3. **User-Friendly Flow**: When users need permissions:
   - The app detects missing permissions via `requestBluetoothPermissions()` (now just checks)
   - Shows an error message with a "Grant Permissions" button
   - The button calls `openBluetoothPermissionsSettings()` which opens system settings
   - This works correctly with ApplicationContext since it uses `FLAG_ACTIVITY_NEW_TASK`

## Files Modified
1. **BluetoothManager.android.kt**
   - Simplified `requestBluetoothPermissions()` to only check permissions
   - Removed unused `findActivity()` helper method
   - Removed unused `PERMISSION_REQUEST_CODE` constant

2. **MainActivity.kt** ⚠️ Critical Fix
   - Added `ACCESS_FINE_LOCATION` to Android 12+ permission request array
   - Now requests all 4 required permissions for Android 12+

3. **AndroidManifest.xml** ⚠️ Critical Fix
   - Removed `maxSdkVersion="30"` restriction from `ACCESS_FINE_LOCATION`
   - Location permission now available for all Android API levels (needed for beacon ranging)

## Benefits
1. ✅ No more null Activity errors
2. ✅ Works correctly with ApplicationContext
3. ✅ Follows Android best practices for permission handling
4. ✅ Maintains KMP architecture principles
5. ✅ User-friendly permission flow via system settings
6. ✅ All tests pass (`./gradlew test` and `./gradlew iosX64Test`)

## Permission Flow
```
User opens UsersAroundScreen
    ↓
ViewModel calls bluetoothManager.requestBluetoothPermissions()
    ↓
Returns false if permissions missing
    ↓
UI shows error with "Grant Permissions" button
    ↓
User clicks "Grant Permissions"
    ↓
Opens system settings via openBluetoothPermissionsSettings()
    ↓
User grants permissions in system settings
    ↓
Returns to app, refreshes permission status
    ↓
Scanning works! ✅
```

