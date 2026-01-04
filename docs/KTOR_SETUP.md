# Ktor Network Setup

This document describes the Ktor network layer setup for the TalkToMe application.

## Architecture

The network layer is structured in `commonMain` for maximum code reuse between iOS and Android:

```
composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/
├── data/
│   ├── network/
│   │   ├── HttpClientFactory.kt          # Ktor client configuration
│   │   ├── ApiConstants.kt               # API base URL and endpoints
│   │   ├── api/                          # API service classes
│   │   │   ├── UserApiService.kt
│   │   │   ├── ProfileApiService.kt
│   │   │   ├── FirebaseApiService.kt
│   │   │   ├── GenderApiService.kt
│   │   │   └── WalkingViewApiService.kt
│   │   └── models/                       # Data models
│   │       ├── Common.kt
│   │       ├── User.kt
│   │       ├── Profile.kt
│   │       ├── Firebase.kt
│   │       └── Other.kt
│   └── repository/
│       └── UserRepository.kt             # Example repository
```

## Dependencies

The following dependencies have been added:

### Ktor Client
- `ktor-client-core` - Core Ktor client
- `ktor-client-content-negotiation` - JSON content negotiation
- `ktor-serialization-kotlinx-json` - Kotlinx serialization support
- `ktor-client-logging` - Request/response logging
- `ktor-client-android` - Android engine (androidMain)
- `ktor-client-darwin` - iOS engine (iosMain)

### Serialization
- `kotlinx-serialization-json` - JSON serialization

### Coroutines
- `kotlinx-coroutines-core` - Coroutines support
- `kotlinx-coroutines-android` - Android coroutines (androidMain)

## Usage Examples

### 1. Using API Services Directly

```kotlin
class MyViewModel(
    private val userApiService: UserApiService
) : ViewModel() {
    
    fun login(userName: String, password: String) {
        viewModelScope.launch {
            try {
                val credentials = UserCredentialsModel(userName, password)
                val response = userApiService.login(credentials)
                
                if (response.isSuccess && response.data != null) {
                    // Handle success
                    println("Login successful: ${response.data.token}")
                } else {
                    // Handle error
                    println("Login failed: ${response.message}")
                }
            } catch (e: Exception) {
                // Handle network error
                println("Network error: ${e.message}")
            }
        }
    }
}
```

### 2. Using Repository Pattern (Recommended)

```kotlin
class MyViewModel(
    private val userRepository: UserRepository
) : ViewModel() {
    
    fun login(userName: String, password: String) {
        viewModelScope.launch {
            userRepository.login(userName, password)
                .onSuccess { authResponse ->
                    // Handle success
                    println("Token: ${authResponse.token}")
                }
                .onFailure { error ->
                    // Handle error
                    println("Error: ${error.message}")
                }
        }
    }
}
```

### 3. Dependency Injection with Koin

All network components are automatically injected via Koin. To use them in your ViewModels:

```kotlin
class MyViewModel(
    private val userApiService: UserApiService,
    private val profileApiService: ProfileApiService,
    private val userRepository: UserRepository
) : ViewModel() {
    // Your code here
}
```

Register your ViewModel in the Koin module:

```kotlin
fun appModule() = module {
    // ... existing network definitions
    
    viewModel { MyViewModel(get(), get(), get()) }
}
```

## Available API Services

### UserApiService
- `login(credentials)` - User login
- `verifyEmail(email, code)` - Verify email with code
- `forgotPassword(email)` - Request password reset
- `resetPassword(model)` - Reset password
- `getTalkedLocations(userName)` - Get talked locations
- `getRankingByFilter(filter)` - Get ranking by filter
- `getRankingByUserNameAll(userName)` - Get user ranking
- `getUsersFoundByBluetooth(count)` - Get bluetooth users

### ProfileApiService
- `getProfileByUsername(username)` - Get profile by username
- `getProfilesByUserNames(model)` - Get multiple profiles
- `updateWhoCanTalk(model)` - Update who can talk settings

### FirebaseApiService
- `sendMessage(request)` - Send message
- `connect(userName)` - Connect user
- `disconnect(userName)` - Disconnect user
- `updateFcmToken(userName, model)` - Update FCM token
- `deleteMessage(request)` - Delete message

### GenderApiService
- `getAllGenders()` - Get all genders

### WalkingViewApiService
- `getWalkingView(username)` - Get walking view
- `createWalkingView(model)` - Create walking view

## API Configuration

The base URL is configured in `ApiConstants.kt`:

```kotlin
const val BASE_URL = "https://talk2me-api.grayplant-6958582b.eastus.azurecontainerapps.io"
```

To change the base URL (e.g., for development), modify this constant.

## HTTP Client Configuration

The HTTP client is configured with:
- JSON content negotiation (kotlinx.serialization)
- Logging (all requests/responses)
- Lenient JSON parsing (ignores unknown keys)

To customize the client, edit `HttpClientFactory.kt`.

## Error Handling

All API responses follow the `CustomResponse<T>` format:

```kotlin
data class CustomResponse<T>(
    val data: T? = null,
    val message: String? = null,
    val isSuccess: Boolean = false,
    val statusCode: Int? = null
)
```

Always check `isSuccess` before accessing `data`.

## Testing

To test the network layer:

```bash
./gradlew test
./gradlew iosX64Test
```

## Notes

- All network code is in `commonMain` and shared between iOS and Android
- Platform-specific HTTP engines are automatically used (OkHttp for Android, NSURLSession for iOS)
- All models use `@Serializable` annotation for JSON serialization
- Coroutines are used for asynchronous operations

