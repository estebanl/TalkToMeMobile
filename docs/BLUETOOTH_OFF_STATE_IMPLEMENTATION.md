# Bluetooth Off / Permissions Required State Implementation

## Overview
Implemented a new UI state in FindUsersScreen to display when Bluetooth is disabled or permissions are not granted, replacing the generic error message approach with a dedicated, user-friendly state screen.

## Changes Made

### 1. String Resources Added

#### English (`values/strings.xml`)
```xml
<string name="bluetooth_disabled">Bluetooth is Disabled</string>
<string name="bluetooth_disabled_message">To discover people nearby, please enable Bluetooth in your device settings.</string>
<string name="enable_bluetooth">Enable Bluetooth</string>
<string name="permissions_required">Permissions Required</string>
<string name="permissions_required_message">To discover people nearby, please grant the necessary permissions.</string>
<string name="open_settings">Open Settings</string>
```

#### Spanish (`values-es/strings.xml`)
```xml
<string name="bluetooth_disabled">Bluetooth Desactivado</string>
<string name="bluetooth_disabled_message">Para descubrir personas cercanas, por favor activa el Bluetooth en la configuración de tu dispositivo.</string>
<string name="enable_bluetooth">Activar Bluetooth</string>
<string name="permissions_required">Permisos Requeridos</string>
<string name="permissions_required_message">Para descubrir personas cercanas, por favor otorga los permisos necesarios.</string>
<string name="open_settings">Abrir Configuración</string>
```

### 2. New Composable: `BluetoothDisabledState`

Created a stateless composable that displays when Bluetooth is disabled or permissions are missing:

**Features:**
- ✅ Large circular icon (Bluetooth or Location) with error color scheme
- ✅ Clear title indicating the issue (Bluetooth disabled vs Permissions required)
- ✅ Descriptive message explaining what the user needs to do
- ✅ Action button that opens device settings to enable Bluetooth or grant permissions
- ✅ Fully localized (English and Spanish)
- ✅ Follows Material 3 design guidelines
- ✅ Stateless with state hoisting pattern

**Parameters:**
```kotlin
fun BluetoothDisabledState(
    isBluetoothDisabled: Boolean,
    isMissingPermissions: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
)
```

### 3. Updated `UsersAroundContent`

**Modified:**
- Added `hasPermissions: Boolean` parameter
- Updated conditional logic to check both `isBluetoothEnabled` and `hasPermissions`
- Shows `BluetoothDisabledState` when either condition is false
- Priority: Bluetooth/Permissions check → Idle state → Scanning state

**New Flow:**
```
1. Check if !isBluetoothEnabled || !hasPermissions
   → Show BluetoothDisabledState
2. Check if !isScanning && devices.isEmpty()
   → Show IdleState
3. Check if isScanning
   → Show ScanningState (active)
4. Else
   → Show ScanningState (inactive)
```

### 4. Updated `FindUsersScreen`

Modified to pass `hasPermissions` from `uiState` to `UsersAroundContent`:
```kotlin
UsersAroundContent(
    devices = uiState.devices,
    isScanning = uiState.isScanning,
    isBluetoothEnabled = uiState.isBluetoothEnabled,
    hasPermissions = uiState.hasPermissions, // NEW
    error = uiState.error,
    onScanToggle = { ... },
    onRequestPermissions = { viewModel.requestPermissions() },
    onDismissError = { viewModel.clearError() },
    onSendMessage = onSendMessage
)
```

### 5. Preview Composables

Added three new preview composables in FindUsersScreen.kt:

1. **PreviewBluetoothDisabledState** - Shows Bluetooth disabled state
2. **PreviewPermissionsRequiredState** - Shows permissions required state
3. Updated existing previews to include `hasPermissions` parameter

## Design Specifications

### Visual Design
- **Icon Container:** 140dp circular surface with error container color
- **Icon Size:** 64dp (Bluetooth or LocationOn icon)
- **Icon Color:** Error color from theme
- **Spacing:** 
  - 32dp between icon and title
  - 16dp between title and description
  - 32dp between description and button
- **Typography:**
  - Title: `headlineMedium` with bold weight
  - Description: `bodyLarge` with surface variant color
  - Button text: `labelLarge` with bold weight

### Button Design
- **Size:** Full width × 56dp height
- **Shape:** RoundedCornerShape(28.dp)
- **Color:** Primary color
- **Icon:** Settings icon (20dp) with 8dp spacing to text
- **Text:** Dynamic based on issue (Enable Bluetooth / Grant Permissions / Open Settings)

## User Experience

### When Bluetooth is Disabled
1. User sees Bluetooth icon in error color
2. Title: "Bluetooth is Disabled"
3. Message: "To discover people nearby, please enable Bluetooth in your device settings."
4. Button: "Open Settings" → Opens device settings

### When Permissions Are Missing
1. User sees Location icon in error color
2. Title: "Permissions Required"
3. Message: "To discover people nearby, please grant the necessary permissions."
4. Button: "Grant Permissions" → Opens app permissions settings

## Integration with Existing Code

### State Management
The new UI state integrates seamlessly with the existing `PeopleUiState` from `UsersAroundViewModel`:
```kotlin
data class PeopleUiState(
    val devices: List<BluetoothDevice> = emptyList(),
    val isScanning: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasPermissions: Boolean = false, // Used by new state
    val error: String? = null,
    ...
)
```

### Permission Flow
```
User opens FindUsersScreen
    ↓
ViewModel observes bluetoothPermissions.isBluetoothEnabled
    ↓
ViewModel observes bluetoothPermissions.hasPermissions
    ↓
If false → Shows BluetoothDisabledState
    ↓
User taps "Open Settings" / "Grant Permissions"
    ↓
ViewModel calls requestPermissions()
    ↓
Opens system settings via IBluetoothPermissions.openPermissionsSettings()
    ↓
User enables Bluetooth or grants permissions
    ↓
Returns to app, state updates automatically
    ↓
Shows IdleState (ready to scan)
```

## Best Practices Followed

1. ✅ **Stateless Composables:** BluetoothDisabledState receives all state via parameters
2. ✅ **State Hoisting:** UI state managed in ViewModel, passed down to composables
3. ✅ **Localization:** All strings in string resources (English + Spanish)
4. ✅ **Material 3 Design:** Uses theme colors, typography, and shapes
5. ✅ **Accessibility:** Proper content descriptions and semantic structure
6. ✅ **Preview Support:** Multiple preview composables for different states
7. ✅ **KMP Compatibility:** Works on both Android and iOS platforms

## Testing

### Build Verification
```bash
./gradlew clean build -x test --quiet         # ✅ Success
./gradlew test --quiet                        # ✅ Success
./gradlew :composeApp:compileDebugKotlinAndroid --quiet  # ✅ Success
./gradlew :composeApp:compileKotlinIosArm64 --quiet      # ✅ Success
```

### Manual Testing Checklist
- [ ] Test on Android device with Bluetooth disabled
- [ ] Test on Android device with permissions denied
- [ ] Test on iOS device with Bluetooth disabled
- [ ] Test on iOS device with permissions denied
- [ ] Verify "Open Settings" button opens correct settings screen
- [ ] Verify state updates when user grants permissions
- [ ] Verify Spanish translations display correctly
- [ ] Verify UI matches design mockup

## Files Modified

1. **FindUsersScreen.kt**
   - Added `BluetoothDisabledState` composable
   - Updated `UsersAroundContent` signature and logic
   - Updated `FindUsersScreen` to pass `hasPermissions`
   - Added imports for new string resources
   - Added preview composables

2. **values/strings.xml**
   - Added 6 new string resources (English)

3. **values-es/strings.xml**
   - Added 6 new string resources (Spanish)

## Future Enhancements

1. **Animation:** Add entry/exit animations for state transitions
2. **Platform-Specific Icons:** Use different icons per platform (if needed)
3. **Deep Links:** Direct deep links to specific settings screens
4. **Inline Permissions:** Request permissions directly in the UI (Android 12+)
5. **Bluetooth Quick Toggle:** Show Bluetooth quick toggle button on Android

## Related Documentation
- [BLUETOOTH_PERMISSION_FIX.md](BLUETOOTH_PERMISSION_FIX.md)
- [BLUETOOTH_PERMISSIONS_VERIFICATION.md](BLUETOOTH_PERMISSIONS_VERIFICATION.md)
- [PART1_COMPLETE_STATUS.md](PART1_COMPLETE_STATUS.md)
