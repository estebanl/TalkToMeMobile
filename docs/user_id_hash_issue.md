# Add UserId Hash Field for Beacon Identification in C# API

## Description

To enable efficient beacon-based user identification and lookup in the C# API backend, we need to introduce a new `userIdHash` field in the user model. This field will store a 32-bit hash derived from the user's UUID (Guid), which is used to encode beacon Major and Minor values for proximity detection.

The hash allows devices to quickly identify users via beacons without exposing full UUIDs, and supports API lookups for user discovery.

## Requirements

### 1. Database/Model Changes
- Add `UserIdHash` as an integer field to the user entity/model in the C# API (e.g., Entity Framework DbContext).
- The hash should be calculated as `userUuid.ToString().GetHashCode()` (32-bit integer from Guid string representation) to ensure compatibility with the client-side BeaconDataEncoder.kt which uses `userUuid.hashCode()` on the string.
- Ensure the field is indexed for fast lookups in the database.

### 2. Registration Endpoint Updates
- Update the `POST /api/user/register` endpoint in the C# controller.
- When creating a new user, calculate the `UserIdHash` from the generated or provided UUID.
- Store the hash in the user record.
- Return the hash in the registration response for confirmation (update the response model).

### 3. Login Endpoint Updates
- Update the `POST /api/user/login` endpoint in the C# controller.
- Include `UserIdHash` in the `AuthenticationResponseModel` payload.
- This allows the client to use the hash for beacon encoding without additional API calls.

### 4. New API Endpoint
- Create `GET /api/user/by-hashes?hashes={userIdHash1},{userIdHash2},...` endpoint in the C# controller (or POST /api/user/by-hashes with a JSON array of hashes in the body for better REST compliance).
- Accepts a list of hashes as query parameters or in the request body.
- Returns a list of user details (e.g., UUID, name, etc.) for matching hashes.
- Returns an empty list or partial results if some hashes don't match.
- Include RSSI in the request if needed for proximity context (optional, as query param).

## Implementation Details

- **Hash Calculation**: Use C#'s `Guid.ToString().GetHashCode()` for consistency with beacon encoding logic on the client-side.
- **Collision Handling**: While collisions are rare, document that multiple users could theoretically have the same hash.
- **Security**: The hash is not sensitive data; it's for identification only.
- **API Versioning**: Consider versioning the API if this is a breaking change.

## Acceptance Criteria
- [ ] User model in C# includes `UserIdHash` field.
- [ ] Registration endpoint calculates and stores the hash.
- [ ] Login response includes `UserIdHash`.
- [ ] New endpoint `/api/user/by-hashes` works correctly.
- [ ] Unit tests cover hash calculation and API endpoints.
- [ ] Integration tests verify beacon-to-user lookup flow.

## Related Files
- `BeaconDataEncoder.kt` - Current hash usage for beacons (client-side)
- C# API controllers for user endpoints (e.g., UserController.cs)
- C# user entity/model classes
- Entity Framework DbContext and migrations
