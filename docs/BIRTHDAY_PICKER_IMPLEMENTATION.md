# Birthday Date Picker Implementation

## Overview
Added a modal date picker to the registration form to capture the user's birthday with proper validation ensuring users are at least 18 years old.

## Changes Made

### 1. RegisterViewModel.kt

#### Added Functions
- **`onDateSelected(dateMillis: Long)`**: Handles date selection from the date picker and updates both the display value (birthdayMillis) and the ISO 8601 formatted string for the server (birthday). Uses `formatDateToIso8601()` utility function.
- **`onDatePickerExpandedChanged(expanded: Boolean)`**: Controls the visibility of the date picker modal.

#### Updated State
- **`RegisterUiState.birthdayMillis`**: Changed default from 20 years ago to 18 years ago (minimum age requirement).

#### Updated Validation
- Added age validation in `validateForm()` to ensure users are at least 18 years old:
  ```kotlin
  state.birthdayMillis != null && !isAtLeast18YearsOld(state.birthdayMillis) -> {
      _uiState.value = state.copy(errorMessage = "You must be at least 18 years old")
      return false
  }
  ```

#### Helper Functions
- **`isAtLeast18YearsOld(birthdayMillis: Long): Boolean`**: Private helper function that validates the user is at least 18 years old.

### 2. DateTimeUtils.kt (New Utility Functions)

Added two utility functions for date formatting:

- **`formatDateForDisplay(millis: Long): String`**: Converts milliseconds to user-friendly format (MM/dd/yyyy)
- **`formatDateToIso8601(millis: Long): String`**: Converts milliseconds to ISO 8601 format for the server

These functions use the **kotlinx.datetime** library and are called as static functions throughout the app.

### 3. RegisterScreen.kt

#### Updated Imports
- Added `MutableInteractionSource` and `PressInteraction` for handling tap events on the read-only text field
- Added `import com.estebanl.talktomeappmobile.utils.formatDateForDisplay` to use the utility function

#### Updated RegisterFormFields Composable
Added new parameters:
- `birthdayMillis: Long?` - The selected birthday in milliseconds
- `isDatePickerExpanded: Boolean` - Controls the date picker modal visibility
- `onDatePickerExpandedChanged: (Boolean) -> Unit` - Callback to show/hide the date picker
- `onDateSelected: (Long) -> Unit` - Callback when a date is selected
- `formatDateForDisplay: (Long) -> String` - Function reference to the utility function for formatting dates

#### Added Date Picker UI
- **Read-only TextField**: Displays the formatted birthday with a tap interaction to open the modal
  - Uses `MutableInteractionSource` to detect taps even when the field is read-only
  - Shows formatted date using MM/dd/yyyy format
  - Styled consistently with other form fields
  
- **Modal DatePickerDialog**: Shows when the text field is tapped
  - Uses Material3's `DatePicker` component
  - Includes "OK" and "Cancel" buttons (localized)
  - Default date set to 18 years ago
  - Mode toggle disabled for cleaner UI

#### Updated Function Signatures
- `RegisterScreenContent`: Added birthday-related parameters to pass through to `RegisterFormFields`
- `RegisterScreen`: Passes ViewModel state and callbacks to `RegisterScreenContent`

#### Updated Previews
- `PreviewRegisterFormFields`: Added birthday parameters with sample data
- `PreviewRegisterScreenContent`: Added birthday parameters with sample data

## Date Handling

### Display Format (User-Facing)
- Format: **MM/dd/yyyy** (e.g., "01/22/2000")
- Implementation: Uses **kotlinx.datetime** library's `Instant.fromEpochMilliseconds()` and `toLocalDateTime()` API
- Location: **`utils/DateTimeUtils.kt`** as a utility function
- Simple 4-line implementation:

```kotlin
fun formatDateForDisplay(millis: Long): String {
    val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(millis)
    val localDate = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
    val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
    return "${pad(localDate.monthNumber)}/${pad(localDate.dayOfMonth)}/${localDate.year}"
}
```

### Server Format (API)
- Format: **ISO 8601** (e.g., "2000-01-22T12:00:00.000Z")
- Implementation: Uses **kotlinx.datetime** library's `Instant.toString()` method
- Location: **`utils/DateTimeUtils.kt`** as a utility function
- Single line implementation:

```kotlin
fun formatDateToIso8601(millis: Long): String {
    return kotlinx.datetime.Instant.fromEpochMilliseconds(millis).toString()
}
```

### Usage
Both functions are now **utility functions** in `DateTimeUtils.kt` and can be called as static functions:
- In **RegisterViewModel**: `formatDateToIso8601(dateMillis)` is used when handling date selection
- In **RegisterScreen**: `::formatDateForDisplay` is passed as a function reference to composables and previews

**Note**: The initial implementation used manual date calculations (leap years, days in month, etc.) spanning 50+ lines. This was replaced with the simple kotlinx.datetime API which is already a project dependency and provides the same functionality in just a few lines. The functions were then refactored from being ViewModel methods to being utility functions for better reusability.

## Validation

### Age Requirement
- Minimum age: **18 years old**
- Validation occurs in `validateForm()` before registration
- Error message: "You must be at least 18 years old"
- Default birthday is set to exactly 18 years ago

### Calculation
Uses `Clock.System.now()` for current time and subtracts 18 years worth of milliseconds:
```kotlin
val eighteenYearsInMillis = (365.25 * 18).days.inWholeMilliseconds
return (now - birthdayMillis) >= eighteenYearsInMillis
```

## String Resources

Uses existing localized strings:
- `birthday` - Field label ("Birthday" / "Cumpleaños")
- `select_your_birthday` - Placeholder text
- `ok` - Confirm button
- `cancel` - Cancel button

## Testing

### Compilation Tests
✅ Android: `./gradlew :composeApp:compileDebugKotlinAndroid`
✅ iOS: `./gradlew :composeApp:compileKotlinIosArm64`
✅ Unit Tests: `./gradlew test`

### Manual Testing Checklist
- [ ] Date picker opens when tapping the birthday field
- [ ] Selected date is displayed in MM/dd/yyyy format
- [ ] Date picker shows with a default date of 18 years ago
- [ ] "OK" button confirms the selection and closes the modal
- [ ] "Cancel" button closes the modal without changing the date
- [ ] Registration fails with proper error message if user is under 18
- [ ] Registration succeeds with valid birthday (18+ years old)
- [ ] Birthday is sent to the server in ISO 8601 format

## User Experience

1. User taps on the "Birthday" field
2. A modal date picker appears with a default date of 18 years ago
3. User scrolls to select their birth date
4. User taps "OK" to confirm or "Cancel" to dismiss
5. The formatted date (MM/dd/yyyy) appears in the text field
6. Upon registration, the date is validated (must be 18+)
7. If valid, the date is sent to the server in ISO 8601 format

## Notes

- The date picker is **modal** (blocks interaction with other UI elements)
- The text field is **read-only** (no manual text entry, only picker selection)
- All date calculations are done without platform-specific APIs for KMP compatibility
- Leap years are correctly handled in date formatting
- The implementation follows Material3 design guidelines
- State is properly hoisted to the ViewModel following best practices
