# API Integration Complete - iBeacon Discovery System

## Overview
Successfully integrated the backend API with the iBeacon mobile implementation. The system now enriches discovered beacon data with full user profiles from the server.

## Implementation Summary

### 1. New API Models (`Beacon.kt`)

Created data models for beacon-related API communication:

#### Request Models
- **`BeaconDiscoveryRequest`**: Request to lookup user by beacon hash
  - `beaconHash: Int` - Hash decoded from major/minor
  - `rssi: Int` - Signal strength
  - `discoveringUserName: String` - User performing the discovery

- **`NearbyUsersRequest`**: Batch request for multiple beacons
  - `userName: String` - Current user
  - `beaconHashes: List<Int>` - List of discovered beacon hashes

- **`ProximityEventRequest`**: Log a proximity event
  - `discoveringUserName: String`
  - `discoveredUserName: String`
  - `rssi: Int`
  - `beaconHash: Int`
  - `timestamp: String`

#### Response Models
- **`BeaconUserResponse`**: User profile from beacon
  - `userName: String`
  - `userUuid: String`
  - `name: String?`
  - `surName: String?`
  - `profilePhoto: String?`
  - `description: String?`
  - `distance: String?` - Calculated distance from RSSI

- **`NearbyUsersResponse`**: Multiple users response
  - `users: List<BeaconUserResponse>`
  - `count: Int`

- **`ProximityEventResponse`**: Event logging confirmation
  - `id: String`
  - `timestamp: String`
  - `success: Boolean`

### 2. API Service (`BeaconApiService.kt`)

Created Ktor HTTP client service with three endpoints:

```kotlin
suspend fun getUserByBeaconHash(
    beaconHash: Int, 
    rssi: Int, 
    discoveringUserName: String, 
    token: String
): CustomResponse<BeaconUserResponse>
```
- Retrieves user profile for a single beacon hash
- Includes RSSI for distance calculation
- Requires authentication token

```kotlin
suspend fun getNearbyUsers(
    userName: String, 
    beaconHashes: List<Int>, 
    token: String
): CustomResponse<NearbyUsersResponse>
```
- Batch request for multiple beacons (future optimization)
- Reduces API calls for multiple discovered devices

```kotlin
suspend fun logProximityEvent(
    discoveringUserName: String,
    discoveredUserName: String,
    rssi: Int,
    beaconHash: Int,
    timestamp: String,
    token: String
): CustomResponse<ProximityEventResponse>
```
- Logs proximity events for analytics
- Tracks user interactions and proximity history

### 3. Repository Layer (`BeaconRepository.kt`)

Business logic layer that:
- Handles authentication token retrieval
- Manages user session validation
- Provides clean Result<T> API for ViewModels
- Handles errors gracefully
- Auto-generates timestamps for events

### 4. Updated API Constants

Added new endpoint constants to `ApiConstants.kt`:
```kotlin
const val BEACON_GET_USER_BY_HASH = "/api/beacon/getUserByHash"
const val BEACON_GET_NEARBY_USERS = "/api/beacon/getNearbyUsers"
const val BEACON_LOG_PROXIMITY_EVENT = "/api/beacon/logProximityEvent"
```

### 5. Enhanced BluetoothDevice Model

Added new fields for enriched user data:
- `fullName: String?` - Combined name and surname
- `profilePhoto: String?` - User's profile picture URL
- `description: String?` - User bio/description
- `distance: String?` - Calculated distance (e.g., "5.2m")
- `isEnriched: Boolean` - Flag indicating data has been enriched

### 6. Updated UsersAroundViewModel

Enhanced with automatic data enrichment:

#### Flow
1. **Beacon Discovery**: Receives raw beacon data from BluetoothManager
2. **Hash Decoding**: Decodes major/minor to beacon hash
3. **API Enrichment**: Calls `getUserByBeaconHash()` for each new device
4. **Profile Merging**: Merges beacon data with user profile
5. **Event Logging**: Logs proximity event for analytics
6. **UI Update**: Updates device list with enriched data

#### Key Features
- **Automatic Enrichment**: Happens in background, non-blocking
- **Caching**: Stores enriched devices to avoid duplicate API calls
- **Progress Indication**: `isEnrichingData` state for loading indicators
- **Error Handling**: Graceful degradation if API fails

### 7. Dependency Injection

Updated `AppModule.kt` to include:
```kotlin
single { BeaconApiService(get()) }
single { BeaconRepository(get(), get()) }
```

Updated `UsersAroundViewModel` constructor:
```kotlin
class UsersAroundViewModel(
    private val bluetoothManager: BluetoothManager,
    private val userPreferencesManager: UserPreferencesManager,
    private val beaconRepository: BeaconRepository  // NEW
)
```

## Data Flow Diagram

```
┌─────────────────┐
│ iBeacon Scan    │
│ (Major/Minor)   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Decode Hash     │
│ BeaconDataEncoder│
└────────┬────────┘
         │
         ▼
┌─────────────────────────────┐
│ API Call                     │
│ GET /api/beacon/getUserByHash│
│ Body: { hash, rssi, userName }│
└────────┬────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│ Server Response              │
│ { userName, name, photo,     │
│   description, distance }    │
└────────┬────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│ Merge with Beacon Data       │
│ Create Enriched Device       │
└────────┬────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│ Update UI                    │
│ Display User Profile         │
└─────────────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│ Log Event (Background)       │
│ POST /api/beacon/logProximityEvent│
└─────────────────────────────┘
```

## API Requirements (Server-Side)

### Endpoint 1: Get User by Beacon Hash
```http
POST /api/beacon/getUserByHash
Authorization: Bearer {token}
Content-Type: application/json

{
  "beaconHash": 1234567890,
  "rssi": -65,
  "discoveringUserName": "john_doe"
}

Response:
{
  "success": true,
  "data": {
    "userName": "jane_smith",
    "userUuid": "abc-def-ghi",
    "name": "Jane",
    "surName": "Smith",
    "profilePhoto": "https://...",
    "description": "Hi, I'm Jane!",
    "distance": "5.2m"
  },
  "message": "User found"
}
```

**Server Logic:**
1. Receive beacon hash
2. Calculate hash for all users: `hash(userUuid)`
3. Find matching user(s)
4. Calculate distance from RSSI (formula: distance ≈ 10^((measuredPower - rssi) / (10 * pathLossExponent)))
5. Return user profile

### Endpoint 2: Get Nearby Users (Batch)
```http
POST /api/beacon/getNearbyUsers
Authorization: Bearer {token}
Content-Type: application/json

{
  "userName": "john_doe",
  "beaconHashes": [1234567890, 9876543210, 5555555555]
}

Response:
{
  "success": true,
  "data": {
    "users": [...],
    "count": 3
  }
}
```

**Server Logic:**
- Batch lookup for efficiency
- Returns all matching users in one request

### Endpoint 3: Log Proximity Event
```http
POST /api/beacon/logProximityEvent
Authorization: Bearer {token}
Content-Type: application/json

{
  "discoveringUserName": "john_doe",
  "discoveredUserName": "jane_smith",
  "rssi": -65,
  "beaconHash": 1234567890,
  "timestamp": "2026-01-03T12:34:56.789Z"
}

Response:
{
  "success": true,
  "data": {
    "id": "event-12345",
    "timestamp": "2026-01-03T12:34:56.789Z",
    "success": true
  }
}
```

**Server Logic:**
- Store proximity events in database
- Useful for analytics:
  - User discovery patterns
  - Popular locations
  - Frequently encountered users
  - Social graph generation

## Hash Collision Handling

### Probability
With 32-bit hash space (4.3 billion combinations):
- 1,000 users: ~0.01% collision probability
- 10,000 users: ~1.2% collision probability
- 100,000 users: ~58% at least one collision

### Server-Side Resolution
If collision occurs:
```json
{
  "success": true,
  "data": {
    "matches": [
      { "userName": "user1", "confidence": 0.9 },
      { "userName": "user2", "confidence": 0.1 }
    ]
  },
  "message": "Multiple matches found"
}
```

Client can:
1. Pick highest confidence match
2. Use additional context (location, mutual friends, etc.)
3. Show both options to user

## Distance Calculation

**RSSI to Distance Formula:**
```kotlin
distance = 10^((measuredPower - rssi) / (10 * pathLossExponent))
```

Where:
- `measuredPower` = RSSI at 1 meter (typically -59 to -69 dBm)
- `rssi` = Current signal strength
- `pathLossExponent` = 2.0 (free space) to 4.0 (indoor with obstacles)

**Example:**
- measuredPower = -59 dBm
- rssi = -75 dBm
- pathLossExponent = 2.5

```
distance = 10^((-59 - (-75)) / (10 * 2.5))
         = 10^(16 / 25)
         = 10^0.64
         = 4.4 meters
```

## Error Handling

### Client-Side
- **No Token**: Returns error, redirects to login
- **API Failure**: Shows last known data, logs error
- **Network Timeout**: Retries with exponential backoff
- **Invalid Response**: Shows device without enrichment

### Server-Side Expected Errors
- **404**: User not found (hash collision or invalid)
- **401**: Invalid token, authentication required
- **429**: Rate limit exceeded
- **500**: Server error

## Performance Considerations

### Optimization Strategies
1. **Caching**: Store enriched devices to avoid duplicate API calls
2. **Batch Requests**: Use `getNearbyUsers()` for multiple devices
3. **Rate Limiting**: Limit API calls per second
4. **Background Processing**: Enrich data without blocking UI
5. **Debouncing**: Wait for stable RSSI before enriching

### Current Implementation
- ✅ Caching enriched devices
- ✅ Background processing
- ✅ Error handling
- ⏳ Batch requests (prepared, not yet used)
- ⏳ Rate limiting (to be added if needed)

## Testing Checklist

### Unit Tests
- [ ] BeaconApiService endpoint calls
- [ ] BeaconRepository business logic
- [ ] Hash encoding/decoding
- [ ] Distance calculation

### Integration Tests
- [ ] API authentication flow
- [ ] Beacon discovery → enrichment flow
- [ ] Error scenarios (timeout, invalid data)
- [ ] Proximity event logging

### E2E Tests
- [ ] Discover device via iBeacon
- [ ] Verify user profile displayed
- [ ] Check proximity event logged
- [ ] Verify caching works

## Files Modified/Created

### Created
1. `/data/network/models/Beacon.kt` - API models
2. `/data/network/api/BeaconApiService.kt` - HTTP client
3. `/data/repository/BeaconRepository.kt` - Business logic

### Modified
1. `/data/network/ApiConstants.kt` - Added endpoints
2. `/data/model/BluetoothDevice.kt` - Added enrichment fields
3. `/ui/viewmodel/UsersAroundViewModel.kt` - Added enrichment logic
4. `/di/AppModule.kt` - Added DI bindings

## Next Steps

### Mobile App
1. Update UI to display enriched user data (photos, descriptions)
2. Add loading indicators for data enrichment
3. Implement user profile detail screen
4. Add "Start Conversation" button
5. Optimize with batch requests

### Server Implementation (Azure Functions)
1. Create `GetUserByBeaconHash` function
2. Create `GetNearbyUsers` function
3. Create `LogProximityEvent` function
4. Set up CosmosDB for user profiles
5. Implement caching with Redis
6. Add distance calculation logic
7. Handle hash collisions
8. Set up Application Insights

## Success Metrics

- ✅ API models defined
- ✅ Service layer implemented
- ✅ Repository layer with error handling
- ✅ ViewModel integration complete
- ✅ Dependency injection configured
- ✅ No compilation errors
- ⏳ Server endpoints (Part 3)
- ⏳ E2E testing

---

**Status**: Mobile API Integration COMPLETE ✅
**Date**: January 3, 2026
**Next**: Server-side Azure Functions implementation

