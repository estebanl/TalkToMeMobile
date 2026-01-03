# MockBeaconRepository - Testing Guide

## Overview

`MockBeaconRepository` is a test double implementation of `BeaconRepositoryInterface` designed to facilitate unit testing of components that depend on `BeaconRepository`. It provides full control over repository behavior and comprehensive call tracking.

## Features

✅ **Configurable Responses** - Set custom success/failure results  
✅ **Default Behavior** - Sensible defaults when not configured  
✅ **Call Tracking** - Records all method calls with parameters  
✅ **Verification Methods** - Easy assertions for test validation  
✅ **State Reset** - Clean state between tests  

## Basic Usage

### 1. Simple Success Case

```kotlin
import com.estebanl.talktomeappmobile.data.repository.MockBeaconRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

class MyTest {
    @Test
    fun `test beacon user lookup`() = runTest {
        val mockRepo = MockBeaconRepository()
        
        // Uses default success behavior
        val result = mockRepo.getUserByBeaconHash(12345, -65)
        
        assertTrue(result.isSuccess)
    }
}
```

### 2. Configure Custom Response

```kotlin
@Test
fun `test with custom user data`() = runTest {
    val mockRepo = MockBeaconRepository()
    
    val customUser = BeaconUserResponse(
        userName = "jane_doe",
        userUuid = "uuid-123",
        name = "Jane",
        surName = "Doe",
        profilePhoto = "https://example.com/jane.jpg",
        description = "Software Engineer",
        distance = "4.2m"
    )
    
    // Configure custom response
    mockRepo.mockGetUserByHashResult = Result.success(customUser)
    
    val result = mockRepo.getUserByBeaconHash(12345, -65)
    
    assertEquals(customUser, result.getOrNull())
}
```

### 3. Test Error Handling

```kotlin
@Test
fun `test error handling`() = runTest {
    val mockRepo = MockBeaconRepository()
    
    // Configure failure response
    mockRepo.mockGetUserByHashResult = Result.failure(
        Exception("Network timeout")
    )
    
    val result = mockRepo.getUserByBeaconHash(12345, -65)
    
    assertTrue(result.isFailure)
    assertEquals("Network timeout", result.exceptionOrNull()?.message)
}
```

## Call Tracking

### Track Method Calls

```kotlin
@Test
fun `verify method was called`() = runTest {
    val mockRepo = MockBeaconRepository()
    
    mockRepo.getUserByBeaconHash(12345, -65)
    
    // Verify call count
    assertEquals(1, mockRepo.getUserByHashCallCount)
    assertTrue(mockRepo.verifyGetUserByHashCalled(times = 1))
}
```

### Verify Call Parameters

```kotlin
@Test
fun `verify method called with specific parameters`() = runTest {
    val mockRepo = MockBeaconRepository()
    
    mockRepo.getUserByBeaconHash(beaconHash = 12345, rssi = -65)
    
    // Verify parameters
    assertTrue(
        mockRepo.verifyGetUserByHashCalledWith(
            beaconHash = 12345,
            rssi = -65
        )
    )
}
```

### Inspect All Calls

```kotlin
@Test
fun `inspect all method calls`() = runTest {
    val mockRepo = MockBeaconRepository()
    
    mockRepo.getUserByBeaconHash(12345, -65)
    mockRepo.getUserByBeaconHash(67890, -70)
    
    val calls = mockRepo.getUserByHashCalls
    assertEquals(2, calls.size)
    assertEquals(12345, calls[0].beaconHash)
    assertEquals(-65, calls[0].rssi)
    assertEquals(67890, calls[1].beaconHash)
    assertEquals(-70, calls[1].rssi)
}
```

## All Available Methods

### getUserByBeaconHash

```kotlin
// Configure response
mockRepo.mockGetUserByHashResult = Result.success(user)
mockRepo.mockGetUserByHashResult = Result.failure(Exception("Error"))

// Call tracking
mockRepo.getUserByHashCallCount
mockRepo.getUserByHashCalls
mockRepo.verifyGetUserByHashCalled(times = 1)
mockRepo.verifyGetUserByHashCalledWith(beaconHash = 12345, rssi = -65)
```

### getNearbyUsers

```kotlin
// Configure response
mockRepo.mockGetNearbyUsersResult = Result.success(listOf(user1, user2))
mockRepo.mockGetNearbyUsersResult = Result.failure(Exception("Error"))

// Call tracking
mockRepo.getNearbyUsersCallCount
mockRepo.getNearbyUsersCalls
mockRepo.verifyGetNearbyUsersCalled(times = 1)
```

### logProximityEvent

```kotlin
// Configure response
mockRepo.mockLogProximityEventResult = Result.success(true)
mockRepo.mockLogProximityEventResult = Result.failure(Exception("Error"))

// Call tracking
mockRepo.logProximityEventCallCount
mockRepo.logProximityEventCalls
mockRepo.verifyLogProximityEventCalled(times = 1)
mockRepo.verifyLogProximityEventCalledWith(
    discoveredUserName = "jane_doe",
    rssi = -65,
    beaconHash = 12345
)
```

## Reset State

```kotlin
@Test
fun `reset between tests`() = runTest {
    val mockRepo = MockBeaconRepository()
    
    // Configure and use
    mockRepo.mockGetUserByHashResult = Result.success(user)
    mockRepo.getUserByBeaconHash(12345, -65)
    assertEquals(1, mockRepo.getUserByHashCallCount)
    
    // Reset state
    mockRepo.reset()
    
    // State is clean
    assertEquals(0, mockRepo.getUserByHashCallCount)
    // Default behavior restored
    val result = mockRepo.getUserByBeaconHash(99999, -80)
    assertTrue(result.isSuccess)
}
```

## Testing ViewModel Example

```kotlin
class UsersAroundViewModelTest {
    private lateinit var mockBeaconRepo: MockBeaconRepository
    private lateinit var viewModel: UsersAroundViewModel
    
    @BeforeTest
    fun setup() {
        mockBeaconRepo = MockBeaconRepository()
        viewModel = UsersAroundViewModel(
            bluetoothManager = mockBluetoothManager,
            userPreferencesManager = mockPrefsManager,
            beaconRepository = mockBeaconRepo  // Inject mock
        )
    }
    
    @Test
    fun `test device enrichment calls repository`() = runTest {
        val expectedUser = BeaconUserResponse(
            userName = "jane_doe",
            userUuid = "uuid-123",
            name = "Jane",
            surName = "Doe",
            profilePhoto = "https://example.com/jane.jpg",
            description = "Engineer",
            distance = "4.2m"
        )
        
        // Configure mock
        mockBeaconRepo.mockGetUserByHashResult = Result.success(expectedUser)
        
        // Trigger device discovery (implementation specific)
        // ...
        
        // Verify repository was called
        assertEquals(1, mockBeaconRepo.getUserByHashCallCount)
        assertTrue(
            mockBeaconRepo.verifyGetUserByHashCalledWith(
                beaconHash = 808530022,
                rssi = -65
            )
        )
    }
    
    @Test
    fun `test proximity event logging`() = runTest {
        mockBeaconRepo.mockLogProximityEventResult = Result.success(true)
        
        // Trigger discovery and enrichment
        // ...
        
        // Verify logging was called
        assertTrue(mockBeaconRepo.verifyLogProximityEventCalled(times = 1))
        assertTrue(
            mockBeaconRepo.verifyLogProximityEventCalledWith(
                discoveredUserName = "jane_doe",
                rssi = -65,
                beaconHash = 808530022
            )
        )
    }
    
    @Test
    fun `test error handling`() = runTest {
        mockBeaconRepo.mockGetUserByHashResult = Result.failure(
            Exception("Network error")
        )
        
        // Trigger discovery
        // ...
        
        // Verify error is handled gracefully
        // Device should still appear without enrichment
    }
}
```

## Default Behavior

When no mock result is configured, the repository returns sensible defaults:

### getUserByBeaconHash
```kotlin
BeaconUserResponse(
    userName = "mock_user_{beaconHash}",
    userUuid = "mock-uuid-{beaconHash}",
    name = "Mock",
    surName = "User",
    profilePhoto = "https://example.com/photo_{beaconHash}.jpg",
    description = "Mock user for testing",
    distance = "5.0m"
)
```

### getNearbyUsers
Returns a list of default users, one for each hash in the request.

### logProximityEvent
Returns `Result.success(true)`

## Best Practices

### 1. Reset State Between Tests
```kotlin
@BeforeTest
fun setup() {
    mockRepo = MockBeaconRepository()
    // Always start with fresh state
}
```

### 2. Use Descriptive Test Names
```kotlin
@Test
fun `getUserByBeaconHash returns user profile when hash exists`() = runTest {
    // Clear what's being tested
}
```

### 3. Test Both Success and Failure Cases
```kotlin
@Test
fun `handles API success correctly`() = runTest { /* ... */ }

@Test
fun `handles API failure gracefully`() = runTest { /* ... */ }
```

### 4. Verify Method Calls
```kotlin
@Test
fun `verify repository was called with correct parameters`() = runTest {
    // Don't just test the result, verify the call was made
    mockRepo.getUserByBeaconHash(12345, -65)
    
    assertTrue(
        mockRepo.verifyGetUserByHashCalledWith(12345, -65)
    )
}
```

### 5. Use Type-Safe Builders (Optional)
```kotlin
fun createMockUser(
    userName: String = "test_user",
    name: String = "Test",
    distance: String = "5.0m"
): BeaconUserResponse {
    return BeaconUserResponse(
        userName = userName,
        userUuid = "uuid-123",
        name = name,
        surName = "User",
        profilePhoto = null,
        description = null,
        distance = distance
    )
}

@Test
fun `test with builder`() = runTest {
    val user = createMockUser(userName = "jane_doe", distance = "2.5m")
    mockRepo.mockGetUserByHashResult = Result.success(user)
    // ...
}
```

## Common Test Scenarios

### 1. Test Authentication Failure
```kotlin
mockRepo.mockGetUserByHashResult = Result.failure(
    Exception("User not authenticated")
)
```

### 2. Test Network Timeout
```kotlin
mockRepo.mockGetUserByHashResult = Result.failure(
    Exception("Network timeout")
)
```

### 3. Test Empty Results
```kotlin
mockRepo.mockGetNearbyUsersResult = Result.success(emptyList())
```

### 4. Test Multiple Devices
```kotlin
val users = listOf(
    createMockUser("user1", distance = "2.0m"),
    createMockUser("user2", distance = "5.0m"),
    createMockUser("user3", distance = "10.0m")
)
mockRepo.mockGetNearbyUsersResult = Result.success(users)
```

## Troubleshooting

### Mock Not Working?
- Ensure you're using `MockBeaconRepository` and not the real `BeaconRepository`
- Check that you've configured the mock result before calling the method
- Verify you're using the correct mock field (`mockGetUserByHashResult`, etc.)

### Verification Failing?
- Use `mockRepo.getUserByHashCalls` to inspect actual parameters
- Check if `reset()` was called unexpectedly
- Ensure the method was actually called in your test

### Default Values Not Appearing?
- Default values only appear when no mock result is configured
- If you set a mock result earlier, call `reset()` to restore defaults

---

**Status**: Mock Implementation Complete ✅  
**File**: `composeApp/src/commonTest/.../MockBeaconRepository.kt`  
**Tests**: `MockBeaconRepositoryTest.kt`  
**Examples**: `UsersAroundViewModelExampleTest.kt`

