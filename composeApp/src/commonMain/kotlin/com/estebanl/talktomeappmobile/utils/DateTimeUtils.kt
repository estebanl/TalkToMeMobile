package com.estebanl.talktomeappmobile.utils

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * Formats an ISO 8601 timestamp string into a human-readable relative time format.
 *
 * @param timestamp ISO 8601 formatted timestamp (e.g., "2026-01-19T21:39:20.4869341Z")
 * @return Formatted string like "5m ago", "2h ago", "Yesterday", or "HH:mm"
 */
fun formatTimestamp(timestamp: String?): String {
    if (timestamp.isNullOrBlank()) return ""

    return try {
        val instant = Instant.parse(timestamp)
        val now = kotlin.time.Clock.System.now()

        val durationSeconds = (now.epochSeconds - instant.epochSeconds)

        val minutes = durationSeconds / 60
        val hours = minutes / 60
        val days = hours / 24

        when {
            minutes < 1 -> "Just now"
            hours < 1 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 2 -> "Yesterday"
            else -> {
                val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
                val hour = localDateTime.hour.toString().padStart(2, '0')
                val minute = localDateTime.minute.toString().padStart(2, '0')
                "$hour:$minute"
            }
        }
    } catch (_: Exception) {
        ""
    }
}

/**
 * Formats a date in milliseconds to a user-friendly display format (MM/dd/yyyy).
 * Uses UTC timezone to ensure consistent date representation regardless of user's timezone.
 *
 * @param millis Timestamp in milliseconds since epoch
 * @return Formatted date string like "01/22/2000"
 */
fun formatDateForDisplay(millis: Long): String {
    val instant = Instant.fromEpochMilliseconds(millis)
    val localDate = instant.toLocalDateTime(TimeZone.UTC).date
    val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
    return "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
}

/**
 * Formats a date in milliseconds to ISO 8601 format.
 *
 * @param millis Timestamp in milliseconds since epoch
 * @return ISO 8601 formatted date string like "2000-01-22T12:00:00.000Z"
 */
fun formatDateToIso8601(millis: Long): String {
    return Instant.fromEpochMilliseconds(millis).toString()
}

/**
 * Formats an ISO 8601 timestamp into a human-readable full date and time format.
 *
 * @param timestamp ISO 8601 formatted timestamp (e.g., "2026-01-28T17:57:28.351856Z")
 * @return Formatted string like "Wednesday, Jan 28 at 5:57 PM"
 */
fun formatFullDateTime(timestamp: String?): String {
    if (timestamp.isNullOrBlank()) return ""

    return try {
        val instant = Instant.parse(timestamp)
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        
        val dayOfWeek = when (localDateTime.dayOfWeek) {
            DayOfWeek.MONDAY -> "Monday"
            DayOfWeek.TUESDAY -> "Tuesday"
            DayOfWeek.WEDNESDAY -> "Wednesday"
            DayOfWeek.THURSDAY -> "Thursday"
            DayOfWeek.FRIDAY -> "Friday"
            DayOfWeek.SATURDAY -> "Saturday"
            DayOfWeek.SUNDAY -> "Sunday"
        }
        
        val monthName = when (localDateTime.month) {
            Month.JANUARY -> "Jan"
            Month.FEBRUARY -> "Feb"
            Month.MARCH -> "Mar"
            Month.APRIL -> "Apr"
            Month.MAY -> "May"
            Month.JUNE -> "Jun"
            Month.JULY -> "Jul"
            Month.AUGUST -> "Aug"
            Month.SEPTEMBER -> "Sep"
            Month.OCTOBER -> "Oct"
            Month.NOVEMBER -> "Nov"
            Month.DECEMBER -> "Dec"
        }
        
        val day = localDateTime.day
        
        // Convert 24-hour to 12-hour format
        val hour24 = localDateTime.hour
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val period = if (hour24 < 12) "AM" else "PM"
        
        val minute = localDateTime.minute.toString().padStart(2, '0')
        
        "$dayOfWeek, $monthName $day at $hour12:$minute $period"
    } catch (_: Exception) {
        ""
    }
}

