# Start Chat Dialog Refactor

## Overview
Refactored `StartChatScreen.kt` to be a dialog with a polished UI that matches the design specification. The dialog is now displayed when users want to initiate a chat with nearby users.

## Changes Made

### 1. Routes.kt - Updated StartChatRoute
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/Routes.kt`

Added additional fields to `StartChatRoute` to support the new dialog design:
- `fullName: String` - User's full name for display
- `username: String` - Username (for reference)
- `profilePhotoUrl: String?` - Optional profile photo URL
- `distance: String?` - Optional distance information

### 2. StartChatScreen.kt - Complete Dialog UI
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/screens/StartChatScreen.kt`

Completely redesigned the screen as a full-featured dialog with:
- **Dialog wrapper** using `Dialog` composable with `DialogProperties(usePlatformDefaultWidth = false)`
- **White rounded card** (24dp corner radius) with proper padding
- **Drag handle** at the top center (gray bar)
- **Close button** (X) in the top right corner
- **Profile photo or initials** (100dp circular)
  - Shows AsyncImage if `profilePhotoUrl` is provided
  - Falls back to initials in a teal circle
- **Active status indicator** (green dot) at bottom-right of profile photo
- **User name header** using string resource with formatting
- **Status row** showing:
  - Location icon + distance (if available)
  - Bullet separator
  - "Active now" text
- **Message input field**:
  - Multi-line OutlinedTextField (120dp height)
  - Rounded corners (16dp)
  - Light gray background (#F5F5F5)
  - Placeholder text: "Say something nice…"
- **Location hint** text below input
- **Send button**:
  - Full width with 56dp height
  - Rounded pill shape (28dp radius)
  - Teal color (#70D9D3)
  - Location icon + "Send Message" text
  - Shows CircularProgressIndicator when sending
  - Disabled when message is empty or sending
- **Snackbar integration** for success/error messages
- **Auto-dismiss** on successful message send

### 3. PeopleScreen.kt - Callback Signature Update
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/screens/PeopleScreen.kt`

Updated callback signatures throughout to pass complete `BluetoothDevice` object:
- `PeopleScreen`: Changed from `(String?, String?, String?) -> Unit` to `(BluetoothDevice) -> Unit`
- `UsersAroundContent`: Same signature update
- `DeviceListContent`: Same signature update
- `DeviceList`: Same signature update
- `BluetoothDeviceItem`: Same signature update
- Button onClick now passes `device` instead of individual fields

**Benefits**:
- Simpler API (one parameter instead of three)
- Access to all device properties (distance, profilePhotoUrl, etc.)
- More maintainable and extensible

### 4. App.kt - Navigation Changes
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/App.kt`

#### Changed StartChatRoute to Dialog Navigation
- Changed from `composable<StartChatRoute>` to `dialog<StartChatRoute>`
- Added `onDismiss` callback that pops the back stack
- Passes all user information to StartChatScreen

#### Updated PeopleScreen Navigation
- Changed callback from receiving 3 nullable strings to receiving `BluetoothDevice`
- Constructs complete `StartChatRoute` with all user information:
  - `userId`: Required (falls back to empty string)
  - `fullName`: Falls back to `device.name` if not available
  - `username`: Falls back to empty string
  - `profilePhotoUrl`: Optional
  - `distance`: Optional

### 5. String Resources - New Translations
**Files**:
- `composeApp/src/commonMain/composeResources/values/strings.xml` (English)
- `composeApp/src/commonMain/composeResources/values-es/strings.xml` (Spanish)

Added new string resources for the dialog:
- `start_chat_with` - "Start a chat with %s" / "Inicia un chat con %s"
- `meters_away` - "%sm away" / "A %sm"
- `active_now` - "Active now" / "Activo ahora"
- `say_something_nice` - "Say something nice…" / "Di algo agradable…"
- `message_location_hint` - "Message will be sent with your current location" / "El mensaje se enviará con tu ubicación actual"
- `send_message` - "Send Message" / "Enviar Mensaje"

## Design Specifications

### Colors
- Background: White (#FFFFFF)
- Primary (Teal): #70D9D3
- Text (Dark): #1E1E1E
- Text (Light/Hint): #BDBDBD
- Drag Handle: #E0E0E0
- Input Background: #F5F5F5
- Active Indicator: #4CAF50 (Green)

### Dimensions
- Dialog width: 90% of screen width
- Dialog padding: 24dp
- Profile photo: 100dp diameter
- Active indicator: 20dp diameter
- Message input height: 120dp
- Send button height: 56dp
- Border radius (dialog): 24dp
- Border radius (button): 28dp (pill shape)
- Border radius (input): 16dp

### Typography
- Title (name): 24sp, Bold
- Status text: 14sp, Medium
- Hint text: 12sp
- Button text: 16sp, Bold

## User Flow

1. User taps message button on a nearby user in PeopleScreen
2. `onRequestNotificationPermissions()` is called
3. Navigation to StartChatRoute with full user details
4. Dialog appears with animation
5. User sees profile, distance, and active status
6. User types message in text field
7. User taps "Send Message" button
8. Loading indicator shows during send
9. On success:
   - Success snackbar appears
   - Dialog auto-dismisses
10. On error:
   - Error snackbar appears
   - Dialog stays open for retry

## Testing

### Manual Testing Checklist
- [ ] Dialog appears correctly when tapping message button
- [ ] Profile photo loads correctly (or shows initials fallback)
- [ ] Distance and active status display properly
- [ ] User can type in message field
- [ ] Send button is disabled when message is empty
- [ ] Send button shows loading indicator during send
- [ ] Success message dismisses dialog
- [ ] Error message keeps dialog open
- [ ] Close button dismisses dialog
- [ ] Tap outside dialog dismisses it (default DialogProperties behavior)
- [ ] All text is properly localized (English/Spanish)

### Devices to Test
- Physical Android device (Bluetooth nearby users)
- Physical iOS device (Bluetooth nearby users)
- iOS Simulator (UI only)
- Android Emulator (UI only)

## Architecture Compliance

✅ **State Hoisting**: Screen is stateless, all state managed by `StartChatViewModel`
✅ **Localization**: All strings use `stringResource()`
✅ **No Nested Scaffold**: Dialog does not use Scaffold
✅ **expect/actual Pattern**: Uses platform-agnostic Compose Multiplatform APIs
✅ **Koin Dependency Injection**: ViewModel injected with `koinViewModel()`
✅ **Preview Functions**: Included preview function for development

## Future Enhancements

Potential improvements for future iterations:
1. Add animation for dialog enter/exit
2. Show user's bio or additional info
3. Add quick message suggestions
4. Include mutual friends/connections count
5. Show last active timestamp
6. Add message templates
7. Character counter for message input
8. Support for emojis picker
