# Token Refresh Fix - Resolving 401 Errors

## Problem Description

The application was experiencing 401 (Unauthorized) errors even when the authentication token was valid and being refreshed. The issue manifested primarily in `ProfileRepository.getProfileByUsername()` and similar API calls.

## Root Cause

The problem was caused by **conflicting token management approaches**:

1. **AuthInterceptor** was configured to automatically add the `Authorization` header using `TokenManager.getValidToken()`, which properly refreshes expired tokens
2. **Repositories** were manually fetching tokens from `UserPreferencesManager.authToken.firstOrNull()` and passing them to API services
3. **API Services** were manually adding the `Authorization` header with the token passed as a parameter

This created a **race condition** where:
- The repository would fetch a potentially stale token directly from the datastore
- The API service would manually set the Authorization header with this stale token
- The AuthInterceptor would add a fresh token, but the manually-set header would override it
- The server would receive the stale token and return 401

## Solution

Removed manual token management from repositories and API services, relying entirely on the **AuthInterceptor** for token handling:

### Changed Files

#### 1. ProfileApiService
- **Removed**: `token: String` parameter from all methods
- **Removed**: Manual `header("Authorization", "Bearer $token")` calls
- **Result**: AuthInterceptor now automatically adds the correct Authorization header

#### 2. ProfileRepository
- **Removed**: `preferencesManager.authToken.firstOrNull()` calls
- **Removed**: Token validation checks
- **Result**: Simplified repository logic, automatic token refresh

#### 3. BeaconApiService
- **Removed**: `token: String` parameter from all methods (`getUserByBeaconHash`, `getNearbyUsers`, `logProximityEvent`)
- **Removed**: Manual `header("Authorization", "Bearer $token")` calls
- **Result**: Consistent authentication across all beacon endpoints

#### 4. BeaconRepository
- **Removed**: `preferencesManager.authToken.firstOrNull()` calls
- **Removed**: Token validation checks from authentication logic
- **Kept**: Username validation (still needed for API requests)
- **Result**: Cleaner code with automatic token management

## How It Works Now

```
Request Flow:
1. Repository calls API Service method (no token parameter)
2. API Service makes HTTP request using HttpClient
3. AuthInterceptor intercepts the request BEFORE sending
4. Interceptor calls TokenManager.getValidToken():
   - Checks if current token is expired
   - If expired, calls refreshTokenIfNeeded()
   - Returns valid (possibly refreshed) token
5. Interceptor adds Authorization header with valid token
6. Request is sent with correct authentication
```

## Benefits

1. **Single Source of Truth**: Token management centralized in `TokenManager`
2. **Automatic Token Refresh**: All requests automatically get fresh tokens
3. **No Race Conditions**: Token is fetched at request time, not at repository method invocation time
4. **Cleaner Code**: Repositories no longer need to handle authentication logic
5. **Consistent Behavior**: All API calls use the same authentication mechanism

## Testing

All tests pass:
- ✅ `./gradlew test`
- ✅ `./gradlew iosX64Test`

## Architecture

```
┌─────────────────┐
│   ViewModel     │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Repository    │  (No token handling)
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   API Service   │  (No token parameter)
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  HttpClient     │
└────────┬────────┘
         │
         ▼
┌─────────────────────────┐
│  AuthInterceptor        │ ◄─── TokenManager.getValidToken()
│  (onRequest)            │      ├── Checks expiration
│  - Adds Auth Header     │      ├── Refreshes if needed
└─────────────────────────┘      └── Returns valid token
```

## Related Files

- `TokenManager.kt` - Token refresh logic (unchanged)
- `AuthInterceptor.kt` - Adds Authorization header (unchanged)
- `HttpClientFactory.kt` - Creates clients with interceptor (unchanged)
- `AppModule.kt` - Dependency injection configuration (unchanged)

## Migration Notes

If other repositories or API services need to be added in the future:

1. ✅ **DO**: Use `HttpClientFactory.createWithAuth(tokenManager)` for authenticated clients
2. ✅ **DO**: Let AuthInterceptor handle authentication automatically
3. ❌ **DON'T**: Pass tokens as parameters to API service methods
4. ❌ **DON'T**: Manually add Authorization headers in API services
5. ❌ **DON'T**: Call `preferencesManager.authToken` in repositories

## Date
January 6, 2026

