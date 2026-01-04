# User Registration Feature Implementation

## Overview
This document describes the implementation of the user registration feature with form UI and instrumentation testing for the TalkToMe app.

## Components Implemented

### 1. Data Models
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/models/User.kt`

Added `RegisterRequestModel` with the following fields:
- email: String
- password: String
- name: String
- surName: String
- userName: String
- birthday: String (ISO 8601 format)
- genderId: String (UUID)
- fcmToken: String
- profileDescription: String? (optional)
- whoCanTalk: String? (optional)

### 2. API Service
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/api/UserApiService.kt`

Added `register()` function that:
- Sends multipart/form-data request to `/api/user/register`
- Maps RegisterRequestModel fields to form data
- Returns `CustomResponse<String>`

### 3. Repository Layer
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/repository/UserRepository.kt`

Added `register()` function that:
- Takes individual registration parameters
- Creates RegisterRequestModel
- Calls UserApiService.register()
- Returns Result<String> for success/failure handling

### 4. ViewModel
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/RegisterViewModel.kt`

Implements:
- `RegisterUiState` data class for form state management
- Individual field change handlers (onEmailChanged, onPasswordChanged, etc.)
- Form validation:
  - Email format validation
  - Password length (min 6 characters)
  - Password confirmation matching
  - Required field validation
- `register()` function for submission
- Loading state management
- Error/success message handling

### 5. UI Screen
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/screens/RegisterScreen.kt`

Features:
- Scrollable form with 11 input fields
- Material 3 design
- Password fields with visual transformation
- Loading indicator on submit button
- Snackbar for error/success messages
- Form field disabling during submission
- Callback for registration success

### 6. Dependency Injection
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/di/AppModule.kt`

Added:
- RegisterViewModel to Koin module

### 7. App Entry Point
**File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/App.kt`

Updated to display RegisterScreen as the main screen.

### 8. Instrumentation Tests
**File**: `composeApp/src/androidInstrumentedTest/kotlin/com/estebanl/talktomeappmobile/ui/screens/RegisterScreenTest.kt`

Test cases:
1. `registerScreen_displaysAllFormFields()` - Verifies all form fields are displayed
2. `registerScreen_registerButtonIsEnabled()` - Verifies register button is enabled initially
3. `registerScreen_canEnterTextInAllFields()` - Tests text input functionality
4. `registerScreen_showsErrorWhenEmailIsEmpty()` - Tests validation for empty email
5. `registerScreen_showsErrorWhenPasswordsDoNotMatch()` - Tests password matching validation
6. `registerScreen_showsErrorForInvalidEmailFormat()` - Tests email format validation
7. `registerScreen_showsLoadingIndicatorWhenSubmitting()` - Tests loading state

### 9. Build Configuration
**File**: `composeApp/build.gradle.kts`

Added:
- testInstrumentationRunner configuration
- androidInstrumentedTest source set with dependencies:
  - JUnit
  - AndroidX Test Extensions
  - Espresso Core
  - Compose UI Test (with OptIn annotation)
  - Koin Test
  - Kotlinx Coroutines Test

## API Endpoint Details
Based on the Postman collection analysis:

**Endpoint**: POST `/api/user/register`

**Content-Type**: `multipart/form-data`

**Request Fields**:
- email (required)
- password (required)
- name (required)
- surName (required)
- userName (required)
- birthday (required) - Format: ISO 8601 (e.g., "1995-12-12T13:19:39.292Z")
- genderId (required) - UUID format
- fcmToken (required)
- profileDescription (optional)
- whoCanTalk (optional) - UUID format

**Response**: `CustomResponse<String>`
- success: Boolean
- errorCode: Int
- message: String
- data: String

## Validation Rules
1. Email: Required, must contain "@" and "."
2. Password: Required, minimum 6 characters
3. Confirm Password: Must match password
4. Name: Required
5. Surname: Required
6. Username: Required
7. Birthday: Required (ISO 8601 format)
8. Gender ID: Required (UUID)
9. FCM Token: Required
10. Profile Description: Optional
11. Who Can Talk: Optional (UUID)

## Testing Strategy
- Unit tests in ViewModel for validation logic
- Instrumentation tests for UI interaction
- Form field display verification
- Input handling tests
- Validation error message tests
- Loading state verification

## Next Steps
1. Run `./gradlew test` to execute all tests
2. Run `./gradlew connectedAndroidTest` for instrumentation tests on device/emulator
3. Add navigation to login screen after successful registration
4. Implement gender selection dropdown (fetch from GenderApiService)
5. Add date picker for birthday field
6. Implement FCM token generation
7. Add photo upload functionality (optional, as per API spec)

