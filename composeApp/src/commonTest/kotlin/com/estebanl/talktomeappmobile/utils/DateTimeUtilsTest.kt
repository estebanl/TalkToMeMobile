package com.estebanl.talktomeappmobile.utils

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
}
