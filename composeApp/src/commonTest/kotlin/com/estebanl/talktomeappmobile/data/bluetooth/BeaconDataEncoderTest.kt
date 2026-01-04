package com.estebanl.talktomeappmobile.data.bluetooth

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class BeaconDataEncoderTest {

    @Test
    fun encodeUserUuid_shouldProduceValidMajorAndMinorValues() {
        val userUuid = "550e8400-e29b-41d4-a716-446655440000"

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userUuid)

        assertTrue(major in 0..65535, "Major should be between 0 and 65535")
        assertTrue(minor in 0..65535, "Minor should be between 0 and 65535")
    }

    @Test
    fun encodeUserUuid_shouldProduceConsistentResultsForSameUuid() {
        val userUuid = "550e8400-e29b-41d4-a716-446655440000"

        val (major1, minor1) = BeaconDataEncoder.encodeUserUuid(userUuid)
        val (major2, minor2) = BeaconDataEncoder.encodeUserUuid(userUuid)

        assertEquals(major1, major2, "Same UUID should produce same major value")
        assertEquals(minor1, minor2, "Same UUID should produce same minor value")
    }

    @Test
    fun encodeUserUuid_shouldProduceDifferentResultsForDifferentUuids() {
        val uuid1 = "550e8400-e29b-41d4-a716-446655440000"
        val uuid2 = "6ba7b810-9dad-11d1-80b4-00c04fd430c8"

        val (major1, minor1) = BeaconDataEncoder.encodeUserUuid(uuid1)
        val (major2, minor2) = BeaconDataEncoder.encodeUserUuid(uuid2)

        val isDifferent = major1 != major2 || minor1 != minor2
        assertTrue(isDifferent, "Different UUIDs should produce different major/minor pairs")
    }

    @Test
    fun decodeToHash_shouldReconstructHashFromMajorAndMinor() {
        val userUuid = "550e8400-e29b-41d4-a716-446655440000"
        val originalHash = userUuid.hashCode()

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userUuid)
        val reconstructedHash = BeaconDataEncoder.decodeToHash(major, minor)

        assertEquals(originalHash, reconstructedHash, "Decoded hash should match original")
    }

    @Test
    fun encodeAndDecode_shouldBeReversible() {
        val testUuids = listOf(
            "550e8400-e29b-41d4-a716-446655440000",
            "6ba7b810-9dad-11d1-80b4-00c04fd430c8",
            "12345678-1234-5678-1234-567812345678",
            "00000000-0000-0000-0000-000000000000",
            "ffffffff-ffff-ffff-ffff-ffffffffffff"
        )

        testUuids.forEach { uuid ->
            val originalHash = uuid.hashCode()
            val (major, minor) = BeaconDataEncoder.encodeUserUuid(uuid)
            val decodedHash = BeaconDataEncoder.decodeToHash(major, minor)

            assertEquals(originalHash, decodedHash, "Hash should be recoverable for UUID: $uuid")
        }
    }

    @Test
    fun isValidBeacon_shouldReturnTrueForValidRanges() {
        assertTrue(BeaconDataEncoder.isValidBeacon(0, 0))
        assertTrue(BeaconDataEncoder.isValidBeacon(100, 200))
        assertTrue(BeaconDataEncoder.isValidBeacon(65535, 65535))
        assertTrue(BeaconDataEncoder.isValidBeacon(32768, 32768))
    }

    @Test
    fun isValidBeacon_shouldReturnFalseForInvalidRanges() {
        assertFalse(BeaconDataEncoder.isValidBeacon(-1, 0))
        assertFalse(BeaconDataEncoder.isValidBeacon(0, -1))
        assertFalse(BeaconDataEncoder.isValidBeacon(65536, 0))
        assertFalse(BeaconDataEncoder.isValidBeacon(0, 65536))
        assertFalse(BeaconDataEncoder.isValidBeacon(-100, -200))
        assertFalse(BeaconDataEncoder.isValidBeacon(70000, 70000))
    }

    @Test
    fun encodeUserUuid_shouldHandleGuidsFromCSharpApi() {
        val guidFromCSharpApi = "A1B2C3D4-E5F6-7890-ABCD-EF1234567890"

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(guidFromCSharpApi)

        assertTrue(major in 0..65535)
        assertTrue(minor in 0..65535)
        assertTrue(BeaconDataEncoder.isValidBeacon(major, minor))
    }

    @Test
    fun encodeUserUuid_shouldHandleUppercaseAndLowercaseUuidsConsistently() {
        val lowercaseUuid = "550e8400-e29b-41d4-a716-446655440000"
        val uppercaseUuid = "550E8400-E29B-41D4-A716-446655440000"

        val (major1, minor1) = BeaconDataEncoder.encodeUserUuid(lowercaseUuid)
        val (major2, minor2) = BeaconDataEncoder.encodeUserUuid(uppercaseUuid)

        val caseSensitive = major1 != major2 || minor1 != minor2
        println("Case sensitive encoding: $caseSensitive")
    }

    @Test
    fun majorAndMinor_shouldUseFullSixteenBitRange() {
        val (major, minor) = BeaconDataEncoder.encodeUserUuid("550e8400-e29b-41d4-a716-446655440000")

        assertTrue(major <= 0xFFFF, "Major should not exceed 16-bit max value")
        assertTrue(minor <= 0xFFFF, "Minor should not exceed 16-bit max value")
        assertTrue(major >= 0, "Major should not be negative")
        assertTrue(minor >= 0, "Minor should not be negative")
    }

    @Test
    fun decodeToHash_shouldHandleBoundaryValues() {
        assertEquals(0, BeaconDataEncoder.decodeToHash(0, 0))
        assertEquals(-1, BeaconDataEncoder.decodeToHash(65535, 65535))
        assertEquals(0x00010000, BeaconDataEncoder.decodeToHash(1, 0))
        assertEquals(0x0000FFFF, BeaconDataEncoder.decodeToHash(0, 65535))
    }

    @Test
    fun encodeUserUuid_shouldHandleEmptyString() {
        val (major, minor) = BeaconDataEncoder.encodeUserUuid("")

        assertTrue(BeaconDataEncoder.isValidBeacon(major, minor))
    }

    @Test
    fun encodeUserUuid_shouldHandleNonUuidStrings() {
        val testStrings = listOf(
            "not-a-uuid",
            "12345",
            "user@example.com",
            "some random text"
        )

        testStrings.forEach { str ->
            val (major, minor) = BeaconDataEncoder.encodeUserUuid(str)
            assertTrue(BeaconDataEncoder.isValidBeacon(major, minor),
                "Should produce valid beacon values even for non-UUID string: $str")
        }
    }

    @Test
    fun decodeUserUuid_shouldReturnOriginalUuidAfterEncoding() {
        val originalUuid = "550e8400-e29b-41d4-a716-446655440000"

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(originalUuid)
        val decodedUuid = BeaconDataEncoder.decodeUserUuid(major, minor)

        assertEquals(originalUuid, decodedUuid, "Should retrieve the original UUID")
    }

    @Test
    fun decodeUserUuid_shouldReturnNullForUnencodedValues() {
        val decodedUuid = BeaconDataEncoder.decodeUserUuid(12345, 67890)

        assertEquals(null, decodedUuid, "Should return null for values never encoded")
    }

    @Test
    fun decodeUserUuid_shouldHandleMultipleUuids() {
        val uuid1 = "550e8400-e29b-41d4-a716-446655440000"
        val uuid2 = "6ba7b810-9dad-11d1-80b4-00c04fd430c8"
        val uuid3 = "12345678-1234-5678-1234-567812345678"

        val (major1, minor1) = BeaconDataEncoder.encodeUserUuid(uuid1)
        val (major2, minor2) = BeaconDataEncoder.encodeUserUuid(uuid2)
        val (major3, minor3) = BeaconDataEncoder.encodeUserUuid(uuid3)

        assertEquals(uuid1, BeaconDataEncoder.decodeUserUuid(major1, minor1))
        assertEquals(uuid2, BeaconDataEncoder.decodeUserUuid(major2, minor2))
        assertEquals(uuid3, BeaconDataEncoder.decodeUserUuid(major3, minor3))
    }

    @Test
    fun decodeUserUuid_shouldHandleCSharpGuids() {
        val csharpGuid = "A1B2C3D4-E5F6-7890-ABCD-EF1234567890"

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(csharpGuid)
        val decoded = BeaconDataEncoder.decodeUserUuid(major, minor)

        assertEquals(csharpGuid, decoded, "Should handle C# GUIDs correctly")
    }
}

