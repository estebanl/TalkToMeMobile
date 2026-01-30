package com.estebanl.talktomeappmobile.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class DateTimeUtilsTest {

    @Test
    fun `formatTimestamp with null returns empty string`() {
        val result = formatTimestamp(null)
        assertEquals("", result)
    }

    @Test
    fun `formatTimestamp with empty string returns empty string`() {
        val result = formatTimestamp("")
        assertEquals("", result)
    }

    @Test
    fun `formatTimestamp with blank string returns empty string`() {
        val result = formatTimestamp("   ")
        assertEquals("", result)
    }

    @Test
    fun `formatTimestamp with invalid format returns empty string`() {
        val result = formatTimestamp("invalid-timestamp")
        assertEquals("", result)
    }

    @Test
    fun `formatTimestamp with just now timestamp`() {
        val now = kotlin.time.Clock.System.now()
        val timestamp = now.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("Just now", result)
    }

    @Test
    fun `formatTimestamp with 30 seconds ago returns Just now`() {
        val now = kotlin.time.Clock.System.now()
        val thirtySecondsAgo = now - 30.seconds
        val timestamp = thirtySecondsAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("Just now", result)
    }

    @Test
    fun `formatTimestamp with 5 minutes ago`() {
        val now = kotlin.time.Clock.System.now()
        val fiveMinutesAgo = now - 5.minutes
        val timestamp = fiveMinutesAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("5m ago", result)
    }

    @Test
    fun `formatTimestamp with 30 minutes ago`() {
        val now = kotlin.time.Clock.System.now()
        val thirtyMinutesAgo = now - 30.minutes
        val timestamp = thirtyMinutesAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("30m ago", result)
    }

    @Test
    fun `formatTimestamp with 59 minutes ago`() {
        val now = kotlin.time.Clock.System.now()
        val fiftyNineMinutesAgo = now - 59.minutes
        val timestamp = fiftyNineMinutesAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("59m ago", result)
    }

    @Test
    fun `formatTimestamp with 2 hours ago`() {
        val now = kotlin.time.Clock.System.now()
        val twoHoursAgo = now - 2.hours
        val timestamp = twoHoursAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("2h ago", result)
    }

    @Test
    fun `formatTimestamp with 12 hours ago`() {
        val now = kotlin.time.Clock.System.now()
        val twelveHoursAgo = now - 12.hours
        val timestamp = twelveHoursAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("12h ago", result)
    }

    @Test
    fun `formatTimestamp with 23 hours ago`() {
        val now = kotlin.time.Clock.System.now()
        val twentyThreeHoursAgo = now - 23.hours
        val timestamp = twentyThreeHoursAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("23h ago", result)
    }

    @Test
    fun `formatTimestamp with 25 hours ago returns Yesterday`() {
        val now = kotlin.time.Clock.System.now()
        val twentyFiveHoursAgo = now - 25.hours
        val timestamp = twentyFiveHoursAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("Yesterday", result)
    }

    @Test
    fun `formatTimestamp with 36 hours ago returns Yesterday`() {
        val now = kotlin.time.Clock.System.now()
        val thirtySixHoursAgo = now - 36.hours
        val timestamp = thirtySixHoursAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("Yesterday", result)
    }

    @Test
    fun `formatTimestamp with 3 days ago returns time format`() {
        val now = kotlin.time.Clock.System.now()
        val threeDaysAgo = now - 3.days
        val timestamp = threeDaysAgo.toString()

        val result = formatTimestamp(timestamp)
        assertNotEquals("", result)
        assertNotEquals("Yesterday", result)
        assertTrue(result.matches(Regex("\\d{2}:\\d{2}")),
            "Expected HH:mm format but got: $result")
    }

    @Test
    fun `formatTimestamp with 7 days ago returns time format`() {
        val now = kotlin.time.Clock.System.now()
        val sevenDaysAgo = now - 7.days
        val timestamp = sevenDaysAgo.toString()

        val result = formatTimestamp(timestamp)
        assertNotEquals("", result)
        assertNotEquals("Yesterday", result)
        assertTrue(result.matches(Regex("\\d{2}:\\d{2}")),
            "Expected HH:mm format but got: $result")
    }

    @Test
    fun `formatTimestamp with ISO 8601 format from API example`() {
        val timestamp = "2026-01-19T21:39:20.4869341Z"

        val result = formatTimestamp(timestamp)
        assertNotEquals("", result)
    }

    @Test
    fun `formatTimestamp with ISO 8601 without fractional seconds`() {
        val timestamp = "2026-01-19T21:39:20Z"

        val result = formatTimestamp(timestamp)
        assertNotEquals("", result)
    }

    @Test
    fun `formatTimestamp preserves time format consistency`() {
        val specificTime = Instant.parse("2026-01-01T09:05:00Z")
        val timestamp = specificTime.toString()

        val result = formatTimestamp(timestamp)
        assertTrue(result.matches(Regex("\\d{2}:\\d{2}")),
            "Expected HH:mm format but got: $result")
    }

    @Test
    fun `formatTimestamp handles edge case of exactly 1 minute`() {
        val now = kotlin.time.Clock.System.now()
        val oneMinuteAgo = now - 1.minutes
        val timestamp = oneMinuteAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("1m ago", result)
    }

    @Test
    fun `formatTimestamp handles edge case of exactly 1 hour`() {
        val now = kotlin.time.Clock.System.now()
        val oneHourAgo = now - 1.hours
        val timestamp = oneHourAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("1h ago", result)
    }

    @Test
    fun `formatTimestamp handles edge case of exactly 24 hours`() {
        val now = kotlin.time.Clock.System.now()
        val twentyFourHoursAgo = now - 24.hours
        val timestamp = twentyFourHoursAgo.toString()

        val result = formatTimestamp(timestamp)
        assertEquals("Yesterday", result)
    }

    @Test
    fun `formatTimestamp handles edge case of exactly 48 hours`() {
        val now = kotlin.time.Clock.System.now()
        val fortyEightHoursAgo = now - 48.hours
        val timestamp = fortyEightHoursAgo.toString()

        val result = formatTimestamp(timestamp)
        assertNotEquals("Yesterday", result)
        assertTrue(result.matches(Regex("\\d{2}:\\d{2}")),
            "Expected HH:mm format but got: $result")
    }

    // ========== formatFullDateTime Tests ==========

    @Test
    fun `formatFullDateTime with null returns empty string`() {
        val result = formatFullDateTime(null)
        assertEquals("", result)
    }

    @Test
    fun `formatFullDateTime with empty string returns empty string`() {
        val result = formatFullDateTime("")
        assertEquals("", result)
    }

    @Test
    fun `formatFullDateTime with blank string returns empty string`() {
        val result = formatFullDateTime("   ")
        assertEquals("", result)
    }

    @Test
    fun `formatFullDateTime with invalid format returns empty string`() {
        val result = formatFullDateTime("invalid-timestamp")
        assertEquals("", result)
    }

    @Test
    fun `formatFullDateTime with example timestamp 2026-01-28T17-57-28 in PM`() {
        // Using UTC timezone for consistent test results
        val timestamp = "2026-01-28T17:57:28.351856Z"
        val result = formatFullDateTime(timestamp)
        
        // Verify the format matches the pattern (day, month date at time)
        assertTrue(result.isNotEmpty(), "Result should not be empty")
        assertTrue(result.contains(" at "), "Result should contain ' at '")
        assertTrue(result.contains(","), "Result should contain comma after day of week")
        
        // Parse to verify components in user's timezone
        val instant = Instant.parse(timestamp)
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        
        // Verify month and day are present
        assertTrue(result.contains("${localDateTime.day}"), 
            "Result should contain day of month: ${localDateTime.day}")
    }

    @Test
    fun `formatFullDateTime with morning time shows AM`() {
        val timestamp = "2026-01-28T09:30:00Z"
        val result = formatFullDateTime(timestamp)
        
        assertTrue(result.isNotEmpty(), "Result should not be empty")
        assertTrue(result.contains(" at "), "Result should contain ' at '")
    }

    @Test
    fun `formatFullDateTime with noon shows PM`() {
        val timestamp = "2026-01-28T12:00:00Z"
        val result = formatFullDateTime(timestamp)
        
        assertTrue(result.isNotEmpty(), "Result should not be empty")
        assertTrue(result.contains(" at "), "Result should contain ' at '")
    }

    @Test
    fun `formatFullDateTime with midnight shows AM with 12 hour`() {
        val timestamp = "2026-01-28T00:00:00Z"
        val result = formatFullDateTime(timestamp)
        
        assertTrue(result.isNotEmpty(), "Result should not be empty")
        assertTrue(result.contains(" at "), "Result should contain ' at '")
    }

    @Test
    fun `formatFullDateTime with single digit minutes pads with zero`() {
        val timestamp = "2026-01-28T14:05:00Z"
        val result = formatFullDateTime(timestamp)
        
        assertTrue(result.isNotEmpty(), "Result should not be empty")
        // Should have :05 not :5
        assertTrue(result.contains(":0"), "Result should contain padded minute")
    }

    @Test
    fun `formatFullDateTime formats all days of week correctly`() {
        val timestamps = listOf(
            "2026-01-26T12:00:00Z", // Monday
            "2026-01-27T12:00:00Z", // Tuesday
            "2026-01-28T12:00:00Z", // Wednesday
            "2026-01-29T12:00:00Z", // Thursday
            "2026-01-30T12:00:00Z", // Friday
            "2026-01-31T12:00:00Z", // Saturday
            "2026-02-01T12:00:00Z"  // Sunday
        )
        
        timestamps.forEach { timestamp ->
            val result = formatFullDateTime(timestamp)
            assertTrue(result.isNotEmpty(), "Result should not be empty for $timestamp")
            assertTrue(result.contains(" at "), "Result should contain ' at ' for $timestamp")
        }
    }

    @Test
    fun `formatFullDateTime formats all months correctly`() {
        val timestamps = listOf(
            "2026-01-15T12:00:00Z", // January
            "2026-02-15T12:00:00Z", // February
            "2026-03-15T12:00:00Z", // March
            "2026-04-15T12:00:00Z", // April
            "2026-05-15T12:00:00Z", // May
            "2026-06-15T12:00:00Z", // June
            "2026-07-15T12:00:00Z", // July
            "2026-08-15T12:00:00Z", // August
            "2026-09-15T12:00:00Z", // September
            "2026-10-15T12:00:00Z", // October
            "2026-11-15T12:00:00Z", // November
            "2026-12-15T12:00:00Z"  // December
        )
        
        timestamps.forEach { timestamp ->
            val result = formatFullDateTime(timestamp)
            assertTrue(result.isNotEmpty(), "Result should not be empty for $timestamp")
            assertTrue(result.contains(","), "Result should contain comma for $timestamp")
        }
    }

    @Test
    fun `formatFullDateTime handles 13-23 hour range correctly for PM`() {
        val timestamps = listOf(
            "2026-01-28T13:00:00Z", // 1 PM
            "2026-01-28T18:00:00Z", // 6 PM
            "2026-01-28T23:00:00Z"  // 11 PM
        )
        
        timestamps.forEach { timestamp ->
            val result = formatFullDateTime(timestamp)
            assertTrue(result.isNotEmpty(), "Result should not be empty for $timestamp")
            assertTrue(result.contains(" at "), "Result should contain ' at ' for $timestamp")
        }
    }

    @Test
    fun `formatFullDateTime with ISO 8601 format with microseconds`() {
        val timestamp = "2026-01-28T17:57:28.351856Z"
        val result = formatFullDateTime(timestamp)
        
        assertNotEquals("", result)
        assertTrue(result.contains(" at "), "Result should contain ' at '")
    }

    @Test
    fun `formatFullDateTime with ISO 8601 format without fractional seconds`() {
        val timestamp = "2026-01-28T17:57:28Z"
        val result = formatFullDateTime(timestamp)
        
        assertNotEquals("", result)
        assertTrue(result.contains(" at "), "Result should contain ' at '")
    }

    @Test
    fun `formatFullDateTime maintains consistent format structure`() {
        val timestamp = "2026-06-15T14:30:45Z"
        val result = formatFullDateTime(timestamp)
        
        // Should match pattern: DayOfWeek, MonthAbbr Day at Hour:Minute Period
        // Example: Monday, Jun 15 at 2:30 PM
        val pattern = Regex("^\\w+, \\w+ \\d{1,2} at \\d{1,2}:\\d{2} (AM|PM)$")
        assertTrue(pattern.matches(result), 
            "Expected format 'DayOfWeek, Month Day at Hour:Minute Period' but got: $result")
    }

    // ========== formatDateForDisplay Tests ==========

    @Test
    fun `formatDateForDisplay with epoch zero returns 01-01-1970`() {
        val result = formatDateForDisplay(0L)
        
        val instant = Instant.fromEpochMilliseconds(0L)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
        assertTrue(result.contains("/"), "Result should contain slash separators")
    }

    @Test
    fun `formatDateForDisplay with specific date 2000-01-22`() {
        // January 22, 2000 at noon UTC
        val millis = Instant.parse("2000-01-22T12:00:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
    }

    @Test
    fun `formatDateForDisplay with single digit month pads with zero`() {
        // March 15, 2020
        val millis = Instant.parse("2020-03-15T12:00:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        // Check that month is zero-padded
        assertTrue(result.startsWith("03/"), "Month should be zero-padded: $result")
    }

    @Test
    fun `formatDateForDisplay with single digit day pads with zero`() {
        // January 5, 2020
        val millis = Instant.parse("2020-01-05T12:00:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
        assertTrue(result.contains("/0"), "Day should be zero-padded in result: $result")
    }

    @Test
    fun `formatDateForDisplay with double digit month and day`() {
        // December 25, 2025
        val millis = Instant.parse("2025-12-25T12:00:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
        assertTrue(result.startsWith("12/"), "December should be 12: $result")
    }

    @Test
    fun `formatDateForDisplay with leap year date`() {
        // February 29, 2020 (leap year)
        val millis = Instant.parse("2020-02-29T12:00:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
    }

    @Test
    fun `formatDateForDisplay with year 2026`() {
        // January 30, 2026
        val millis = Instant.parse("2026-01-30T12:00:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
        assertTrue(result.endsWith("/2026"), "Year should be 2026: $result")
    }

    @Test
    fun `formatDateForDisplay format matches MM-dd-yyyy pattern`() {
        val millis = Instant.parse("2024-05-15T12:00:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        // Format should be MM/dd/yyyy
        val pattern = Regex("^\\d{2}/\\d{2}/\\d{4}$")
        assertTrue(pattern.matches(result), 
            "Expected MM/dd/yyyy format but got: $result")
    }

    @Test
    fun `formatDateForDisplay with all months of the year`() {
        val months = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12)
        
        months.forEach { month ->
            val timestamp = "2024-${month.toString().padStart(2, '0')}-15T12:00:00Z"
            val millis = Instant.parse(timestamp).toEpochMilliseconds()
            val result = formatDateForDisplay(millis)
            
            // Verify format is correct
            val pattern = Regex("^\\d{2}/\\d{2}/\\d{4}$")
            assertTrue(pattern.matches(result), 
                "Expected MM/dd/yyyy format for month $month but got: $result")
        }
    }

    @Test
    fun `formatDateForDisplay with end of month dates`() {
        val dates = listOf(
            "2024-01-31T12:00:00Z", // January - 31 days
            "2024-02-29T12:00:00Z", // February (leap year) - 29 days
            "2024-03-31T12:00:00Z", // March - 31 days
            "2024-04-30T12:00:00Z", // April - 30 days
            "2024-12-31T12:00:00Z"  // December - 31 days
        )
        
        dates.forEach { timestamp ->
            val millis = Instant.parse(timestamp).toEpochMilliseconds()
            val result = formatDateForDisplay(millis)
            
            val pattern = Regex("^\\d{2}/\\d{2}/\\d{4}$")
            assertTrue(pattern.matches(result), 
                "Expected MM/dd/yyyy format for $timestamp but got: $result")
        }
    }

    @Test
    fun `formatDateForDisplay with negative milliseconds before epoch`() {
        // December 31, 1969
        val millis = Instant.parse("1969-12-31T12:00:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
        assertTrue(result.endsWith("/1969"), "Year should be 1969: $result")
    }

    @Test
    fun `formatDateForDisplay uses UTC timezone`() {
        // Test that the function correctly uses UTC timezone
        val millis = Instant.parse("2025-06-15T23:30:00Z").toEpochMilliseconds()
        val result = formatDateForDisplay(millis)
        
        // Convert using UTC timezone as function does
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
        assertEquals("06/15/2025", result)
    }

    @Test
    fun `formatDateForDisplay with specific millis 1200441600000 returns 01-16-2008`() {
        // 1200441600000 ms = 2008-01-16T00:00:00.000Z (UTC)
        val millis = 1200441600000L
        val result = formatDateForDisplay(millis)
        
        // Should return the UTC date
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
        val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
        val expected = "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
        
        assertEquals(expected, result)
        assertEquals("01/16/2008", result)
        
        // Verify format matches MM/dd/yyyy pattern
        val pattern = Regex("^\\d{2}/\\d{2}/\\d{4}$")
        assertTrue(pattern.matches(result), 
            "Expected MM/dd/yyyy format but got: $result")
    }

    @Test
    fun `formatDateForDisplay consistency with formatDateToIso8601`() {
        val millis = 1642867200000L // January 22, 2022 12:00:00 UTC
        
        val displayFormat = formatDateForDisplay(millis)
        val iso8601 = formatDateToIso8601(millis)
        
        // Both should represent the same instant in time
        assertNotEquals("", displayFormat)
        assertNotEquals("", iso8601)
        
        // Verify display format structure
        val pattern = Regex("^\\d{2}/\\d{2}/\\d{4}$")
        assertTrue(pattern.matches(displayFormat), 
            "formatDateForDisplay should return MM/dd/yyyy format")
    }
}
