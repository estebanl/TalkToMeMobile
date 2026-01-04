# How Beacon User Identification Works

## Overview
This document explains how Device B can identify and retrieve information about users broadcasting from Device A.

## The Complete Flow

### 1. **Device A: Broadcasting (Advertising)**

When a user logs into the app on Device A:

```kotlin
// In UsersAroundViewModel
val userUuid = "550e8400-e29b-41d4-a716-446655440000"  // From C# API login
val username = "john_doe"

// Encode the UUID into Major/Minor values
val (major, minor) = BeaconDataEncoder.encodeUserUuid(userUuid)
// Example: major = 12345, minor = 67890

// Start broadcasting as a beacon
bluetoothManager.startAdvertising(username, userUuid)
// Device A is now visible as: UUID + Major:12345 + Minor:67890
```

### 2. **Device B: Scanning (Discovering)**

When Device B scans for nearby beacons:

```kotlin
// In AndroidBluetoothManager.startScanning()
bluetoothManager.startScanning().collect { devices ->
    devices.forEach { device ->
        // Each detected device has:
        // - device.major = 12345
        // - device.minor = 67890
        // - device.rssi = -65 (signal strength)
    }
}
```

### 3. **Device B: Identifying the User**

Device B converts Major/Minor back to the hash and queries the API:

```kotlin
// In UsersAroundViewModel.enrichDevicesWithUserData()
val beaconHash = BeaconDataEncoder.decodeToHash(device.major, device.minor)
// beaconHash = reconstructed 32-bit hash of the original UUID

// Query the C# API to get full user details
val result = beaconRepository.getUserByBeaconHash(
    beaconHash = beaconHash,
    rssi = device.rssi
)

result.onSuccess { beaconUser ->
    // beaconUser contains:
    // - userName: "john_doe"
    // - userUuid: "550e8400-e29b-41d4-a716-446655440000" (ORIGINAL UUID!)
    // - name: "John"
    // - surName: "Doe"
    // - profilePhoto: "https://..."
    // - description: "Bio text"
    // - distance: "5.2m"
    
    // Now Device B knows everything about the user from Device A!
}
```

## API Endpoints Used

### **POST** `/api/beacon/getUserByHash`

**Request:**
```json
{
  "beaconHash": 123456789,
  "rssi": -65,
  "discoveringUserName": "current_user"
}
```

**Response:**
```json
{
  "isSuccess": true,
  "data": {
    "userName": "john_doe",
    "userUuid": "550e8400-e29b-41d4-a716-446655440000",
    "name": "John",
    "surName": "Doe",
    "profilePhoto": "https://...",
    "description": "Bio text",
    "distance": "5.2m"
  }
}
```

## How the C# API Knows the Original UUID

The C# API maintains a mapping in its database:

```csharp
// When a user logs in or registers:
var user = GetUser(username);
var userUuid = user.Id;  // Original GUID from database
var beaconHash = userUuid.GetHashCode();

// Store in database:
// BeaconMappings table:
// | BeaconHash | UserUuid                              | UserName  |
// |------------|---------------------------------------|-----------|
// | 123456789  | 550e8400-e29b-41d4-a716-446655440000 | john_doe  |

// When Device B queries with hash:
var mapping = BeaconMappings.Where(m => m.BeaconHash == beaconHash).FirstOrDefault();
return new BeaconUserResponse {
    UserName = mapping.UserName,
    UserUuid = mapping.UserUuid,
    // ... other fields
};
```

## Complete Example: Two Users Meeting

### **Device A (John's phone)**
```kotlin
// John logs in
userUuid = "550e8400-e29b-41d4-a716-446655440000"
username = "john_doe"

// App encodes
(major, minor) = encodeUserUuid(userUuid)  // (12345, 67890)

// App broadcasts
startAdvertising("john_doe", userUuid)
// Broadcasts: UUID + Major:12345 + Minor:67890
```

### **Device B (Sarah's phone)**
```kotlin
// Sarah starts scanning
startScanning().collect { devices ->
    // Detects: major=12345, minor=67890, rssi=-50
    
    // Converts to hash
    hash = decodeToHash(12345, 67890)  // 123456789
    
    // Queries API
    getUserByBeaconHash(hash, -50).onSuccess { user ->
        // Receives:
        // userName: "john_doe"
        // userUuid: "550e8400-e29b-41d4-a716-446655440000"
        // name: "John"
        // surName: "Doe"
        // profilePhoto: "https://..."
        // distance: "2.5m"
        
        // Sarah's app now shows: "John Doe is 2.5m away"
    }
}
```

## Key Points

### ✅ **What Works**
1. Device A encodes their UUID into Major/Minor and broadcasts
2. Device B detects the beacon and gets Major/Minor values
3. Device B converts Major/Minor back to hash
4. Device B queries the API with the hash
5. API returns **full user details including original UUID**
6. Device B can now display user info and even fetch more details if needed

### ⚠️ **Important Notes**

1. **API is the source of truth**: The C# API stores the mapping between hash → UUID
2. **No need for local cache persistence**: Device B doesn't need to cache UUIDs because it queries the API
3. **Hash collisions**: If two UUIDs produce the same hash, the API handles this (you may want to store the actual Major/Minor in the API)
4. **Authentication required**: All API calls require a Bearer token

### 🔒 **Security**

- All API calls are authenticated with Bearer token
- The API logs proximity events (who discovered whom)
- RSSI (signal strength) is sent to calculate distance
- The API can implement rate limiting and validation

## Existing Implementation

This flow is **already implemented** in:

- ✅ `BeaconDataEncoder` - Handles encoding/decoding
- ✅ `BeaconRepository` - Handles API communication
- ✅ `BeaconApiService` - Defines API endpoints
- ✅ `UsersAroundViewModel` - Orchestrates the entire flow
- ✅ `AndroidBluetoothManager` - Handles beacon broadcasting/scanning
- ✅ `iOSBluetoothManager` - iOS equivalent

**You don't need to change anything!** The system already allows Device B to identify users from Device A through the API.

