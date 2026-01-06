# Token Refresh Implementation

## Overview
Implemented automatic token refresh functionality to handle JWT token expiration using refresh tokens. The system automatically refreshes tokens before they expire and applies them to all API requests.

## Changes Made

### 1. UserPreferencesManager Updates
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/datastore/UserPreferencesManager.kt`

- Added storage for `refreshToken` and `tokenExpiration`
- Updated `saveUserSession()` to accept and store refresh token and expiration
- Updated `clearUserSession()` to clear refresh token and expiration
- Added flows to access refresh token and expiration data

### 2. Network Models
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/models/User.kt`

- Added `RefreshTokenRequest` model for refresh token API calls

### 3. API Constants
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/ApiConstants.kt`

- Added `USER_REFRESH_TOKEN = "/api/user/refresh-token"` endpoint constant

### 4. UserApiService
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/api/UserApiService.kt`

- Added `refreshToken()` method to call the refresh token endpoint

### 5. TokenManager (New)
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/TokenManager.kt`

Centralized token management service that:
- Checks if tokens are expired or about to expire (5-minute buffer)
- Automatically refreshes tokens when needed
- Uses mutex to prevent concurrent refresh attempts
- Clears user session on refresh failure

### 6. AuthInterceptor (New)
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/AuthInterceptor.kt`

HTTP interceptor plugin that:
- Automatically adds Authorization header to requests
- Gets valid token from TokenManager (refreshes if needed)

### 7. HttpClientFactory
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/HttpClientFactory.kt`

- Added `createWithAuth()` method to create HTTP client with auth interceptor
- Kept original `create()` method for auth-related requests (to avoid circular dependency)

### 8. Dependency Injection
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/di/AppModule.kt`

- Added `TokenManager` singleton
- Created two HTTP clients:
  - `authClient`: For login/register/refresh endpoints (no auth header)
  - `apiClient`: For protected endpoints (includes auth interceptor)
- Updated service injections to use appropriate client

### 9. UserRepository
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/repository/UserRepository.kt`

- Updated `login()` method to save refresh token and expiration

## How It Works

1. **Login Flow:**
   - User logs in
   - Server returns: `token`, `refreshToken`, `expiration`
   - All three are stored in DataStore

2. **API Request Flow:**
   - App makes API request
   - AuthInterceptor checks if token is expired/about to expire
   - If expired, TokenManager automatically calls refresh endpoint
   - New tokens are saved to DataStore
   - Original request proceeds with valid token

3. **Token Expiration Check:**
   - Compares current time with token expiration
   - Adds 5-minute buffer (refreshes 5 minutes before expiration)
   - If refresh fails, clears user session (forces re-login)

## Architecture Decisions

1. **Two HTTP Clients:** Prevents circular dependency where TokenManager needs UserApiService which needs auth headers from TokenManager

2. **Mutex for Refresh:** Prevents multiple concurrent refresh requests if several API calls happen simultaneously

3. **Automatic Refresh:** Transparent to the rest of the application - no manual token management needed

4. **5-Minute Buffer:** Ensures tokens are refreshed before expiration, preventing failed requests

## Testing

All tests pass:
- ✅ `./gradlew test` - Android tests passed
- ✅ `./gradlew iosX64Test` - iOS tests passed

## API Specification

Based on `ApiTalkToMe.json`:

**POST /api/user/refresh-token**
- Request: `{ "refreshToken": "string" }`
- Response: Same as login - `AuthenticationResponseModel` with new token, refreshToken, and expiration

## Future Improvements

1. Could add retry logic for refresh failures
2. Could emit events when token refresh happens (for UI feedback)
3. Could add token refresh on app resume (if token expired while app was background)

