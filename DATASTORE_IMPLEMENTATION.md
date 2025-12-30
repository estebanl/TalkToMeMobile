# DataStore Implementation Guide

## Overview
This project implements DataStore Preferences for persistent data storage across Android and iOS platforms using Kotlin Multiplatform.

## Architecture

### Files Structure
```
composeApp/src/
├── commonMain/kotlin/.../datastore/
│   ├── DataStoreFactory.kt              # Expect declaration
│   ├── UserPreferencesManager.kt        # Main preferences manager
│   └── UserPreferencesExtensions.kt     # Helper extensions
├── androidMain/kotlin/.../datastore/
│   └── DataStoreFactory.android.kt      # Android implementation
└── iosMain/kotlin/.../datastore/
    └── DataStoreFactory.ios.kt          # iOS implementation
```

## Components

### 1. DataStoreFactory
Platform-specific factory for creating DataStore instances.

**Android**: Uses Context-based DataStore delegate
**iOS**: Uses file-based DataStore with document directory

### 2. UserPreferencesManager
Main class for managing user preferences with the following features:

#### Stored Preferences:
- `authToken`: User authentication token
- `userId`: User identifier
- `userEmail`: User email address
- `userName`: User name
- `isLoggedIn`: Login status
- `fcmToken`: Firebase Cloud Messaging token

#### Methods:

**Individual Setters:**
```kotlin
suspend fun saveAuthToken(token: String)
suspend fun saveUserId(userId: String)
suspend fun saveUserEmail(email: String)
suspend fun saveUserName(name: String)
suspend fun setLoggedIn(isLoggedIn: Boolean)
suspend fun saveFcmToken(token: String)
```

**Batch Operations:**
```kotlin
suspend fun saveUserSession(
    authToken: String,
    userId: String,
    email: String,
    userName: String
)

suspend fun clearUserSession()
suspend fun clearAll()
```

**Flow Properties:**
```kotlin
val authToken: Flow<String?>
val userId: Flow<String?>
val userEmail: Flow<String?>
val userName: Flow<String?>
val isLoggedIn: Flow<Boolean>
val fcmToken: Flow<String?>
```

### 3. UserPreferencesExtensions
Helper extension functions for easier access:

```kotlin
suspend fun UserPreferencesManager.getAuthTokenOrNull(): String?
suspend fun UserPreferencesManager.getUserIdOrNull(): String?
suspend fun UserPreferencesManager.isUserLoggedIn(): Boolean
suspend fun UserPreferencesManager.getFcmTokenOrNull(): String?
```

## Usage Examples

### 1. Dependency Injection (Koin)
The DataStore and UserPreferencesManager are already configured in the DI modules:

**Android Module:**
```kotlin
fun androidModule(context: Context) = module {
    single { createDataStore(context) }
    // ...
}
```

**iOS Module:**
```kotlin
fun iosModule() = module {
    single { createDataStore() }
    // ...
}
```

**Common Module:**
```kotlin
fun appModule() = module {
    single { UserPreferencesManager(get()) }
    // ...
}
```

### 2. In Repository
```kotlin
class UserRepository(
    private val userApiService: UserApiService,
    private val preferencesManager: UserPreferencesManager
) {
    suspend fun login(email: String, password: String): Result<AuthenticationResponseModel> {
        // ... API call ...
        
        // Save session data
        preferencesManager.saveUserSession(
            authToken = authData.token ?: "",
            userId = authData.userKey ?: "",
            email = authData.emailUser ?: email,
            userName = authData.userName ?: email
        )
        
        return Result.success(authData)
    }
    
    suspend fun logout() {
        preferencesManager.clearUserSession()
    }
}
```

### 3. In ViewModel
```kotlin
class MyViewModel(
    private val preferencesManager: UserPreferencesManager
) : ViewModel() {
    
    val isLoggedIn: StateFlow<Boolean> = preferencesManager.isLoggedIn
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )
    
    val userEmail: StateFlow<String?> = preferencesManager.userEmail
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    
    fun checkLoginStatus() {
        viewModelScope.launch {
            val isLoggedIn = preferencesManager.isUserLoggedIn()
            if (isLoggedIn) {
                val token = preferencesManager.getAuthTokenOrNull()
                // Use token for API calls
            }
        }
    }
}
```

### 4. In Composable UI
```kotlin
@Composable
fun UserProfileScreen(
    preferencesManager: UserPreferencesManager = koinInject()
) {
    val userEmail by preferencesManager.userEmail.collectAsState(initial = null)
    val userName by preferencesManager.userName.collectAsState(initial = null)
    val isLoggedIn by preferencesManager.isLoggedIn.collectAsState(initial = false)
    
    Column {
        if (isLoggedIn) {
            Text("Welcome, $userName")
            Text("Email: $userEmail")
        } else {
            Text("Please log in")
        }
    }
}
```

## Best Practices

### 1. Use Flows for Reactive Updates
```kotlin
// Observe changes reactively
preferencesManager.isLoggedIn.collect { loggedIn ->
    if (loggedIn) {
        // Navigate to home screen
    } else {
        // Navigate to login screen
    }
}
```

### 2. Batch Updates When Possible
```kotlin
// ✅ Good - Single transaction
preferencesManager.saveUserSession(token, userId, email, userName)

// ❌ Avoid - Multiple transactions
preferencesManager.saveAuthToken(token)
preferencesManager.saveUserId(userId)
preferencesManager.saveUserEmail(email)
preferencesManager.saveUserName(userName)
```

### 3. Handle Null Values
```kotlin
val token = preferencesManager.getAuthTokenOrNull()
if (token != null) {
    // Use token
} else {
    // Handle missing token
}
```

### 4. Clear Data on Logout
```kotlin
suspend fun logout() {
    preferencesManager.clearUserSession()
    // Or clear everything:
    // preferencesManager.clearAll()
}
```

### 5. Initialize Early
DataStore is initialized automatically through Koin DI when the app starts, ensuring it's ready for use throughout the app lifecycle.

## Platform-Specific Details

### Android
- Uses `preferencesDataStore` delegate
- Stores data in: `/data/data/<package>/files/datastore/user_preferences.preferences_pb`
- Requires Context to create DataStore

### iOS
- Uses `PreferenceDataStoreFactory.createWithPath()`
- Stores data in: `<Documents Directory>/user_preferences.preferences_pb`
- No additional setup required

## Testing
To test DataStore functionality:

```kotlin
class UserPreferencesManagerTest {
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var preferencesManager: UserPreferencesManager
    
    @Before
    fun setup() {
        // Use test DataStore
        dataStore = PreferenceDataStoreFactory.createWithPath(
            produceFile = { "test_preferences.preferences_pb".toPath() }
        )
        preferencesManager = UserPreferencesManager(dataStore)
    }
    
    @Test
    fun `test save and retrieve auth token`() = runTest {
        val testToken = "test_token_123"
        preferencesManager.saveAuthToken(testToken)
        
        val retrievedToken = preferencesManager.getAuthTokenOrNull()
        assertEquals(testToken, retrievedToken)
    }
    
    @After
    fun tearDown() {
        // Clean up test file
        runBlocking {
            preferencesManager.clearAll()
        }
    }
}
```

## Troubleshooting

### Issue: DataStore not initialized
**Solution**: Ensure Koin modules are properly initialized in both Android and iOS entry points.

### Issue: Data not persisting
**Solution**: Check that suspend functions are called within a coroutine scope.

### Issue: Concurrent modification
**Solution**: DataStore handles concurrency automatically. Always use the provided API methods.

## Migration from Other Storage Solutions

If migrating from SharedPreferences (Android) or UserDefaults (iOS):

1. Create a migration function:
```kotlin
suspend fun migrateFromLegacyStorage(
    legacyToken: String?,
    legacyUserId: String?
) {
    if (legacyToken != null && legacyUserId != null) {
        preferencesManager.saveAuthToken(legacyToken)
        preferencesManager.saveUserId(legacyUserId)
        // Clear legacy storage
    }
}
```

2. Call during app initialization
3. Remove legacy storage code

## References

- [DataStore Official Documentation](https://developer.android.com/topic/libraries/architecture/datastore)
- [Kotlin Multiplatform DataStore](https://developer.android.com/jetpack/androidx/releases/datastore)

