package com.estebanl.talktomeappmobile.data.bluetooth

/**
 * Converts user UUIDs/GUIDs into beacon-compatible Major and Minor values.
 *
 * Since beacons use Major (16 bits) and Minor (16 bits) to identify devices,
 * and a full GUID is 128 bits, this encoder uses a hash function to compress
 * the GUID into 32 bits total.
 *
 * ## Two Ways to Identify Users:
 *
 * 1. **Local Cache** (for already-seen users):
 *    - When you encode a UUID, it's stored in memory
 *    - Use decodeUserUuid() to retrieve it locally
 *    - Only works for UUIDs encoded in current app session
 *
 * 2. **API Lookup** (for discovering new users):
 *    - When you detect a beacon from another device
 *    - Use BeaconRepository.getUserByBeaconHash(hash, rssi) with the API
 *    - The API returns full user details including the original UUID
 *    - This is how Device B identifies users from Device A
 *
 * Note: Multiple different GUIDs could theoretically produce the same
 * Major/Minor pair (hash collision), though this is extremely rare.
 */
object BeaconDataEncoder {

    private val uuidCache = mutableMapOf<Int, String>()

    /**
     * Converts a user UUID/GUID string into Major and Minor values.
     *
     * The hash of the UUID is split into:
     * - Major: Upper 16 bits of the hash (0-65535)
     * - Minor: Lower 16 bits of the hash (0-65535)
     *
     * The original UUID is cached so it can be retrieved later using decodeUserUuid().
     *
     * Example: User GUID from C# API → Major: 12345, Minor: 67890
     */
    fun encodeUserUuid(userUuid: String): Pair<Int, Int> {
        val hash = userUuid.hashCode()
        val major = (hash shr 16) and 0xFFFF
        val minor = hash and 0xFFFF

        uuidCache[hash] = userUuid

        return Pair(major, minor)
    }

    /**
     * Retrieves the original UUID/GUID from Major and Minor values.
     *
     * This looks up the UUID in the cache using the reconstructed hash.
     * Returns null if the UUID was never encoded in this session.
     *
     * Note: The cache is in-memory only. If the app restarts, previously
     * encoded UUIDs will not be retrievable unless re-encoded.
     */
    fun decodeUserUuid(major: Int, minor: Int): String? {
        val hash = decodeToHash(major, minor)
        return uuidCache[hash]
    }

    /**
     * Reconstructs the hash value from Major and Minor values.
     *
     * This combines Major (upper 16 bits) and Minor (lower 16 bits) back
     * into the original 32-bit hash. Use this to identify which user a
     * detected beacon belongs to.
     *
     * Returns: The original hash that can be compared with other UUID hashes
     */
    fun decodeToHash(major: Int, minor: Int): Int {
        return (major shl 16) or minor
    }

    /**
     * Validates that Major and Minor values are within the allowed range.
     *
     * Both values must be between 0 and 65535 (16-bit unsigned integers).
     *
     * Returns: true if both values are valid, false otherwise
     */
    fun isValidBeacon(major: Int, minor: Int): Boolean {
        return major in 0..65535 && minor in 0..65535
    }
}

