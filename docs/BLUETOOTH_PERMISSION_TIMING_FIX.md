# Bluetooth Permission Timing Fix

## Problem
Previously, the app was requesting Bluetooth permissions immediately when the app was installed and opened, which created a poor user experience. Users were being asked for permissions before understanding why the app needed them or before they had even logged in.

## Solution
Implemented a delayed permission request strategy that only asks for Bluetooth permissions after the user successfully logs in.

## Implementation Details

### 1. MainActivity.kt Changes
- **Removed**: Immediate `requestBluetoothPermissions()` call from `onCreate()`
- **Added**: Callback parameter `onRequestBluetoothPermissions` passed to the `App()` composable
- The `requestBluetoothPermissions()` method remains private and is invoked via callback

### 2. App.kt Changes
- **Added**: Optional parameter `onRequestBluetoothPermissions: (() -> Unit)? = null` to the `App()` composable
- **Modified**: LoginScreen's `onLoginSuccess` callback now invokes the Bluetooth permission request before navigating to the main screen
- The callback is invoked right after successful login: `onRequestBluetoothPermissions?.invoke()`

### 3. Flow
1. User opens app → No permission request
2. User navigates to login screen → No permission request
3. User enters credentials and logs in successfully → **Permission request triggered**
4. After permissions are handled, user navigates to PeopleRoute (main screen)

## Benefits

### User Experience
- Users understand the context before being asked for permissions
- Permission request happens only for authenticated users
- Better app flow and reduced permission denial rates

### Technical
- Maintains KMP architecture compatibility
- Android-specific permission handling stays in MainActivity
- Common code (App.kt) remains platform-agnostic with optional callback
- iOS handles permissions automatically when Bluetooth is first accessed

## Platform Differences

### Android
- Explicitly requests permissions via `ActivityResultContracts.RequestMultiplePermissions()`
- Permissions required:
  - Android 12+ (API 31+): `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`
  - Android 11 and below: `BLUETOOTH`, `BLUETOOTH_ADMIN`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`

### iOS
- No code changes needed
- Permissions declared in `Info.plist`
- System automatically requests permissions when Bluetooth is first accessed
- The `onRequestBluetoothPermissions` callback is optional and not used on iOS

## Testing Checklist
- [ ] Fresh install: Verify no permission request on app open
- [ ] Login flow: Verify permission request appears after successful login
- [ ] Permission granted: Verify app functions normally
- [ ] Permission denied: Verify app handles denial gracefully
- [ ] Already logged in: Verify existing sessions don't trigger permission request again

## Future Enhancements
Consider adding:
1. Rationale dialog before permission request explaining why Bluetooth is needed
2. In-app settings to re-request permissions if previously denied
3. Graceful degradation if permissions are not granted
4. Permission status tracking to avoid redundant requests

