# Gender Cache Service - Testing Guide

## Quick Testing Steps

### 1. Build Verification (COMPLETED ✅)
```bash
# Android compilation
./gradlew :composeApp:compileDebugKotlinAndroid
# Result: BUILD SUCCESSFUL ✅

# iOS compilation  
./gradlew :composeApp:compileKotlinIosArm64
# Result: BUILD SUCCESSFUL ✅
```

### 2. Manual Testing on Device

#### Test Case 1: Happy Path (Normal Load)
**Setup**: Device with internet connection

**Steps**:
1. Launch app
2. Navigate to Register screen
3. Observe gender dropdown

**Expected Result**:
- Gender dropdown immediately shows options (Male, Female, etc.)
- No loading delay
- No error message

**Why**: Genders were preloaded in background when app started

---

#### Test Case 2: Slow Network (Retry Success)
**Setup**: Use network throttling tool (Charles Proxy, Android Studio Network Profiler)

**Steps**:
1. Set network delay to 5 seconds
2. Launch app (watch logs)
3. Navigate to Register screen after 10 seconds

**Expected Result in Logs**:
```
GenderCacheService: Retrying gender load (attempt 2/3)
GenderCacheService: Genders loaded successfully: 2 items
```

**Expected UI**:
- Genders appear after retry
- User sees no error

---

#### Test Case 3: Network Failure (Show Error)
**Setup**: Device in airplane mode

**Steps**:
1. Enable airplane mode
2. Launch app
3. Navigate to Register screen after 10 seconds

**Expected Result**:
- Gender dropdown is empty
- Error message displayed: "Failed to load genders"
- (Optional) Retry button visible

**Expected Logs**:
```
GenderCacheService: Retrying gender load (attempt 2/3)
GenderCacheService: Retrying gender load (attempt 3/3)
GenderCacheService: Failed to load genders after 3 attempts
```

---

#### Test Case 4: User Retry After Failure
**Setup**: Continue from Test Case 3

**Steps**:
1. Disable airplane mode (restore internet)
2. Tap "Retry" button in UI (if implemented)
3. OR restart app

**Expected Result**:
- Genders load successfully
- Dropdown populated
- Error message clears

---

#### Test Case 5: Cache Persistence
**Setup**: Device with internet

**Steps**:
1. Launch app (genders load)
2. Navigate to Register screen → back to Home
3. Navigate to Register screen again
4. Repeat 5-10 times

**Expected Result**:
- Genders appear instantly every time
- No network calls after initial load (check logs)
- No loading indicators

**Verify in Logs**:
```
GenderCacheService: Genders loaded successfully: 2 items
(no more logs on subsequent navigations)
```

---

## Logging to Monitor

Add these log filters in Logcat/Console:

### Android (Logcat)
```
GenderCacheService
RegisterViewModel
LookupRepository
```

### iOS (Console)
```
GenderCacheService
RegisterViewModel
```

## Expected Log Flow

### Successful Load
```
[GenderCacheService] Loading genders in background...
[LookupRepository] Fetching genders from API...
[GenderCacheService] Genders loaded successfully: 2 items
[RegisterViewModel] Observing gender cache...
[RegisterViewModel] Received genders: 2 items
```

### With Retry (1 failure, then success)
```
[GenderCacheService] Loading genders in background...
[LookupRepository] Error fetching genders: Network timeout
[GenderCacheService] Retrying gender load (attempt 2/3)
[LookupRepository] Fetching genders from API...
[GenderCacheService] Genders loaded successfully: 2 items
```

### Complete Failure
```
[GenderCacheService] Loading genders in background...
[LookupRepository] Error fetching genders: No internet
[GenderCacheService] Retrying gender load (attempt 2/3)
[LookupRepository] Error fetching genders: No internet
[GenderCacheService] Retrying gender load (attempt 3/3)
[LookupRepository] Error fetching genders: No internet
[GenderCacheService] Failed to load genders after 3 attempts
[RegisterViewModel] Gender error: Failed to load genders
```

## Performance Metrics

### Timing Expectations
- **Initial Load (Good Network)**: 500-2000ms
- **With 1 Retry**: 2500-4000ms (includes 2s delay)
- **With 2 Retries**: 4500-6000ms (includes 4s total delay)
- **Complete Failure**: ~6000ms (then shows error)

### Memory Impact
- Gender list: ~1-5 KB (typically 2-3 items)
- Service overhead: <1 KB
- Total impact: Negligible

## Troubleshooting

### Issue: Genders not loading at all
**Check**:
1. Is `GenderCacheService` registered in `AppModule.kt`?
2. Is it injected in `App.kt`?
3. Check logs for errors

### Issue: Retries not happening
**Check**:
1. Verify `MAX_RETRIES = 2` in `GenderCacheService`
2. Check if delays are executing (add logs before `delay()`)
3. Verify coroutine scope is not cancelled

### Issue: Multiple simultaneous loads
**Check**:
1. Verify `if (loadJob?.isActive == true) return` guard is present
2. Check if service is singleton in Koin

## Next Steps for Full Testing

### UI Testing (Optional)
To test the retry button functionality, add to `RegisterScreen.kt`:

```kotlin
// Show error with retry button
if (uiState.errorMessage != null && uiState.genders.isEmpty()) {
    Button(onClick = { viewModel.retryLoadGenders() }) {
        Text("Retry Loading Genders")
    }
}

// Show loading indicator
if (uiState.genders.isEmpty() && uiState.errorMessage == null) {
    CircularProgressIndicator()
}
```

### Unit Tests (Optional)
Create `GenderCacheServiceTest.kt`:

```kotlin
@Test
fun `test successful load`() = runTest {
    val mockRepository = mockk<LookupRepository>()
    coEvery { mockRepository.getGenders() } returns Result.success(listOf(
        GenderModel("1", "Male"),
        GenderModel("2", "Female")
    ))
    
    val service = GenderCacheService(mockRepository, mockLogger)
    delay(100) // Wait for async load
    
    assertEquals(2, service.genders.value.size)
    assertNull(service.error.value)
}
```

## Summary
✅ **Compilation**: Verified on Android and iOS  
✅ **Architecture**: Service layer properly integrated  
✅ **Error Handling**: Retry logic with exponential backoff  
✅ **Performance**: Background loading, no UI blocking  
⏳ **Manual Testing**: Follow test cases above on physical devices  
⏳ **UI Updates**: Add retry button and loading indicators (optional)  
