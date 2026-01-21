# Gender Cache Service Implementation

## Overview
Implemented background gender data preloading with automatic retry mechanism, in-memory caching, and error handling to improve user experience during registration.

## Implementation Date
January 21, 2026

## Components Created

### 1. GenderCacheService (`data/service/GenderCacheService.kt`)
A singleton service that manages gender data caching with the following features:

#### Features
- **Automatic Background Loading**: Loads gender data immediately when the service is instantiated in `init` block
- **Retry Strategy**: Attempts up to 3 times (1 initial + 2 retries) with 2-second delays between attempts
- **In-Memory Cache**: Stores data in `StateFlow` for the duration of the app session
- **Error Handling**: Exposes errors to UI for user-initiated retry
- **Thread Safety**: Uses coroutines with `SupervisorJob` and `Dispatchers.Default`

#### StateFlow Properties
```kotlin
val genders: StateFlow<List<GenderModel>>  // Cached gender list
val isLoading: StateFlow<Boolean>          // Loading state
val error: StateFlow<String?>              // Error message (null if no error)
```

#### Public Methods
```kotlin
fun retry()  // Manually trigger reload (called by UI on error)
```

#### Retry Behavior
- **MAX_RETRIES**: 2 (total 3 attempts)
- **RETRY_DELAY_MS**: 2000ms (2 seconds)
- On final failure, sets `error` StateFlow and stops loading

### 2. Koin Module Registration (`di/AppModule.kt`)
Registered `GenderCacheService` as singleton:
```kotlin
single { GenderCacheService(get(), get()) }
```

Service is instantiated automatically when Koin initializes, before any screens render.

### 3. App.kt Integration
Added service injection to trigger initialization:
```kotlin
val genderCacheService: GenderCacheService = koinInject()
```

**How it works**: 
- When `koinInject<GenderCacheService>()` is called, Koin checks if the singleton already exists
- If not, Koin creates it by calling the constructor: `GenderCacheService(lookupRepository, logger)`
- The service's `init` block runs immediately, calling `loadGenders()` in a background coroutine
- This happens **before** any screens are rendered, since it's at the top level of the `App()` composable

**Note**: The IDE shows a warning "unused variable" because it doesn't recognize that the side effect (singleton initialization) is the intended purpose. The variable itself isn't used, but calling `koinInject()` ensures the service is created early.
Updated to consume cached data instead of making network calls:

#### Changes
- **Removed**: `LookupRepository` dependency
- **Added**: `GenderCacheService` dependency
- **Removed**: `fetchGenders()` method with direct API call
- **Added**: `observeGenderCache()` method that observes StateFlows
- **Added**: `retryLoadGenders()` method for user-initiated retry

#### Flow Collection
```kotlin
viewModelScope.launch {
    genderCacheService.genders.collect { genders ->
        _uiState.value = _uiState.value.copy(genders = genders)
    }
}

viewModelScope.launch {
    genderCacheService.error.collect { error ->
        if (error != null) {
            _uiState.value = _uiState.value.copy(errorMessage = error)
        }
    }
}
```

## Behavior

### On App Launch
1. Koin instantiates `GenderCacheService` singleton
2. Service `init` block calls `loadGenders()` in background coroutine
3. First API attempt happens immediately
4. If failure, waits 2 seconds and retries (up to 2 more times)
5. On success: genders available in memory for instant access
6. On final failure: error exposed to UI

### During Registration
1. `RegisterViewModel` observes `genderCacheService.genders` flow
2. UI displays genders immediately if already loaded
3. If loading, genders list is empty (UI can show loading indicator)
4. If error, `errorMessage` is set (UI can show retry button)

### User Experience
- ✅ **Fast Registration**: Genders preloaded before user reaches registration screen
- ✅ **No Screen Freezing**: All loading happens in background coroutines
- ✅ **Automatic Retry**: Silent retries on transient network failures
- ✅ **Error Recovery**: User can manually retry if all attempts fail
- ✅ **Session Persistence**: Cached data remains until app process terminates

## Testing

### Compilation Verified
```bash
✅ Android: ./gradlew :composeApp:compileDebugKotlinAndroid
✅ iOS: ./gradlew :composeApp:compileKotlinIosArm64
```

### Test Scenarios
1. **Happy Path**: Genders load successfully on first attempt
2. **Network Glitch**: First attempt fails, retry succeeds → user sees no error
3. **Complete Failure**: All 3 attempts fail → error shown to user with retry option
4. **Offline Launch**: App starts without network → error after retries → user can retry when online

## Architecture Benefits

### Separation of Concerns
- **Service Layer**: Handles caching and retry logic
- **ViewModel Layer**: Observes cache and manages UI state
- **UI Layer**: Displays data and error states

### Performance
- Gender data loaded once per app session
- No repeated network calls when navigating to/from registration
- Background loading prevents UI blocking

### Maintainability
- Centralized gender data management
- Easy to extend with cache expiration if needed
- Clear error handling path

## Future Enhancements (Optional)

### Cache Expiration
If genders change frequently, add timestamp-based invalidation:
```kotlin
private var lastLoadTime: Long = 0
private val CACHE_TTL_MS = 3600000L // 1 hour

fun isStale(): Boolean = 
    (Clock.System.now().toEpochMilliseconds() - lastLoadTime) > CACHE_TTL_MS
```

### Persistence Layer
For offline-first experience, persist to DataStore:
```kotlin
// Save to DataStore after successful load
preferencesManager.saveGenders(genders)

// Load from DataStore before API call
val cachedGenders = preferencesManager.getCachedGenders()
if (cachedGenders.isNotEmpty()) {
    _genders.value = cachedGenders
}
```

### Additional Lookup Data
Extend pattern to other lookup data (countries, languages, etc.):
```kotlin
class LookupCacheService {
    val genders: StateFlow<List<GenderModel>>
    val countries: StateFlow<List<CountryModel>>
    val languages: StateFlow<List<LanguageModel>>
}
```

## Files Modified

### Created
- `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/service/GenderCacheService.kt`

### Modified
- `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/di/AppModule.kt`
- `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/App.kt`
- `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/RegisterViewModel.kt`

## Conclusion
Gender data is now preloaded in the background when the app starts, with automatic retry on failure, in-memory caching for the session, and error handling for user-initiated retry. This provides a fast, smooth registration experience without blocking the UI.
