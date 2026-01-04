# Login Endpoint Update Summary

## Overview
Updated the login functionality to match the latest API specification from `ApiTalkToMe.json`. The API endpoint has changed both the request and response structure.

## API Changes
Based on `ApiTalkToMe.json` schema analysis:

### Request Changes:
**Previous Implementation:**
- Used `UserCredentialsModel` with `email` field
- Request body: `{ email: string, password: string }`

**New Implementation:**
- Uses new `LoginRequest` model with `identifier` field
- Request body: `{ identifier: string, password?: string }`

### Response Changes:
**Previous Implementation:**
- `AuthenticationResponseModel` included: `token`, `expiration`, `userName`, `refreshToken`, `emailUser`, `connectionId`, `genderId`, `userKey`

**New Implementation:**
- Removed fields: `connectionId`, `userKey`
- Current fields: `token`, `expiration`, `userName`, `refreshToken`, `emailUser`, `genderId`

### API Specification:

**Endpoint**: POST `/api/user/login`

**Request Schema (LoginRequest)**:
```json
{
  "required": ["identifier"],
  "type": "object",
  "properties": {
    "identifier": {
      "type": "string"
    },
    "password": {
      "type": "string",
      "nullable": true
    }
  }
}
```

**Response Schema (AuthenticationResponseModel)**:
```json
{
  "type": "object",
  "properties": {
    "token": {
      "type": "string",
      "nullable": true
    },
    "expiration": {
      "type": "string",
      "format": "date-time"
    },
    "userName": {
      "type": "string",
      "nullable": true
    },
    "refreshToken": {
      "type": "string",
      "nullable": true
    },
    "emailUser": {
      "type": "string",
      "nullable": true
    },
    "genderId": {
      "type": "string",
      "nullable": true
    }
  }
}
```

## Files Modified

### 1. User.kt
**Location**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/models/User.kt`

**Changes**:
- Added new `LoginRequest` data class with `identifier` and `password` fields
- Updated `AuthenticationResponseModel` to remove `connectionId` and `userKey` fields
- Kept `UserCredentialsModel` for registration (unchanged)

```kotlin
@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String? = null
)

@Serializable
data class AuthenticationResponseModel(
    val token: String? = null,
    val expiration: String? = null,
    val userName: String? = null,
    val refreshToken: String? = null,
    val emailUser: String? = null,
    val genderId: String? = null
)
```

### 2. UserApiService.kt
**Location**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/api/UserApiService.kt`

**Changes**:
- Updated `login()` method parameter from `UserCredentialsModel` to `LoginRequest`
- No changes to request/response handling

```kotlin
suspend fun login(credentials: LoginRequest): CustomResponse<AuthenticationResponseModel> {
    return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_LOGIN}") {
        contentType(ContentType.Application.Json)
        setBody(credentials)
    }.body()
}
```

### 3. UserRepository.kt
**Location**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/repository/UserRepository.kt`

**Changes**:
- Added import for `LoginRequest`
- Updated `login()` method to create `LoginRequest` instead of `UserCredentialsModel`
- Changed from using `authData.userKey` to `authData.userName` for userId
- The `userName` field now serves as the unique user identifier

```kotlin
suspend fun login(email: String, password: String): Result<AuthenticationResponseModel> {
    return try {
        val loginRequest = LoginRequest(
            identifier = email,
            password = password
        )
        val response = userApiService.login(loginRequest)
        
        if (response.isSuccess && response.data != null) {
            val authData = response.data
            preferencesManager.saveUserSession(
                authToken = authData.token ?: "",
                userId = authData.userName ?: email,  // Changed from userKey to userName
                email = authData.emailUser ?: email,
                userName = authData.userName ?: email
            )
            // ... rest of the logic
        }
    }
}
```

## Impact Analysis

### User Identification Change:
- **Previous**: Used `userKey` as the unique user identifier
- **Current**: Uses `userName` as the unique user identifier
- **Justification**: The API no longer provides `userKey`, and `userName` is the standard unique identifier used throughout the system

### Removed Fields:
- **`connectionId`**: No longer returned by the API (was not actively used in the codebase)
- **`userKey`**: Replaced with `userName` as the user identifier

## Testing
✅ All Android tests passed: `./gradlew test`
✅ All iOS tests passed: `./gradlew iosX64Test`
✅ No compilation errors
✅ No unused imports

## Backward Compatibility
- The `identifier` field accepts the user's email address, maintaining backward compatibility with the existing UI layer
- The `LoginViewModel` and `LoginScreen` continue to work without any changes as they still pass email and password to the repository
- User sessions will now be identified by `userName` instead of `userKey`, which is a more semantic identifier

## Notes
- The API now uses `identifier` instead of `email`, allowing for more flexible authentication (could be email, username, or other identifiers)
- Password is now nullable in the API spec, potentially supporting passwordless authentication in the future
- The public interface of `UserRepository.login()` remains unchanged (still accepts email and password)
- The removal of `userKey` simplifies the authentication model by using `userName` as the primary identifier throughout the system

